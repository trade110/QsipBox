// Test-only adapter. Pass the actual Qsip 0.5.0 core directory via QSIP_CORE.
#include "phone.c"
#include <unistd.h>
int main(void){
 int plan=getenv("PLAN")!=NULL;const char *number=plan?"12345678":"201";
 int rc=qs_start("127.0.0.1",number,plan?"test-extension-C":"test-extension-A","unused",0,5098,1,number);
 if(rc||pjsua_set_null_snd_dev())return 2;
 puts("READY");fflush(stdout);
 char s[32];
 while(fgets(s,sizeof s,stdin)){
  s[strcspn(s,"\n")]=0;
  if(!strcmp(s,"quit"))break;
  if(!strcmp(s,"status"))puts(qs_info());
  else printf("rc %d\n",voice_action(s,plan?"7":"200"));
  fflush(stdout);
 }
 pjsua_destroy2(PJSUA_DESTROY_NO_NETWORK);
}
