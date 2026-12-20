// Test-only adapter. Pass the actual Qsip 0.5.0 core directory via QSIP_CORE.
#include "phone.c"
#include <unistd.h>
int main(void){
 int rc=qs_start("127.0.0.1","201","test-extension-A","unused",0,5098,1,"201");
 if(rc||pjsua_set_null_snd_dev())return 2;
 puts("READY");fflush(stdout);
 char s[32];
 while(fgets(s,sizeof s,stdin)){
  s[strcspn(s,"\n")]=0;
  if(!strcmp(s,"quit"))break;
  if(!strcmp(s,"status"))puts(qs_info());
  else printf("rc %d\n",voice_action(s,"200"));
  fflush(stdout);
 }
 pjsua_destroy2(PJSUA_DESTROY_NO_NETWORK);
}
