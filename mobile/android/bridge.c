#include <jni.h>
#include "phone.h"
#define FN(name) Java_ir_voice_Phone_##name
#define GET(x) const char *x=(*e)->GetStringUTFChars(e,j##x,0)
#define DROP(x) (*e)->ReleaseStringUTFChars(e,j##x,x)
JNIEXPORT jint JNICALL FN(start)(JNIEnv*e,jobject o,jstring jh,jstring ju,jstring jp,jstring jc,jint profile,jint port,jint mode,jstring ja,jint slot,jint rtp,jint seconds){qs_network(rtp,seconds);
    GET(h); GET(u); GET(p); GET(c);
    GET(a);int r=add_line(h,u,p,c,profile,port,mode,a,slot);DROP(a);
    DROP(c); DROP(p); DROP(u); DROP(h);return r;
}
JNIEXPORT jint JNICALL FN(action)(JNIEnv*e,jobject o,jstring jcmd,jstring jarg){
    GET(cmd);GET(arg);int r=voice_action(cmd,arg);DROP(cmd);DROP(arg);return r;
}
JNIEXPORT jint JNICALL FN(profile)(JNIEnv*e,jobject o,jint p){return voice_profile(p);}
JNIEXPORT jbyteArray JNICALL FN(status)(JNIEnv*e,jobject o){
    const char *s=qs_info();int n=0;while(s[n])n++;
    jbyteArray b=(*e)->NewByteArray(e,n);(*e)->SetByteArrayRegion(e,b,0,n,(const jbyte*)s);return b;
}
JNIEXPORT void JNICALL FN(stop)(JNIEnv*e,jobject o){voice_stop();}
JNIEXPORT jint JNICALL FN(meter)(JNIEnv*e,jobject o){return (jint)qs_meter();}
JNIEXPORT jint JNICALL FN(gain)(JNIEnv*e,jobject o,jint mic,jint spk){return qs_gain(mic,spk);}
JNIEXPORT jint JNICALL FN(rules)(JNIEnv*e,jobject o,jint f){return qs_rules(f);}
JNIEXPORT jint JNICALL FN(identity)(JNIEnv*e,jobject o,jstring jh,jint p,jstring jca,jstring jcert,jstring jk){
    GET(h);GET(ca);GET(cert);GET(k);
    int r=qs_identity(h,p,ca,cert,k);
    DROP(k);DROP(cert);DROP(ca);DROP(h);return r;
}
