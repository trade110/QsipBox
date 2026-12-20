#include "phone.h"
#include <pjsua-lib/pjsua.h>
#include <ctype.h>
#include <stdatomic.h>
#include <pjmedia/echo.h>
#include <strings.h>
#include <stdio.h>
#include <string.h>
static pjsua_acc_id account=-1;
static char domain[256],available[512];
static int ready;
static unsigned sipport=5061;
static const char *proto="tls";
static atomic_int lastcode;
static atomic_int muted;
static atomic_int rules=1;
static char deviceHost[256],deviceCA[8192],deviceCert[8192],deviceKey[8192];
static int devicePort, locked;
enum {EC=1,NS=2,AGC=4,VAD=8,CNG=16,DND=32,PRACK=64,PASSIVE=128,EARLY=256};
static unsigned echoOptions(int f){
    unsigned flags=0;
    if(f&NS)flags=PJMEDIA_ECHO_USE_SW_ECHO|PJMEDIA_ECHO_WEBRTC;
    if(f&NS)flags|=PJMEDIA_ECHO_USE_NOISE_SUPPRESSOR;

    return flags;
}
int qs_rules(int f){
    int before=rules;
    rules=f;
    if(ready&&((before^f)&(EC|NS|AGC)))return pjsua_set_ec(f&EC?128:0,echoOptions(f));
    return 0;
}
int qs_identity(const char *host,int port,const char *ca,const char *cert,const char *key){
    if(ready||!*host||strlen(host)>=sizeof deviceHost||port<1||port>65535||
       !*ca||!*cert||!*key||strlen(ca)>=sizeof deviceCA||strlen(cert)>=sizeof deviceCert||strlen(key)>=sizeof deviceKey)return -20;
    strcpy(deviceHost,host);devicePort=port;strcpy(deviceCA,ca);strcpy(deviceCert,cert);strcpy(deviceKey,key);
    locked=1;return 0;
}
static atomic_int captureGain=100,playGain=100,appliedGain=100;
static int setLevels(int mic,int spk){
 if(mic<0||mic>200||spk<0||spk>200)return -1;
 captureGain=mic;playGain=spk;appliedGain=mic;
 if(!ready)return 0;
 int rc=pjsua_conf_adjust_rx_level(0,mic/100.0f);
 return rc?rc:pjsua_conf_adjust_tx_level(0,spk/100.0f);
}
static unsigned levels(int port){
 unsigned tx=0,rx=0;
 if(!ready||!pjsua_call_get_count()||pjsua_conf_get_signal_level(port,&tx,&rx))return 0;
 return ((muted?0:rx)<<8)|(tx&255);
}
static int adjust(int current,int base,int sample){
 if(!base)return 0;
 if(sample<24)return current;
 if(sample>178)current-=8;
 else if(sample<104)current+=2;
 if(current<base/3)current=base/3;
 if(current>base*2)current=base*2;
 return current>200?200:current;
}
unsigned qs_meter(void){
 unsigned value=levels(0);
 if(ready&&pjsua_call_get_count()){
    int actual=appliedGain;
    int target=(rules&AGC)?adjust(actual,captureGain,value>>8):captureGain;
    if(target!=actual&&!pjsua_conf_adjust_rx_level(0,target/100.0f))appliedGain=target;
 }
 return value;
}
int qs_gain(int mic,int spk){return setLevels(mic,spk);}
static int rtpBase=10000,registerSeconds=300;
void qs_network(int port,int seconds){
 rtpBase=(port>=1024&&port<=65200&&port%2==0)?port:10000;
 registerSeconds=(seconds>=60&&seconds<=3600)?seconds:300;
}
#define LINES 4
typedef struct {int used,id,port,profile;char host[256],ext[33];const char *type;} Line;
static Line lines[LINES];
static int selected=-1;
static int transports[3]={-1,-1,-1};
static int recorder=-1;
static atomic_int recordingCall=-1,finished;
static int micPort=-1;
static int recordSource=0; // default audio capture device
static void finish_record(void){
    recordingCall=-1;
    if(recorder>=0){pjsua_recorder_destroy(recorder);recorder=-1;}
    micPort=-1;finished=0;
}
static int begin_record(int id,const char *path){
    pjsua_call_info c;
    if(recorder>=0||pjsua_call_get_count()!=1||pjsua_call_get_info(id,&c)||
      c.state!=PJSIP_INV_STATE_CONFIRMED||c.media_status!=PJSUA_CALL_MEDIA_ACTIVE||c.conf_slot<=0)return -10;
    pj_str_t file=pj_str((char*)path);
    int rc=pjsua_recorder_create(&file,0,NULL,0,0,&recorder);
    if(rc){recorder=-1;return rc;}
    micPort=pjsua_recorder_get_conf_port(recorder);
    recordingCall=id;
    if((rc=pjsua_conf_connect(c.conf_slot,micPort))||(!muted&&(rc=pjsua_conf_connect(recordSource,micPort)))||!pjsua_call_is_active(id)){
        finish_record();return rc?rc:-10;
    }
    return 0;
}
static int select_line(int k){
    if(k<0||k>=LINES||!lines[k].used||pjsua_call_get_count())return -11;
    Line *l=&lines[k];
    int rc=voice_profile(l->profile);if(rc)return rc;
    selected=k;account=l->id;strcpy(domain,l->host);proto=l->type;sipport=l->port;
    return pjsua_acc_set_default(account);
}
static int remove_line(int k){
    if(k<0||k>=LINES||!lines[k].used||pjsua_call_get_count())return -11;
    int rc=pjsua_acc_del(lines[k].id);if(rc)return rc;
    lines[k].used=0;
    if(k==selected){
       account=-1;selected=-1;
       for(int i=0;i<LINES;i++)if(lines[i].used)return select_line(i);
    }
    return 0;
}
static pj_str_t str(const char *s){return pj_str((char*)s);}
static int digits(const char *s){return *s && strlen(s)<=32 && strspn(s,"0123456789")==strlen(s);}
static void media(int id){
    pjsua_call_info c;
    if(!pjsua_call_get_info(id,&c)&&c.media_status==PJSUA_CALL_MEDIA_ACTIVE){
        if(c.state!=PJSIP_INV_STATE_CONFIRMED){
            if(c.role==PJSIP_ROLE_UAC && (rules&EARLY))pjsua_conf_connect(c.conf_slot,0);
            return;
        }
        setLevels(captureGain,playGain);
        pjsua_conf_connect(c.conf_slot,0);
        if(!atomic_load(&muted))pjsua_conf_connect(0,c.conf_slot);
    }
}
// Reject a confirmed audio-only session with no negotiated audio stream.
static void state(int id,pjsip_event *event){
    (void)event;
    pjsua_call_info ci;
    if(pjsua_call_get_info(id,&ci))return;
    if(recordingCall==id&&ci.state==PJSIP_INV_STATE_DISCONNECTED)finished=1;
    if(ci.state==PJSIP_INV_STATE_DISCONNECTED){lastcode=ci.last_status;if(pjsua_call_get_count()<=1)muted=0;}
    if(ci.state!=PJSIP_INV_STATE_CONFIRMED)return;
    if(ci.media_status==PJSUA_CALL_MEDIA_ACTIVE)media(id);
    pjsua_stream_info si;
    if(ci.media_status==PJSUA_CALL_MEDIA_NONE &&
       (pjsua_call_get_stream_info(id,0,&si)||si.type!=PJMEDIA_TYPE_AUDIO||
        !si.info.aud.fmt.encoding_name.slen))
        pjsua_call_hangup(id,0,NULL,NULL);
}
static void incoming(int a,int id,pjsip_rx_data *r){
    (void)a;(void)r;
    pjsua_call_answer(id,((rules&DND)||recordingCall>=0||pjsua_call_get_count()>2)?486:180,NULL,NULL);
}
static const char *orders[][10]={
 {"opus/","G722/","PCMA/","PCMU/","iLBC/","speex/16000","GSM/",NULL},
 {"opus/","iLBC/","speex/8000","GSM/","PCMA/","PCMU/",NULL},
 {"PCMA/","PCMU/","G722/","opus/",NULL},
 {"PCMA/",NULL},{"PCMU/",NULL},{"opus/",NULL},{"G722/",NULL},{"iLBC/",NULL},{"GSM/",NULL},{"speex/16000",NULL}
};
int voice_profile(int p){
    if(!ready||p<0||p>=10||pjsua_call_get_count())return -1;
    pjsua_codec_info list[64]; unsigned n=64; int ranks[64]={0},found=0;
    if(pjsua_enum_codecs(list,&n))return -2;
    for(unsigned i=0;i<n;i++){
        for(int j=0;orders[p][j];j++){
            const char *k=orders[p][j];
            if(list[i].codec_id.slen>=(int)strlen(k)&&!strncasecmp(list[i].codec_id.ptr,k,strlen(k))){
                ranks[i]=240-15*j;found++;break;
            }
        }
    }
    if(!found)return -3;
    available[0]=0;
    for(int rank=240;rank>0;rank-=15)for(unsigned i=0;i<n;i++)
        if(ranks[i]==rank){
            size_t l=strlen(available);
            snprintf(available+l,sizeof available-l,"%.*s ",(int)list[i].codec_id.slen,list[i].codec_id.ptr);
        }
    for(unsigned i=0;i<n;i++)if(ranks[i]){
        pjmedia_codec_param cp;
        if(!pjsua_codec_get_param(&list[i].codec_id,&cp)){
            cp.setting.vad=!!(rules&VAD);cp.setting.cng=!!(rules&CNG);
            pjsua_codec_set_param(&list[i].codec_id,&cp);
        }
    }
    for(unsigned i=0;i<n;i++)if(pjsua_codec_set_priority(&list[i].codec_id,ranks[i]))return -4;
    return 0;
}
#define CHECK(expr) do {int rc=(expr);if(rc){voice_stop();return rc;}}while(0)
void voice_stop(void){
    finish_record();
    if(ready)pjsua_destroy();
    memset(lines,0,sizeof lines);selected=-1;
    for(int i=0;i<3;i++)transports[i]=-1;
    ready=0;account=-1;atomic_store(&muted,0);
}
int voice_start(const char *host,const char *ext,const char *pass,const char *ca,int profile){
    return qs_start(host,ext,pass,ca,profile,5061,0,ext);
}
int qs_start(const char *host,const char *ext,const char *pass,const char *ca,int profile,int port,int mode,const char *auth){
    return add_line(host,ext,pass,ca,profile,port,mode,auth,0);
}
int add_line(const char *host,const char *ext,const char *pass,const char *ca,int profile,int port,int mode,const char *auth,int slot){
    if(locked&&(mode||port!=devicePort||strcasecmp(host,deviceHost)))return -21;
    if(slot<0||slot>=LINES||(ready&&pjsua_call_get_count()))return -11;
    for(int i=0;i<LINES;i++)if(i!=slot&&lines[i].used&&!strcasecmp(lines[i].host,host)&&!strcmp(lines[i].ext,ext)&&lines[i].port==port)return -12;
    if(port<1||port>65535||mode<0||mode>2||!*auth||strlen(auth)>100)return -1;
    if(!*host||strlen(host)>240||!digits(ext)||!*pass||!*ca)return -1;
    for(const char *s=host;*s;s++)if(!isalnum((unsigned char)*s)&&*s!='-'&&*s!='.')return -1;
    const char *type=mode==0?"tls":mode==1?"udp":"tcp";
    if(!ready){
    int rc=pjsua_create();if(rc)return rc;
    ready=1;
    pjsua_config cfg;pjsua_config_default(&cfg);
    cfg.cb.on_call_state=state;cfg.cb.on_call_media_state=media;cfg.cb.on_incoming_call=incoming;
    pjsua_logging_config log;pjsua_logging_config_default(&log);log.msg_logging=0;log.console_level=1;
    pjsua_media_config mc;pjsua_media_config_default(&mc);mc.clock_rate=48000;mc.no_vad=0;mc.ec_tail_len=(rules&EC)?128:0;mc.ec_options=echoOptions(rules);
    CHECK(pjsua_init(&cfg,&log,&mc));
    CHECK(pjsua_start());
    }
    if(transports[mode]<0){
    pjsua_transport_config t;pjsua_transport_config_default(&t);
    t.tls_setting.verify_server=PJ_TRUE;
    t.tls_setting.proto=PJ_SSL_SOCK_PROTO_TLS1_2|PJ_SSL_SOCK_PROTO_TLS1_3;
    if(locked){
        t.tls_setting.ca_buf=str(deviceCA);t.tls_setting.cert_buf=str(deviceCert);
        t.tls_setting.privkey_buf=str(deviceKey);
        t.tls_setting.verify_client=PJ_TRUE;t.tls_setting.require_client_cert=PJ_TRUE;
    }else t.tls_setting.ca_list_file=str(ca);
    int tr=pjsua_transport_create(mode==0?PJSIP_TRANSPORT_TLS:mode==1?PJSIP_TRANSPORT_UDP:PJSIP_TRANSPORT_TCP,&t,&transports[mode]);
    if(tr){transports[mode]=-1;return tr;}
    }
    int rc=voice_profile(profile);if(rc)return rc;
    if(lines[slot].used){rc=remove_line(slot);if(rc)return rc;}
    char uri[360],reg[360];
    snprintf(uri,sizeof uri,"sip:%s@%s",ext,host);
    snprintf(reg,sizeof reg,"sip:%s:%u;transport=%s",host,(unsigned)port,type);
    pjsua_acc_config a;pjsua_acc_config_default(&a);
    a.require_100rel=(rules&PRACK)?PJSUA_100REL_MANDATORY:PJSUA_100REL_NOT_USED;
    a.use_timer=(rules&PASSIVE)?PJSUA_SIP_TIMER_INACTIVE:PJSUA_SIP_TIMER_OPTIONAL;
    a.transport_id=transports[mode];a.id=str(uri);a.reg_uri=str(reg);a.cred_count=1;
    a.cred_info[0].scheme=str("digest");a.cred_info[0].realm=str("*");
    a.cred_info[0].username=str(auth);a.cred_info[0].data_type=PJSIP_CRED_DATA_PLAIN_PASSWD;
    a.cred_info[0].data=str(pass);a.use_srtp=mode?PJMEDIA_SRTP_DISABLED:PJMEDIA_SRTP_MANDATORY;a.srtp_secure_signaling=mode?0:1;
    a.rtp_cfg.port=rtpBase;a.ka_interval=mode==1?15:0;a.reg_timeout=registerSeconds;a.reg_retry_interval=60;a.reg_first_retry_interval=30;
    a.allow_contact_rewrite=PJ_TRUE;a.rtp_cfg.port_range=200;
    a.rtp_cfg.randomize_port=PJ_TRUE;
    int id;rc=pjsua_acc_add(&a,PJ_TRUE,&id);if(rc)return rc;
    Line *l=&lines[slot];l->used=1;l->id=id;l->profile=profile;l->port=port;l->type=type;
    strcpy(l->ext,ext);strcpy(l->host,host);
    return select_line(slot);
}
int voice_action(const char *cmd,const char *arg){
    if(!ready)return -1;
    int ids[4];unsigned n=4;
    if(pjsua_enum_calls(ids,&n))return -2;
    if(!strcmp(cmd,"forward")){
        if(n!=1||!digits(arg))return -3;
        pjsua_call_info c;if(pjsua_call_get_info(ids[0],&c)||c.role!=PJSIP_ROLE_UAS||c.state>PJSIP_INV_STATE_EARLY)return -4;
        Line *l=NULL;for(int i=0;i<LINES;i++)if(lines[i].used&&lines[i].id==c.acc_id)l=&lines[i];
        if(!l||!strcmp(l->ext,arg))return -5;
        char contact[384];snprintf(contact,sizeof contact,"<sip:%s@%s:%d;transport=%s>",arg,l->host,l->port,l->type);
        pj_str_t k=str("Contact"),v=str(contact);pjsip_generic_string_hdr h;
        pjsip_generic_string_hdr_init2(&h,&k,&v);
        pjsua_msg_data msg;pjsua_msg_data_init(&msg);pj_list_push_back(&msg.hdr_list,&h);
        return pjsua_call_answer(ids[0],302,NULL,&msg);
    }
    if(!strcmp(cmd,"retry"))return account<0?-1:pjsua_acc_set_registration(account,PJ_TRUE);
    if(!strcmp(cmd,"select")||!strcmp(cmd,"remove")){
       if(strlen(arg)!=1||!digits(arg))return -1;
       return *cmd=='s'?select_line(*arg-'0'):remove_line(*arg-'0');
    }
    if(!strcmp(cmd,"record"))return n==1?begin_record(ids[0],arg):-10;
    if(!strcmp(cmd,"finish")){finish_record();return 0;}
    if(!strcmp(cmd,"call")||!strcmp(cmd,"transfer")){
        if(recorder>=0)return -10;
        if(!digits(arg)&&!(arg[0]=='*'&&digits(arg+1))&&!(arg[0]=='+'&&digits(arg+1)))return -3;
        char uri[360];snprintf(uri,sizeof uri,"sip:%s@%s:%u;transport=%s",arg,domain,sipport,proto);
        if(n){
            pjsua_call_info ci;
            if(pjsua_call_get_info(ids[0],&ci)||ci.acc_id!=account)return -11;
        }
        pj_str_t dst=str(uri);
        if(!strcmp(cmd,"transfer"))return n==1?pjsua_call_xfer(ids[0],&dst,NULL):-4;
        if(n>=2)return -4;
        pjsua_call_setting settings;pjsua_call_setting_default(&settings);
        settings.vid_cnt=0;settings.txt_cnt=0;
        return pjsua_call_make_call(account,&dst,&settings,NULL,NULL,NULL);
    }
    if(!n)return -5;
    if(!strcmp(cmd,"end")){finish_record();pjsua_call_hangup_all();return 0;}
    if(!strcmp(cmd,"answer")){
        for(unsigned i=0;i<n;i++){
            pjsua_call_info c;
            if(!pjsua_call_get_info(ids[i],&c)&&c.role==PJSIP_ROLE_UAS&&c.state<=PJSIP_INV_STATE_EARLY)
                return pjsua_call_answer(ids[i],200,NULL,NULL);
        }
        return -6;
    }
    if(!strcmp(cmd,"merge")&&n==2){
        int a=pjsua_call_get_conf_port(ids[0]),b=pjsua_call_get_conf_port(ids[1]);
        if(a<=0||b<=0)return -7;
        int r=pjsua_conf_connect(a,b);if(r)return r;
        r=pjsua_conf_connect(b,a);if(r)pjsua_conf_disconnect(a,b);return r;
    }
    if(!strcmp(cmd,"mic")){
        atomic_store(&muted,!atomic_load(&muted));
        if(recorder>=0){
            int rc=muted?pjsua_conf_disconnect(recordSource,micPort):pjsua_conf_connect(recordSource,micPort);
            if(rc)finish_record();
        }
        for(unsigned i=0;i<n;i++){
            int port=pjsua_call_get_conf_port(ids[i]);
            if(port>0){
                int r=muted?pjsua_conf_disconnect(0,port):pjsua_conf_connect(0,port);
                if(r)return r;
            }
        }
        return 0;
    }
    if(n!=1)return -8;
    if(!strcmp(cmd,"hold")){finish_record();return pjsua_call_set_hold(ids[0],NULL);}
    if(!strcmp(cmd,"resume"))return pjsua_call_reinvite(ids[0],PJSUA_CALL_UNHOLD,NULL);
    if(!strcmp(cmd,"tone")&&*arg&&strlen(arg)<=24&&strspn(arg,"0123456789*#")==strlen(arg)){
        pj_str_t d=str(arg);return pjsua_call_dial_dtmf(ids[0],&d);
    }
    return -9;
}
const char *voice_status(void){
    static char buf[1300];
    if(!ready)return "Offline";
    pjsua_acc_info a;if(pjsua_acc_get_info(account,&a))return "No account";
    snprintf(buf,sizeof buf,"SIP %d | Mic %s\n%s",a.status,muted?"off":"on",available);
    int ids[4];unsigned n=4;pjsua_enum_calls(ids,&n);
    for(unsigned i=0;i<n;i++){
        pjsua_call_info c;pjsua_stream_info s;
        if(pjsua_call_get_info(ids[i],&c))continue;
        pj_str_t name=str("");
        if(!pjsua_call_get_stream_info(ids[i],0,&s)&&s.type==PJMEDIA_TYPE_AUDIO)name=s.info.aud.fmt.encoding_name;
        size_t l=strlen(buf);
        snprintf(buf+l,sizeof buf-l,"\n%.*s • %.*s • %.*s",(int)c.state_text.slen,c.state_text.ptr,
            (int)PJ_MIN(c.remote_info.slen,120),c.remote_info.ptr,(int)name.slen,name.ptr);
    }
    return buf;
}

