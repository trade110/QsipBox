#include <pjsua-lib/pjsua.h>
#include <openssl/rand.h>
#include <arpa/inet.h>
#include <time.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <stdint.h>
#include "pbx.h"

typedef struct {
 char name[9],secret[65],ip[48],nonce[33],challengeIP[48],scope[40];
 int port,challengePort,seq;
 long until,deadline;
} Extension;
static Extension users[8];
static int countGuests=2,configured;
static char handset[9]="200";
static char local[48];
static int active,prefix,localAcc,transport,defaultLine,last;
typedef struct {char ip[48],number[40];int port,acc,route,out;} Line;
static Line lines[5];
typedef struct {
 int first,second,want,ringing,bridged,stopping,handset,answered,slot,mask,reason;
 long begin,ring_at,retry[8],prompt_at;
 int phase,choice,player,agent,zero;
 unsigned long order;
 char targetNumber[40],caller[48];
} Call;
static Call calls[3];
static void reset(Call *q){memset(q,0,sizeof *q);q->player=q->first=q->second=q->slot=-1;}
static Call *available(int mask,int slot){
 Call *empty=NULL;
 for(Call *q=calls;q<calls+3;q++){
   if(q->first<0){if(!empty)empty=q;continue;}
   if((q->mask&mask)||(slot>=0&&q->slot==slot))return NULL;
 }
 return empty;
}
static Call *focus(void){
 Call *best=NULL;
 for(Call *q=calls;q<calls+3;q++)if(q->first>=0){if(q->handset)return q;if(!best)best=q;}
 return best?best:calls;
}
static pj_pool_t *pool;
static pjsip_auth_srv auth;
static pjsip_module registrar;
static long now(void){struct timespec ts;clock_gettime(CLOCK_MONOTONIC,&ts);return ts.tv_sec;}
static pj_str_t S(const char *s){return pj_str((char*)s);}
static int valid(const char *n){return n[0]&&strlen(n)<=32&&strspn(n,"0123456789")==strlen(n);}
// Slots are stable routing IDs. Public numbers may be one to eight digits.
int pb_plan(int count,const char **fields){
 if(active||count<1||count>9)return -1;
 for(int i=0;i<count;i++){
  const char *n=fields[i*2],*secret=fields[i*2+1];
  if(!valid(n)||strlen(n)>8||*n=='0'||(i&&(strlen(secret)<12||strlen(secret)>64)))return -1;
  for(int j=0;j<i;j++)if(!strcmp(fields[j*2],n)||(j&&!strcmp(fields[j*2+1],secret)))return -1;
 }
 memset(users,0,sizeof users);countGuests=count-1;strcpy(handset,fields[0]);
 for(int i=0;i<countGuests;i++){
  strcpy(users[i].name,fields[2*i+2]);strcpy(users[i].secret,fields[2*i+3]);
 }
 configured=1;return 0;
}
static int slotOf(const char *n){
 if(!strcmp(n,handset))return 200;
 for(int i=0;i<countGuests;i++)if(!strcmp(n,users[i].name))return 201+i;
 return 0;
}
static Extension *find(pj_str_t n){
 for(int i=0;i<countGuests;i++)if(!pj_strcmp2(&n,users[i].name))return &users[i];
 return NULL;
}
static int localPeer(const char *ip){
 struct in_addr a,b;
 if(prefix<8||prefix>32||inet_pton(AF_INET,ip,&a)!=1||inet_pton(AF_INET,local,&b)!=1)return 0;
 return (ntohl(a.s_addr^b.s_addr)>>(32-prefix))==0;
}
static int source(Line *l,pjsip_rx_data *r){
 return l->acc>=0&&r->pkt_info.src_port==l->port&&!strcmp(l->ip,r->pkt_info.src_name);
}
static int provider(pjsip_rx_data *r){
 for(int i=0;i<5;i++)if(source(&lines[i],r))return 1;
 return 0;
}
static pj_status_t lookup(pj_pool_t *p,const pj_str_t *realm,const pj_str_t *name,pjsip_cred_info *c){
 Extension *u=find(*name);
 if(!u||pj_strcmp2(realm,"QsipBox"))return PJSIP_EAUTHACCNOTFOUND;
 pj_bzero(c,sizeof *c);c->realm=S("QsipBox");c->username=S(u->name);c->scheme=S("digest");
 c->data_type=PJSIP_CRED_DATA_PLAIN_PASSWD;c->data=S(u->secret);return PJ_SUCCESS;
}
static pj_bool_t reject(pjsip_rx_data *r,int code){
 pjsip_endpt_respond_stateless(pjsua_get_pjsip_endpt(),r,code,NULL,NULL,NULL);return PJ_TRUE;
}
static pjsip_sip_uri *uri(pjsip_uri *v){
 if(!v||!PJSIP_URI_SCHEME_IS_SIP(v))return NULL;
 return (pjsip_sip_uri*)pjsip_uri_get_uri(v);
}
static void respond(pjsip_rx_data *r,pjsip_tx_data *t){
 if(pjsip_endpt_send_response2(pjsua_get_pjsip_endpt(),r,t,NULL,NULL))pjsip_tx_data_dec_ref(t);
}
static pj_bool_t guard(pjsip_rx_data *r){
 pjsip_msg *m=r->msg_info.msg;
 int method=m->line.req.method.id;
 if(!pj_stricmp2(&m->line.req.method.name,"REFER"))return reject(r,405);
 if(method!=PJSIP_REGISTER_METHOD&&method!=PJSIP_INVITE_METHOD)return PJ_FALSE;
 if(method==PJSIP_INVITE_METHOD&&r->msg_info.to->tag.slen)return PJ_FALSE;
 if(provider(r))return method==PJSIP_INVITE_METHOD?PJ_FALSE:PJ_TRUE;
 if(!localPeer(r->pkt_info.src_name))return PJ_TRUE;
 pjsip_sip_uri *from=uri(r->msg_info.from->uri),*to=uri(r->msg_info.to->uri);
 Extension *u=from?find(from->user):NULL;
 int reg=method==PJSIP_REGISTER_METHOD;
 if(!u||!to||(reg&&find(to->user)!=u))return reject(r,403);
 pjsip_sip_uri *target=uri(m->line.req.uri);
 if(!target||target->user.slen>32)return reject(r,400);
 char scope[40];
 snprintf(scope,sizeof scope,"%c%.*s",reg?'R':'I',(int)target->user.slen,target->user.ptr?target->user.ptr:"");
 pjsip_authorization_hdr *h=pjsip_msg_find_hdr(m,PJSIP_H_AUTHORIZATION,NULL);
 int code=0;
 int fresh=h&&!pj_stricmp2(&h->scheme,"digest")&&u->deadline>now()&&
    !strcmp(u->scope,scope)&&!strcmp(u->challengeIP,r->pkt_info.src_name)&&u->challengePort==r->pkt_info.src_port&&
    !pj_strcmp2(&h->credential.digest.nonce,u->nonce)&&!pj_strcmp2(&h->credential.digest.username,u->name)&&
    !pj_stricmp2(&h->credential.digest.qop,"auth");
 if(!fresh){
   unsigned char rnd[16];if(RAND_bytes(rnd,sizeof rnd)!=1)return reject(r,500);
   for(int j=0;j<16;j++)snprintf(u->nonce+2*j,3,"%02x",rnd[j]);
   u->deadline=now()+45;strcpy(u->scope,scope);strcpy(u->challengeIP,r->pkt_info.src_name);u->challengePort=r->pkt_info.src_port;
   pjsip_tx_data *t;
   if(!pjsip_endpt_create_response(pjsua_get_pjsip_endpt(),r,401,NULL,&t)){
     pj_str_t q=S("auth"),nonce=S(u->nonce);
     pjsip_auth_srv_challenge(&auth,&q,&nonce,NULL,PJ_FALSE,t);respond(r,t);
   }
   return PJ_TRUE;
 }
 char req[512];int bytes=pjsip_uri_print(PJSIP_URI_IN_REQ_URI,m->line.req.uri,req,sizeof req);
 if(bytes<=0||h->credential.digest.uri.slen!=bytes||memcmp(req,h->credential.digest.uri.ptr,bytes)||pjsip_auth_srv_verify(&auth,r,&code)!=PJ_SUCCESS)return reject(r,403);
 u->deadline=0;
 if(!reg){
    if(u->until<=now()||u->port!=r->pkt_info.src_port||strcmp(u->ip,r->pkt_info.src_name))return reject(r,403);
    r->endpt_info.mod_data[registrar.id]=&registrar;
    return PJ_FALSE;
 }
 pjsip_contact_hdr *c=pjsip_msg_find_hdr(m,PJSIP_H_CONTACT,NULL);
 pjsip_expires_hdr *e=pjsip_msg_find_hdr(m,PJSIP_H_EXPIRES,NULL);
 if(!c)return reject(r,400);
 unsigned ttl=c->expires==PJSIP_EXPIRES_NOT_SPECIFIED?(e?e->ivalue:180):c->expires;
 if(ttl>300)ttl=300;
 if(c->star)ttl=0;
 strcpy(u->ip,r->pkt_info.src_name);u->port=r->pkt_info.src_port;u->until=now()+ttl;
 pjsip_tx_data *t;
 if(!pjsip_endpt_create_response(pjsua_get_pjsip_endpt(),r,200,NULL,&t)){
  if(ttl){
   pjsip_contact_hdr *nc=pjsip_hdr_clone(t->pool,c);nc->expires=ttl;
   pjsip_msg_add_hdr(t->msg,(pjsip_hdr*)nc);
  }
  respond(r,t);
 }
 return PJ_TRUE;
}
static int routeFor(const char *n,int external,int slot){
 int dest=slotOf(n);
 if(dest)return dest==200||users[dest-201].until>now()?dest:0;
 if(external&&valid(n)&&strlen(n)>=7&&n[0]=='0'&&n[1]!='0'&&strlen(n)<=11&&slot>=0&&lines[slot].acc>=0){
   pjsua_acc_info a;if(!pjsua_acc_get_info(lines[slot].acc,&a)&&a.status==200&&a.expires>0)return 1;
 }
 return 0;
}
static int dial(const char *n,int dst,int *id,int slot){
 char buf[384];int acct=localAcc;
 if(dst==1){
  acct=lines[slot].acc;snprintf(buf,sizeof buf,"sip:%s@%s:%d;transport=udp",n,lines[slot].ip,lines[slot].port);
 }else if(dst>=201&&dst<=200+countGuests){
  Extension *u=&users[dst-201];snprintf(buf,sizeof buf,"sip:%s@%s:%d",u->name,u->ip,u->port);
 }else return -1;
 pjsua_call_setting c;pjsua_call_setting_default(&c);c.vid_cnt=0;c.txt_cnt=0;c.aud_cnt=1;
 pj_str_t dest=S(buf);
 return pjsua_call_make_call(acct,&dest,&c,NULL,NULL,id);
}
static int choose(char *n){
 if(strlen(n)>3&&n[0]=='9'&&n[1]>='1'&&n[1]<='5'&&n[2]=='0'){
   int i=n[1]-'1';memmove(n,n+2,strlen(n+2)+1);return i;
 }
 return defaultLine;
}
/* FIFO for authenticated service-number calls and optional carrier lines.
 * Agents are registered SIP guest slots only. No external forwarding. */
