package ir.qsip.box;
import java.net.*;
import java.security.*;
import javax.net.ssl.*;
import java.security.cert.X509Certificate;
class TeamWire {
 static void check(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  String ip="127.0.0.1",a="A12345678901234567",b="B12345678901234567";
  KeyStore store=KeyStore.getInstance("PKCS12");char[] pass="testing".toCharArray();
  try(java.io.FileInputStream in=new java.io.FileInputStream(args[0])){store.load(in,pass);}
  KeyManagerFactory km=KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());km.init(store,pass);
  SSLContext ctx=SSLContext.getInstance("TLS");ctx.init(km.getKeyManagers(),null,null);
  String pin=Room.fingerprint((X509Certificate)store.getCertificate("room"));
  Room h=new Room("200");TeamRoom x=new TeamRoom("201");
  h.configure("7,4321",new String[1]);h.pin=pin;
  Room.run(()->h.serve(ctx,ip,"",""));Thread.sleep(550);
  String[] f=h.invite("201","",5,2).split("/");
  Room.run(()->x.join(f[1],f[3],f[4],new Socket()));
  for(int n=0;n<50&&x.online.isEmpty();n++)Thread.sleep(80);
  check(h.waiting.contains("201"));check(x.online.equals("200,201"));h.decide("201",true);
  System.out.println("Box and Plus TLS connection and approval OK");
  {
   System.out.println("READY");
   java.io.BufferedReader stdin=new java.io.BufferedReader(new java.io.InputStreamReader(System.in,java.nio.charset.StandardCharsets.UTF_8));
   String line;
   while((line=stdin.readLine())!=null){
    boolean host=line.startsWith("200");

    if(host)h.send("201",line.substring(3));else x.send("200",line.substring(3));
    String got=(host?x.inbox:h.inbox).poll(3,java.util.concurrent.TimeUnit.SECONDS);
    check(line.equals(got));System.out.println(got);
   }
  }
  x.stop();h.stop();
 }
}
