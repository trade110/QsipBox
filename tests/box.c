#include <stdlib.h>
#include "pbx.h"
#include <stdio.h>
#include <poll.h>
#include <unistd.h>
#include <string.h>
int main(){
 int rc=pb_start("127.0.0.1",32,"test-extension-A","test-extension-B",getenv("LOCAL_ONLY")?"":"127.0.0.1","127.0.0.1",5087,"555001","555001","test-operator",201,!getenv("BLOCK_OUT"));
 if(!rc&&getenv("MULTI"))for(int i=1;i<5;i++){char n[16];snprintf(n,sizeof n,"55500%d",i+1);rc=pb_line(i,"127.0.0.1","127.0.0.1",i==1?5088:i==2?5089:5087,n,n,"dummy",i==1?202:200,1);if(rc)break;}
 if(rc){printf("failed %d\n",rc);return 1;}
 puts("READY");fflush(stdout);
 struct pollfd in={0,POLLIN,0};
 for(int i=0;i<20000;i++){
   pb_tick();
   if(poll(&in,1,5)>0){
    char b[99];if(!fgets(b,sizeof b,stdin))break;b[strcspn(b,"\n")]=0;
    if(!strcmp(b,"quit"))break;
    if(!strcmp(b,"status"))puts(pb_info());else printf("rc %d\n",pb_action(b));
    fflush(stdout);
   }
 }
 pb_stop();
}