static int queue_mode,agent_bits,queue_timeout,queue_trunks,ivr_seconds;
static char service[9],announcement[512];
static unsigned long arrival;
int pb_center(int mode,const char *number,int bits,int timeout,int inbound,const char *path,int seconds){
 if(active||mode<0||mode>2)return -1;
 queue_mode=0;
 if(!mode)return 0;
 if(!valid(number)||strlen(number)>8||*number=='0'||slotOf(number)||bits<1||bits>=(1<<countGuests)||timeout<15||timeout>300)return -1;
 if(mode==2&&(!path||!*path||strlen(path)>=sizeof announcement||seconds<1||seconds>35))return -1;
 strcpy(service,number);agent_bits=bits;queue_timeout=timeout;queue_trunks=inbound;queue_mode=mode;
 if(mode==2){strcpy(announcement,path);ivr_seconds=seconds;}
 return 0;
}
static void stop_prompt(Call *q){
 if(q->player>=0){pjsua_player_destroy(q->player);q->player=-1;}
}
static void digit(int id,int code){
 for(Call *q=calls;q<calls+3;q++)if(q->first==id&&q->phase==1){
  if(code=='0'){q->choice=0;q->zero=1;}
  else if(code>'0'&&code<='8'&&(agent_bits&(1<<(code-'1'))))q->choice=code-'0';
 }
}
static int next_agent(Call *q){
 int busy=0,selected=q->choice?1<<(q->choice-1):agent_bits;
 for(Call *a=calls;a<calls+3;a++)if(a->first>=0)busy|=a->mask;
 for(int i=0;i<countGuests;i++){
  int bit=1<<i;
  if(!(selected&bit)||(busy&(bit<<1))||users[i].until<=now()||q->retry[i]>now())continue;
  int older=0;
  for(Call *a=calls;a<calls+3;a++)if(a->phase==2&&a->order<q->order&&(!a->choice||a->choice==i+1)&&!(a->mask&(bit<<1))&&a->retry[i]<=now())older=1;
  if(!older)return 201+i;
 }
 return 0;
}

