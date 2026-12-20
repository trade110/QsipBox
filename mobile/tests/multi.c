#include "../core/phone.c"
#include <stdlib.h>
#include <unistd.h>
int main(int argc,char **argv){
 if(argc!=2)return 1;
 char ext[12];
 for(int i=0;i<4;i++){
  snprintf(ext,sizeof ext,"%d",201+i);
  if(add_line("127.0.0.1",ext,"lab","unused",i,atoi(argv[1]),1,ext,i))return 2;
  if(!i)pjsua_set_null_snd_dev();
 }
 for(int i=0;i<60;i++){
  usleep(50000);
  if(strstr(qs_info(),"[200,200,200,200]"))break;
 }
 puts(qs_info());
 if(!strstr(qs_info(),"[200,200,200,200]"))return 3;
 if(voice_action("select","1")||selected!=1||account!=lines[1].id)return 4;
 if(voice_action("remove","1")||selected!=0)return 5;
 puts(qs_info());pjsua_destroy2(PJSUA_DESTROY_NO_NETWORK);
 return 0;
}