const char *qs_info(void){
 static char out[1800];
 if(recorder>=0&&(finished||!pjsua_call_is_active(recordingCall)))finish_record();
 int callslot=selected,inbound=0;
 if(!ready)return "[]";
 pjsua_acc_info a;if(pjsua_acc_get_info(account,&a))return "[]";
 int ids[4];unsigned n=4;pjsua_enum_calls(ids,&n);
 int active=0,ring=0,hold=0,duration=0;char remote[34]="",codec[22]="",err[140]="";
 if(a.reg_last_err)pj_strerror(a.reg_last_err,err,sizeof err);
 for(int i=0;err[i];i++)if(!isalnum((unsigned char)err[i])&&err[i]!=' ')err[i]=' ';
 for(unsigned i=0;i<n;i++){
    pjsua_call_info c;if(pjsua_call_get_info(ids[i],&c))continue;
    int incoming=c.role==PJSIP_ROLE_UAS&&c.state<=PJSIP_INV_STATE_EARLY;
    if(incoming)ring=1;
    if(c.state==PJSIP_INV_STATE_CONFIRMED)active=1;
    if(c.media_status==PJSUA_CALL_MEDIA_LOCAL_HOLD)hold=1;
    if(c.connect_duration.sec>duration)duration=c.connect_duration.sec;
    if(i==0||incoming){
      inbound=c.role==PJSIP_ROLE_UAS;
      for(int z=0;z<LINES;z++)if(lines[z].used&&lines[z].id==c.acc_id)callslot=z;
      char temp[256];snprintf(temp,sizeof temp,"%.*s",(int)PJ_MIN(250,c.remote_info.slen),c.remote_info.ptr);
      char *u=strstr(temp,"sip:");if(u){u+=4;snprintf(remote,sizeof remote,"%.*s",(int)PJ_MIN(32,strspn(u,"+0123456789")),u);}
    }
    pjsua_stream_info si;
    if(!pjsua_call_get_stream_info(ids[i],0,&si)&&si.type==PJMEDIA_TYPE_AUDIO){
      pj_str_t k=si.info.aud.fmt.encoding_name;
      if(k.slen>0)snprintf(codec,sizeof codec,"%.*s",(int)PJ_MIN(20,k.slen),k.ptr);
      codec[strspn(codec,"ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789.-")]=0;
    }
 }
 snprintf(out,sizeof out,"[%d,%d,%u,%d,%d,%d,%d,%d,%d,\"%s\",\"%s\",\"%s\",%d]",a.status,a.reg_last_err,n,ring,active,hold,(int)muted,duration,(int)lastcode,remote,codec,err,(int)a.expires);
 size_t pos=strlen(out)-1;
 pos+=snprintf(out+pos,sizeof out-pos,",%d,%d,%d,%d,[",selected,callslot,inbound,recorder>=0);
 for(int i=0;i<LINES;i++){
    pjsua_acc_info ai;int st=-1;
    if(lines[i].used&&!pjsua_acc_get_info(lines[i].id,&ai))st=ai.reg_last_err?0:ai.status;
    pos+=snprintf(out+pos,sizeof out-pos,"%s%d",i?",":"",st);
 }
 strcpy(out+pos,"]]");
 return out;
}