static void incoming(pjsua_acc_id acc,int id,pjsip_rx_data *r){
 char targetNumber[40],caller[48];int slot=-1;
 int trunk=provider(r);
 pjsip_sip_uri *target=uri(r->msg_info.msg->line.req.uri),*from=uri(r->msg_info.from->uri);
 if((!trunk&&r->endpt_info.mod_data[registrar.id]!=&registrar)||!target||!from||target->user.slen>32||(!trunk&&(!localPeer(r->pkt_info.src_name)||!find(from->user)))){
   pjsua_call_answer(id,403,NULL,NULL);return;
 }
 snprintf(targetNumber,sizeof targetNumber,"%.*s",(int)target->user.slen,target->user.ptr);
 snprintf(caller,sizeof caller,"%.*s",(int)PJ_MIN(32,from->user.slen),from->user.ptr);
 if(!valid(caller))strcpy(caller,"unknown");
 if(trunk){
   int count=0;
   for(int i=0;i<5;i++)if(source(&lines[i],r)&&(!strcmp(targetNumber,lines[i].number)||!strcmp(targetNumber,"s"))){slot=i;count++;}
   if(count!=1){pjsua_call_answer(id,404,NULL,NULL);return;}
   int route=lines[slot].route;strcpy(targetNumber,route==200?handset:users[route-201].name);
 }else if(!strcmp(targetNumber,caller)){pjsua_call_answer(id,486,NULL,NULL);return;}
 else if(!slotOf(targetNumber)&&strlen(targetNumber)>3)slot=choose(targetNumber);
 if(queue_mode&&((trunk&&queue_trunks)||(!trunk&&!strcmp(targetNumber,service)))){
   int src=trunk?0:slotOf(caller);
   if(!trunk&&src<201){pjsua_call_answer(id,403,NULL,NULL);return;}
   int mask=src?1<<(src-200):0;
   Call *queued=available(mask,-1);
   if(!queued||!((agent_bits<<1)&~mask)){pjsua_call_answer(id,486,NULL,NULL);return;}
   queued->first=id;queued->begin=now();queued->slot=trunk?slot:-1;queued->mask=mask;
   queued->order=++arrival;queued->phase=queue_mode==2?1:2;queued->answered=queue_mode==2;
   strcpy(queued->caller,caller);
   if(pjsua_call_answer(id,queued->answered?200:180,NULL,NULL))queued->stopping=1;
   return;
 }
 int dst=routeFor(targetNumber,!trunk&&slot>=0&&lines[slot].out,slot);
 if(!dst){pjsua_call_answer(id,480,NULL,NULL);return;}
 int mask=(trunk?0:1<<(slotOf(caller)-200))|(dst==1?0:1<<(dst-200));
 Call *q=available(mask,slot);
 if(!q){pjsua_call_answer(id,486,NULL,NULL);return;}
 q->slot=slot;q->mask=mask;strcpy(q->caller,caller);strcpy(q->targetNumber,targetNumber);
 last=0;q->first=id;q->want=dst;q->ringing=dst==200;q->handset=q->ringing;q->begin=now();
 pjsua_call_answer(id,180,NULL,NULL);
}
static void state(int id,pjsip_event *ev){
 pjsua_call_info c;
 if(pjsua_call_get_info(id,&c))return;
 for(Call *q=calls;q<calls+3;q++)if(c.state==PJSIP_INV_STATE_DISCONNECTED&&(id==q->first||id==q->second)){
   if(q->phase==3&&id==q->second&&!q->bridged&&!q->stopping){
     q->second=-1;q->phase=2;q->mask&=~(1<<(q->agent-200));
     q->retry[q->agent-201]=now()+6;continue;
   }
   if(!q->stopping)q->reason=c.last_status;
   q->stopping=1;
 }
}
static void finish(Call *q){
 stop_prompt(q);
 q->stopping=1;
 if(q->first>=0&&pjsua_call_is_active(q->first))pjsua_call_hangup(q->first,q->reason>=400&&q->reason<600?q->reason:0,NULL,NULL);
 if(q->second>=0&&pjsua_call_is_active(q->second))pjsua_call_hangup(q->second,0,NULL,NULL);
 if(q->handset)pjsua_set_null_snd_dev();
 last=q->reason;reset(q);
}
static int live(int id,pjsua_call_info *c){
 return id>=0&&!pjsua_call_get_info(id,c)&&c->state==PJSIP_INV_STATE_CONFIRMED&&c->media_status==PJSUA_CALL_MEDIA_ACTIVE;
}
static int sound(void){
#ifdef __ANDROID__
 return pjsua_set_snd_dev(PJMEDIA_AUD_DEFAULT_CAPTURE_DEV,PJMEDIA_AUD_DEFAULT_PLAYBACK_DEV);
#else
 return 0;
#endif
}
static void step(Call *q){
 if(q->first<0)return;
 if(q->stopping||!pjsua_call_is_active(q->first)||(!q->bridged&&now()-q->begin>(q->phase?queue_timeout:45))||(q->bridged&&now()-q->begin>7200)){
    if(!q->stopping)q->reason=408;
    finish(q);return;
 }
 if(q->phase==1){
   pjsua_call_info ci;
   if(!live(q->first,&ci))return;
   if(!q->prompt_at){
     pj_str_t path=S(announcement);
     if(pjsua_player_create(&path,PJMEDIA_FILE_NO_LOOP,&q->player)||pjsua_conf_connect(pjsua_player_get_conf_port(q->player),ci.conf_slot)){
       q->reason=500;finish(q);return;
     }
     q->prompt_at=now();
   }
   if(!q->choice&&!q->zero&&now()-q->prompt_at<ivr_seconds+2)return;
   stop_prompt(q);q->phase=2;
 }
 if(q->phase==2){
   int agent=next_agent(q);if(!agent)return;
   q->agent=agent;q->phase=3;q->ring_at=now();q->mask|=1<<(agent-200);
   q->want=agent;strcpy(q->targetNumber,users[agent-201].name);
 }
 if(q->phase==3&&q->second>=0&&now()-q->ring_at>=15){
   int previous=q->second;q->second=-1;q->phase=2;q->mask&=~(1<<(q->agent-200));
   q->retry[q->agent-201]=now()+6;pjsua_call_hangup(previous,0,NULL,NULL);return;
 }
 if(q->want&&q->want!=200){
   int dst=q->want;q->want=0;
   if(dial(q->targetNumber,dst,&q->second,q->slot)){q->reason=503;finish(q);return;}
 }
 pjsua_call_info a,b;
 if(!q->handset&&!q->answered&&live(q->second,&b)){
   q->answered=1;if(pjsua_call_answer(q->first,200,NULL,NULL)){q->reason=500;finish(q);return;}
 }
 if(!q->bridged&&live(q->first,&a)&&(q->handset||live(q->second,&b))){
   int port=q->handset?0:b.conf_slot;
   if((q->handset&&sound())||pjsua_conf_connect(a.conf_slot,port)||pjsua_conf_connect(port,a.conf_slot)){
     q->reason=500;finish(q);return;
   }
   q->phase=0;q->bridged=1;q->begin=now();q->ringing=0;
 }
}
void pb_tick(void){
 if(!active)return;
 for(int k=0;k<12;k++)if(pjsua_handle_events(0)<=0)break;
 for(Call *q=calls;q<calls+3;q++)step(q);
}
int pb_action(const char *n){
 if(!active)return -1;
 Call *q=focus();
 if(!strcmp(n,"end")){if(q->first>=0&&q->handset){q->reason=q->ringing?486:200;finish(q);}return 0;}
 if(!strcmp(n,"answer")){
   if(!q->ringing)return -2;
   q->ringing=0;return pjsua_call_answer(q->first,200,NULL,NULL);
 }
 if(!valid(n))return -3;
 char tmp[40];strcpy(tmp,n);int slot=!slotOf(n)&&strlen(n)>3?choose(tmp):-1;n=tmp;
 int dest=routeFor(n,1,slot);if(!dest||dest==200)return -4;
 q=available(1|(dest==1?0:1<<(dest-200)),slot);if(!q)return -5;
 q->mask=1|(dest==1?0:1<<(dest-200));q->slot=slot;
 strcpy(q->caller,n);last=0;q->begin=now();q->handset=1;
 int rc=dial(n,dest,&q->first,slot);if(rc)reset(q);return rc;
}
const char *pb_info(void){
 static char json[512];int stat[5]={0},busy[5]={0};
 Call *q=focus();
 for(int i=0;i<5;i++)if(active&&lines[i].acc>=0){
   pjsua_acc_info a;if(!pjsua_acc_get_info(lines[i].acc,&a))stat[i]=a.reg_last_err?a.reg_last_err:a.status;
 }
 for(Call *item=calls;item<calls+3;item++)if(item->first>=0&&item->slot>=0)busy[item->slot]=1;
 int code=stat[0],err=0;
 snprintf(json,sizeof json,"[%d,%d,%d,%d,%d,%d,%d,\"%s\",%ld,%d,%d,[%d,%d,%d,%d,%d],[%d,%d,%d,%d,%d]]",active,code,err,(int)(users[0].until>now()),(int)(users[1].until>now()),q->first<0?0:q->ringing?1:q->bridged?3:2,last,q->caller,q->bridged?now()-q->begin:0,q->handset,q->slot,stat[0],stat[1],stat[2],stat[3],stat[4],busy[0],busy[1],busy[2],busy[3],busy[4]);
 int online=0;
 for(int i=0;i<countGuests;i++)if(users[i].until>now())online|=1<<i;
 int queued=0,ivr=0,offered=0;
 for(Call *a=calls;a<calls+3;a++){queued+=a->phase==2;ivr+=a->phase==1;offered+=a->phase==3;}
 size_t at=strlen(json)-1;snprintf(json+at,sizeof json-at,",%d,%d,%d,%d]",online,queued,ivr,offered);
 return json;
}
void pb_stop(void){
 if(!active)return;
 for(Call *q=calls;q<calls+3;q++)if(q->first>=0)finish(q);
 if(pool){pj_pool_release(pool);pool=NULL;}
 pjsua_destroy();
 memset(users,0,sizeof users);active=0;localAcc=-1;last=0;
}
#define OK(x) do{int e=(x);if(e){pb_stop();return e;}}while(0)
/* Preference order: A = PCMA, U = PCMU, G = G722, O = Opus. */
static char codec_order[5]="AUGO";
int pb_codecs(const char *order){
 if(active||!order||!*order||strlen(order)>4)return -1;
 for(const char *p=order;*p;p++)
  if(!strchr("AUGO",*p)||strchr(p+1,*p))return -1;
 strcpy(codec_order,order);
 return 0;
}
static int codec_priority(pj_str_t *id){
 char symbol=!pj_strnicmp2(id,"PCMA/",5)?'A':!pj_strnicmp2(id,"PCMU/",5)?'U':!pj_strnicmp2(id,"G722/",5)?'G':!pj_strnicmp2(id,"opus/",5)?'O':0;
 const char *at=symbol?strchr(codec_order,symbol):NULL;
 return at?240-20*(at-codec_order):0;
}

