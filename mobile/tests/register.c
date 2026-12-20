#include "../core/phone.c"
#include <stdlib.h>
#include <unistd.h>
int main(int argc,char**argv){
 if(argc!=3)return 1;
 int r=qs_start("127.0.0.1","201","local-only","cert.pem",0,atoi(argv[1]),atoi(argv[2]),"test-auth");
 if(r)return 2;
 pjsua_set_null_snd_dev();
 for(int i=0;i<50;i++){
  usleep(50000);
  if(strstr(qs_info(),"[200,")||strstr(qs_info(),"[403,"))break;
 }
 puts(qs_info());
 pjsua_destroy2(PJSUA_DESTROY_NO_NETWORK);
}
