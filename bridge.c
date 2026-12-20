#include <jni.h>
#include "pbx.h"
#define F(n) Java_ir_qsip_box_Router_##n
JNIEXPORT jint JNICALL F(boot)(JNIEnv*e,jobject self,jobjectArray args,jint prefix,jint port,jint dst,jboolean out){
 const char *a[8];jstring v[8];
 for(int i=0;i<8;i++){v[i]=(*e)->GetObjectArrayElement(e,args,i);a[i]=(*e)->GetStringUTFChars(e,v[i],NULL);}
 int rc=pb_start(a[0],prefix,a[1],a[2],a[3],a[4],port,a[5],a[6],a[7],dst,out);
 for(int i=0;i<8;i++)(*e)->ReleaseStringUTFChars(e,v[i],a[i]);
 return rc;
}
JNIEXPORT void JNICALL F(tick)(JNIEnv*e,jobject s){pb_tick();}
JNIEXPORT jstring JNICALL F(info)(JNIEnv*e,jobject s){return (*e)->NewStringUTF(e,pb_info());}
JNIEXPORT jint JNICALL F(act)(JNIEnv*e,jobject s,jstring cmd){const char *c=(*e)->GetStringUTFChars(e,cmd,NULL);int r=pb_action(c);(*e)->ReleaseStringUTFChars(e,cmd,c);return r;}
JNIEXPORT void JNICALL F(shutdown)(JNIEnv*e,jobject s){pb_stop();}
JNIEXPORT jint JNICALL F(addLine)(JNIEnv*e,jobject self,jint slot,jobjectArray args,jint port,jint dst,jboolean out){
 const char *a[5];jstring v[5];
 for(int i=0;i<5;i++){v[i]=(*e)->GetObjectArrayElement(e,args,i);a[i]=(*e)->GetStringUTFChars(e,v[i],NULL);}
 int rc=pb_line(slot,a[0],a[1],port,a[2],a[3],a[4],dst,out);
 for(int i=0;i<5;i++)(*e)->ReleaseStringUTFChars(e,v[i],a[i]);
 return rc;
}

JNIEXPORT jint JNICALL F(plan)(JNIEnv*e,jobject self,jobjectArray args){
 int n=(*e)->GetArrayLength(e,args);
 if(n<2||n>18||n%2)return -1;
 const char *a[18];jstring v[18];int i=0,rc=-1;
 for(;i<n;i++){
  v[i]=(*e)->GetObjectArrayElement(e,args,i);
  if(!v[i]||!(a[i]=(*e)->GetStringUTFChars(e,v[i],NULL)))break;
 }
 if(i==n)rc=pb_plan(n/2,a);
 while(i>0){i--;(*e)->ReleaseStringUTFChars(e,v[i],a[i]);}
 return rc;
}
JNIEXPORT jint JNICALL F(codecs)(JNIEnv*e,jobject self,jstring order){
 const char *value=(*e)->GetStringUTFChars(e,order,NULL);
 if(!value)return -1;
 int result=pb_codecs(value);
 (*e)->ReleaseStringUTFChars(e,order,value);
 return result;
}
JNIEXPORT jint JNICALL F(center)(JNIEnv *e,jobject self,jint mode,jstring number,jint agents,jint timeout,jboolean trunks,jstring path,jint length){
 const char *n=(*e)->GetStringUTFChars(e,number,NULL);
 const char *p=(*e)->GetStringUTFChars(e,path,NULL);
 int result=n&&p?pb_center(mode,n,agents,timeout,trunks,p,length):-1;
 if(n)(*e)->ReleaseStringUTFChars(e,number,n);
 if(p)(*e)->ReleaseStringUTFChars(e,path,p);
 return result;
}