int pb_start(const char *ip,int bits,const char *k1,const char *k2,const char *host,const char *addr,int port,const char *number,const char *authname,const char *pass,int inbound,int outgoing){
 struct in_addr tmp;
 if(active||inet_pton(AF_INET,ip,&tmp)!=1||bits>32||bits<0||strlen(k1)>64||strlen(k2)>64||
   (bits&&(strlen(k1)<12||strlen(k2)<12||!strcmp(k1,k2)))||inbound<200||inbound>200+countGuests)return -1;
 if(*host&&(strlen(host)>180||strspn(host,"0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.-")!=strlen(host)||inet_pton(AF_INET,addr,&tmp)!=1||!valid(number)||port<1||port>65535||!pass[0]||!authname[0]))return -2;
 strcpy(local,ip);prefix=bits;localAcc=-1;defaultLine=0;
 for(int i=0;i<5;i++)lines[i].acc=-1;
 for(int i=0;i<3;i++)reset(calls+i);
 if(!configured){countGuests=2;strcpy(handset,"200");
 memset(users,0,sizeof users);strcpy(users[0].name,"201");strcpy(users[1].name,"202");
 strcpy(users[0].secret,k1);strcpy(users[1].secret,k2);}
 configured=0;
 int rc=pjsua_create();if(rc)return rc;active=1;
 pjsua_config cfg;pjsua_config_default(&cfg);cfg.thread_cnt=0;cfg.max_calls=8;
 cfg.cb.on_incoming_call=incoming;cfg.cb.on_call_state=state;cfg.cb.on_dtmf_digit=digit;
 pjsua_media_config mc;pjsua_media_config_default(&mc);mc.clock_rate=16000;mc.no_vad=1;
 pjsua_logging_config log;pjsua_logging_config_default(&log);log.msg_logging=0;log.console_level=1;
 OK(pjsua_init(&cfg,&log,&mc));
 pool=pjsua_pool_create("qsipbox",4096,2048);if(!pool){pb_stop();return -10;}
 pj_str_t realm=S("QsipBox");OK(pjsip_auth_srv_init(pool,&auth,&realm,lookup,0));
 memset(&registrar,0,sizeof registrar);registrar.id=-1;registrar.name=S("mod-qsipbox");
 registrar.priority=PJSIP_MOD_PRIORITY_UA_PROXY_LAYER-1;registrar.on_rx_request=guard;
 OK(pjsip_endpt_register_module(pjsua_get_pjsip_endpt(),&registrar));
 pjsua_transport_config tc;pjsua_transport_config_default(&tc);tc.port=bits?5098:0;tc.bound_addr=S(ip);
 OK(pjsua_transport_create(PJSIP_TRANSPORT_UDP,&tc,&transport));
 OK(pjsua_start());OK(pjsua_set_null_snd_dev());
 pjsua_codec_info list[64];unsigned n=64,enabled_count=0;OK(pjsua_enum_codecs(list,&n));
 for(unsigned i=0;i<n;i++){
   pj_str_t *id=&list[i].codec_id;
   int rank=codec_priority(id);
   if(rank)enabled_count++;
   OK(pjsua_codec_set_priority(id,rank));
 }
 if(!enabled_count){pb_stop();return -26;}
 pjsua_acc_config a;pjsua_acc_config_default(&a);
 char idbuf[320];
 snprintf(idbuf,sizeof idbuf,"sip:%s@%s",handset,ip);
 a.id=S(idbuf);a.transport_id=transport;a.rtp_cfg.port=24000;a.rtp_cfg.port_range=500;a.rtp_cfg.randomize_port=1;a.rtp_cfg.bound_addr=S(ip);
 a.allow_contact_rewrite=0;
 OK(pjsua_acc_add(&a,PJ_TRUE,&localAcc));
 if(*host){OK(pb_line(0,host,addr,port,number,authname,pass,inbound,outgoing));}
 return 0;
}
int pb_line(int slot,const char *host,const char *addr,int port,const char *number,const char *authname,const char *pass,int inbound,int outgoing){
 struct in_addr tmp;
 if(!active||slot<0||slot>4||lines[slot].acc>=0||inbound<200||inbound>200+countGuests||!*host||strlen(host)>180||strspn(host,"0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.-")!=strlen(host)||inet_pton(AF_INET,addr,&tmp)!=1||!valid(number)||port<1||port>65535||!pass[0]||!authname[0])return -2;
 for(int j=0;j<5;j++)if(lines[j].acc>=0&&lines[j].port==port&&!strcmp(lines[j].ip,addr)&&!strcmp(lines[j].number,number))return -6;
 Line *l=&lines[slot];l->route=inbound;l->out=outgoing;strcpy(l->ip,addr);strcpy(l->number,number);l->port=port;
 pjsua_acc_config a;pjsua_acc_config_default(&a);
 char idbuf[320],regbuf[320];
 a.transport_id=transport;a.rtp_cfg.port=24000;a.rtp_cfg.port_range=500;a.rtp_cfg.randomize_port=1;a.rtp_cfg.bound_addr=S(local);
   snprintf(idbuf,sizeof idbuf,"sip:%s@%s",number,host);
   snprintf(regbuf,sizeof regbuf,"sip:%s:%d;transport=udp",host,port);
   a.id=S(idbuf);a.reg_uri=S(regbuf);a.allow_contact_rewrite=1;a.cred_count=1;
   a.cred_info[0].realm=S("*");a.cred_info[0].scheme=S("digest");a.cred_info[0].username=S(authname);
   a.cred_info[0].data_type=PJSIP_CRED_DATA_PLAIN_PASSWD;a.cred_info[0].data=S(pass);
   a.reg_timeout=300;a.reg_retry_interval=60;a.reg_first_retry_interval=30;a.ka_interval=15;
   int id=-1;int rc=pjsua_acc_add(&a,PJ_FALSE,&id);
   if(!rc)l->acc=id;
   return rc;
}
