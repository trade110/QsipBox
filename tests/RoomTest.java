package ir.qsip.box;
import java.net.*;
import java.security.*;
import javax.net.ssl.*;
import java.security.cert.X509Certificate;
class RoomTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  String ip="127.0.0.1",a="A12345678901234567",b="B12345678901234567";
  KeyStore store=KeyStore.getInstance("PKCS12");char[] pass="testing".toCharArray();
  try(java.io.FileInputStream in=new java.io.FileInputStream(args[0])){store.load(in,pass);}
  KeyManagerFactory km=KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());km.init(store,pass);
  SSLContext ctx=SSLContext.getInstance("TLS");ctx.init(km.getKeyManagers(),null,null);
  String pin=Room.fingerprint((X509Certificate)store.getCertificate("room"));
  Room h=new Room("200"),x=new Room("201"),y=new Room("202");
  h.configure("200,201,202",new String[2]);h.pin=pin;
  Room.run(()->h.serve(ctx,ip,"",""));Thread.sleep(450);
  final String one=h.invite("201","",5,2).split("/")[3],two=h.invite("202","",5,2).split("/")[3];
  Room wrong=new Room("201");wrong.join(ip,one,"invalid",new Socket());check(wrong.online.isEmpty());
  Room bad=new Room("201");bad.join(ip,b,pin,new Socket());check(bad.online.isEmpty());
  Room.run(()->x.join(ip,one,pin,new Socket()));Room.run(()->y.join(ip,two,pin,new Socket()));
  for(int n=0;n<50&&h.waiting.size()!=2;n++)Thread.sleep(80);
  h.decide("201",true);h.decide("202",true);
  for(int i=0;i<50&&!x.online.equals("200,201,202");i++)Thread.sleep(80);
  check(x.online.equals("200,201,202"));System.out.println("TLS pin, secret rejection and presence OK");
  x.send("202","سلام");y.send("200","hello");h.send("201","offer");
  for(Room r:new Room[]{h,x,y}){
   String s=r.inbox.poll(3,java.util.concurrent.TimeUnit.SECONDS);check(s!=null&&s.equals(r==h?"202hello":r==x?"200offer":"201سلام"));
  }
  System.out.println("200 -> 201 -> 202 -> 200 confidential transport and UTF-8 chat routing OK");
  if(args.length>1){
   System.out.println("READY");
   java.io.BufferedReader stdin=new java.io.BufferedReader(new java.io.InputStreamReader(System.in,java.nio.charset.StandardCharsets.UTF_8));
   String line;
   while((line=stdin.readLine())!=null){
    boolean host=line.startsWith("200");
    Room src=host?h:x,dst=host?x:h;
    src.send(host?"201":"200",line.substring(3));
    String got=dst.inbox.poll(3,java.util.concurrent.TimeUnit.SECONDS);
    check(line.equals(got));System.out.println(got);
   }
  }
  x.stop();y.stop();h.stop();
 }
}
