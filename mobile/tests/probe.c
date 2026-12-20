// Local test peer only. No registration and no network exposure.
#include "../core/phone.c"
#include <stdlib.h>
#include <unistd.h>
#define OK(x) do{int err=(x); if(err){fprintf(stderr,"%s failed %d\n",#x,err);return 2;}}while(0)
int main(int argc,char **argv){
    if(argc!=3)return 1;
    if(adjust(100,100,230)!=92||adjust(100,100,58)!=102||adjust(100,100,0)!=100||adjust(50,0,65)!=0)return 13;
    int recv=atoi(argv[1]);
    OK(pjsua_create());ready=1;
    pjsua_config c;pjsua_config_default(&c);c.cb.on_call_state=state;c.cb.on_incoming_call=incoming;
    pjsua_logging_config l;pjsua_logging_config_default(&l);l.console_level=2;l.msg_logging=0;
    pjsua_media_config m;pjsua_media_config_default(&m);m.no_vad=1;m.clock_rate=48000;
    OK(pjsua_init(&c,&l,&m));
    pjsua_transport_config t;pjsua_transport_config_default(&t);
    t.bound_addr=str("127.0.0.1");t.port=recv?5061:0;
    t.tls_setting.ca_list_file=str(getenv("BAD_CA")?"other.pem":"cert.pem");t.tls_setting.verify_server=1;
    t.tls_setting.cert_file=str("cert.pem");t.tls_setting.privkey_file=str("key.pem");
    OK(pjsua_transport_create(PJSIP_TRANSPORT_TLS,&t,NULL));
    OK(pjsua_start());OK(pjsua_set_null_snd_dev());
    OK(voice_profile(atoi(argv[2])));
    if(voice_profile(99)==0)return 8;
    strcpy(domain,"127.0.0.1");
    pjsua_acc_config a;pjsua_acc_config_default(&a);
    a.id=str(recv?"sip:12@127.0.0.1":"sip:11@127.0.0.1");
    a.use_srtp=PJMEDIA_SRTP_MANDATORY;a.srtp_secure_signaling=1;
    a.rtp_cfg.bound_addr=str(domain);a.rtp_cfg.port=recv?41000:42000;
    OK(pjsua_acc_add(&a,1,&account));
    if(recv){puts("READY");fflush(stdout);}else OK(voice_action("call","12"));
    int id=-1;
    for(int i=0;i<200;i++){
        usleep(20000);int ids[2];unsigned n=2;pjsua_enum_calls(ids,&n);
        if(!n)continue;
        id=ids[0];pjsua_call_info ci;if(pjsua_call_get_info(id,&ci))continue;
        if(recv&&ci.state==PJSIP_INV_STATE_EARLY)OK(voice_action("answer",""));
        if(ci.state==PJSIP_INV_STATE_CONFIRMED&&ci.media_status==PJSUA_CALL_MEDIA_ACTIVE)break;
    }
    puts(voice_status());fflush(stdout);
    if(id<0)return 9;
    if(voice_profile(1)==0)return 9;
    if(getenv("NEGATIVE")) { return 10; }
    int slot=pjsua_call_get_conf_port(id),obj;
    if(slot<=0)return 4;
    if(recv){
        pj_str_t file=str("mic.wav");
        OK(pjsua_player_create(&file,0,&obj));
        recordSource=pjsua_player_get_conf_port(obj);
        OK(voice_action("record","out.wav"));
        OK(pjsua_conf_connect(slot,0));OK(pjsua_conf_connect(recordSource,slot));
        OK(qs_gain(100,100));
        unsigned in=0,out=0;
        for(int i=0;i<30;i++){
          usleep(25000);unsigned m=levels(slot);
          if((m&255)>out)out=m&255;
          if((m>>8)>in)in=m>>8;
        }
        printf("meter in=%u out=%u\n",in,out);fflush(stdout);
        if(!in||!out||qs_gain(250,50)==0)return 12;
        OK(qs_gain(45,0));
        usleep(150000);OK(voice_action("finish",""));
        OK(pjsua_player_destroy(obj));
    }else{
        pj_str_t file=str("in.wav");OK(pjsua_player_create(&file,0,&obj));
        OK(pjsua_conf_connect(pjsua_player_get_conf_port(obj),slot));usleep(1100000);
        OK(pjsua_player_destroy(obj));
    }
    pjsua_destroy2(PJSUA_DESTROY_NO_NETWORK);return 0;
}
