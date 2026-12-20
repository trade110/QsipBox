#include "../core/phone.c"
#include <stdlib.h>
#include <unistd.h>
static char ca[8192],cert[8192],key[8192];
static void load(const char *file,char *buf){FILE *fp=fopen(file,"rb");if(!fp)exit(5);size_t n=fread(buf,1,8191,fp);buf[n]=0;fclose(fp);}
int main(int argc,char**argv){
 if(argc!=3)return 1;
 int port=atoi(argv[1]);
 if(atoi(argv[2])){
   load("authority/server.pem",ca);load("client.pem",cert);load("client.key",key);
   if(qs_identity("127.0.0.1",port,ca,cert,key))return 2;
   if(qs_start("127.0.0.1","201","local-only","ignored",0,port,1,"201")!=-21)return 3;
   if(qs_start("other.test","201","local-only","ignored",0,port,0,"201")!=-21)return 4;
 }
 int rc=qs_start("127.0.0.1","201","local-only","authority/server.pem",0,port,0,"201");
 if(rc){printf("start %d\n",rc);return 6;}
 pjsua_set_null_snd_dev();
 for(int i=0;i<38;i++){usleep(50000);if(strstr(qs_info(),"[200,"))break;}
 puts(qs_info());
 pjsua_destroy2(PJSUA_DESTROY_NO_NETWORK);
 return 0;
}
