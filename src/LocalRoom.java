package ir.qsip.box;
import android.security.keystore.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.net.Socket;
import javax.net.ssl.*;
final class LocalRoom{
 static void host(Room room,String ip,String a,String b){
  try{
   String name="box-local";
   KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
   if(!store.containsAlias(name)){
    KeyPairGenerator gen=KeyPairGenerator.getInstance("EC","AndroidKeyStore");
    gen.initialize(new KeyGenParameterSpec.Builder(name,KeyProperties.PURPOSE_SIGN|KeyProperties.PURPOSE_VERIFY)
     .setAlgorithmParameterSpec(new java.security.spec.ECGenParameterSpec("secp256r1"))
     .setDigests("SHA-256","SHA-384","SHA-512").build());gen.generateKeyPair();
   }
   X509Certificate cert=(X509Certificate)store.getCertificate(name);
   PrivateKey key=(PrivateKey)store.getKey(name,null);
   X509ExtendedKeyManager keys=new X509ExtendedKeyManager(){
    public String[] getClientAliases(String type,Principal[] list){return null;}
    public String chooseClientAlias(String[] type,Principal[] list,Socket socket){return null;}
    public String[] getServerAliases(String type,Principal[] list){return type.startsWith("EC")?new String[]{name}:null;}
    public String chooseServerAlias(String type,Principal[] list,Socket socket){return type.startsWith("EC")?name:null;}
    public String chooseEngineServerAlias(String type,Principal[] list,SSLEngine eng){return chooseServerAlias(type,list,null);}
    public X509Certificate[] getCertificateChain(String alias){return new X509Certificate[]{cert};}
    public PrivateKey getPrivateKey(String alias){return key;}
   };
   SSLContext ctx=SSLContext.getInstance("TLS");ctx.init(new KeyManager[]{keys},null,null);
   room.pin=Room.fingerprint(cert);
   if(!room.stopped)room.serve(ctx,ip,a,b);
  }catch(Exception e){room.issue=Lang.t("ساخت کلید ارتباط داخلی ممکن نشد");}
 }
}
