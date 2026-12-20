#include <pjsua-lib/pjsua.h>
#include <unistd.h>
#include <poll.h>
#include <string.h>
#include <stdio.h>
#include <stdlib.h>
static int id=-1,acc=-1,op;
static pj_str_t S(char *x){return pj_str(x);}
static void incoming(int a,int c,pjsip_rx_data *r){id=c;pjsua_call_answer(c,180,NULL,NULL);}
static pj_bool_t reg(pjsip_rx_data *r){
 if(r->msg_info.msg->line.req.method.id!=PJSIP_REGISTER_METHOD)return PJ_FALSE;
 pjsip_tx_data *t;pjsip_endpt_create_response(pjsua_get_pjsip_endpt(),r,200,NULL,&t);
 pjsip_contact_hdr *c=pjsip_msg_find_hdr(r->msg_info.msg,PJSIP_H_CONTACT,NULL);
 if(c){pjsip_contact_hdr *o=pjsip_hdr_clone(t->pool,c);o->expires=300;pjsip_msg_add_hdr(t->msg,(pjsip_hdr*)o);}
 pjsip_endpt_send_response2(pjsua_get_pjsip_endpt(),r,t,NULL,NULL);return PJ_TRUE;
}
static pjsip_module m;
int main(int argc,char**argv){
 char *num=argv[1];op=!strncmp(num,"55500",5);
 pjsua_create();pjsua_config cfg;pjsua_config_default(&cfg);cfg.thread_cnt=0;cfg.cb.on_incoming_call=incoming;
 pjsua_logging_config log;pjsua_logging_config_default(&log);log.console_level=1;log.msg_logging=0;
 pjsua_media_config mc;pjsua_media_config_default(&mc);mc.no_vad=1;mc.clock_rate=16000;
 pjsua_init(&cfg,&log,&mc);
 if(op){m.id=-1;m.name=S("operator");m.priority=29;m.on_rx_request=reg;pjsip_endpt_register_module(pjsua_get_pjsip_endpt(),&m);}
 pjsua_transport_config t;pjsua_transport_config_default(&t);t.bound_addr=S("127.0.0.1");t.port=op?5086+atoi(num+5):0;
 if(pjsua_transport_create(PJSIP_TRANSPORT_UDP,&t,NULL))return 3;
 pjsua_start();pjsua_set_null_snd_dev();
 pjsua_acc_config a;pjsua_acc_config_default(&a);
 char uri[250];snprintf(uri,sizeof uri,"sip:%s@127.0.0.1",num);a.id=S(uri);a.rtp_cfg.bound_addr=S("127.0.0.1");a.rtp_cfg.port=atoi(argv[3]);a.allow_contact_rewrite=0;
 if(!op){
  a.reg_uri=S("sip:127.0.0.1:5098;transport=udp");a.cred_count=1;
  a.cred_info[0].realm=S("*");a.cred_info[0].scheme=S("digest");a.cred_info[0].username=S(num);a.cred_info[0].data=S(argv[2]);
 }
 if(pjsua_acc_add(&a,1,&acc))return 4;
 puts("READY");fflush(stdout);struct pollfd in={0,POLLIN,0};int recorder=-1,player=-1;
 for(int i=0;i<24000;i++){
  pjsua_handle_events(0);
  if(poll(&in,1,4)>0){
   char b[99];if(!fgets(b,sizeof b,stdin))break;b[strcspn(b,"\n")]=0;
   if(!strcmp(b,"quit"))break;
   int rc=0;
   if(!strcmp(b,"status")){
    pjsua_acc_info ai;pjsua_acc_get_info(acc,&ai);
    pjsua_call_info ci;memset(&ci,0,sizeof ci);if(id>=0&&pjsua_call_is_active(id))pjsua_call_get_info(id,&ci);
    printf("[%d,%d,%d]\n",ai.status,ci.state,ci.media_status);
    fflush(stdout);continue;
   }else if(!strcmp(b,"answer"))rc=pjsua_call_answer(id,200,NULL,NULL);
   else if(!strncmp(b,"key",3)){pj_str_t keys=S(b+3);rc=pjsua_call_dial_dtmf(id,&keys);}
   else if(!strcmp(b,"end"))pjsua_call_hangup_all();
   else if(!strcmp(b,"play")){
    pj_str_t path=S("tone.wav");rc=pjsua_player_create(&path,0,&player);
    if(!rc)rc=pjsua_conf_connect(pjsua_player_get_conf_port(player),pjsua_call_get_conf_port(id));
   }else if(!strcmp(b,"rec")){
    pj_str_t path=S("result.wav");rc=pjsua_recorder_create(&path,0,NULL,0,0,&recorder);
    if(!rc)rc=pjsua_conf_connect(pjsua_call_get_conf_port(id),pjsua_recorder_get_conf_port(recorder));
   }else if(!strcmp(b,"stop")){
    if(recorder>=0)pjsua_recorder_destroy(recorder);
    if(player>=0)pjsua_player_destroy(player);
    recorder=player=-1;
   }else{
    char dst[150];snprintf(dst,sizeof dst,"sip:%s@127.0.0.1:5098",b);pj_str_t d=S(dst);
    pjsua_call_setting cs;pjsua_call_setting_default(&cs);cs.txt_cnt=cs.vid_cnt=0;
    rc=pjsua_call_make_call(acc,&d,&cs,NULL,NULL,&id);
   }
   printf("rc %d\n",rc);fflush(stdout);
  }
 }
 pjsua_destroy2(PJSUA_DESTROY_NO_NETWORK);
}
