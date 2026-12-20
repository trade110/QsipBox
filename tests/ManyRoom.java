package ir.qsip.box;
import java.net.Socket;
import java.security.KeyStore;
import javax.net.ssl.*;
import java.security.cert.X509Certificate;
public class ManyRoom{
 public static void main(String[] args)throws Exception{
  String ip="127.0.0.1",directory="7,12,4321,12345678,99999,66,890,9511,910001";
  KeyStore store=KeyStore.getInstance("PKCS12");char[] pass="testing".toCharArray();
  try(java.io.FileInputStream in=new java.io.FileInputStream(args[0])){store.load(in,pass);}
  KeyManagerFactory km=KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());km.init(store,pass);
  SSLContext ctx=SSLContext.getInstance("TLS");ctx.init(km.getKeyManagers(),null,null);
  String pin=Room.fingerprint((X509Certificate)store.getCertificate("room"));
  String[] keys=new String[8];Room[] clients=new Room[8];Room h=new Room("200");
  for(int i=0;i<8;i++){clients[i]=new Room(""+(201+i));keys[i]="01234567891234567"+i;}
  h.pin=pin;h.configure(directory,keys);Room.run(()->h.serve(ctx,ip,"",""));Thread.sleep(400);
  for(int i=0;i<8;i++){int k=i;
   keys[k]=h.invite(""+(201+i),"",5,2).split("/")[3];Room.run(()->clients[k].join(ip,keys[k],pin,new Socket()));}
  for(int k=0;k<100&&h.waiting.size()<8;k++)Thread.sleep(70);
  if(h.waiting.size()!=8)throw new AssertionError(h.states());
  clients[0].send("202","blocked");clients[0].send("200","first");
  if(!"201first".equals(h.inbox.poll(3,java.util.concurrent.TimeUnit.SECONDS))||clients[1].inbox.size()!=0)throw new AssertionError();
  for(Room c:clients)h.decide(c.me,true);
  for(Room c:clients){
   for(int i=0;i<100&&c.online.split(",").length<9;i++)Thread.sleep(70);
   if(!directory.equals(c.numbers)||c.online.split(",").length!=9)throw new AssertionError(c.online);
  }
  clients[7].send("203","hello");
  if(!"208hello".equals(clients[2].inbox.poll(3,java.util.concurrent.TimeUnit.SECONDS)))throw new AssertionError();
  System.out.println("Eight TLS guests with variable-length directory, 910001 to 12345678 passed");
  h.decide("201",false);
  Room replay=new Room("201");replay.join(ip,keys[0],pin,new Socket());
  if(h.links.containsKey("201"))throw new AssertionError();
  String old=h.invite("201","",1,1);
  String invite=h.invite("201","",1,1);
  if(!h.ticket("201").equals(invite)||old.equals(invite)||!h.ticket("202").isEmpty())throw new AssertionError("ticket retrieval");
  replay.join(ip,old.split("/")[3],pin,new Socket());
  if(h.links.containsKey("201"))throw new AssertionError();
  for(Room c:clients)c.stop();h.stop();
  Room hub=new Room("200");hub.configure(directory,keys);hub.pin=pin;
  Room.run(()->hub.serve(ctx,"::","",""));Thread.sleep(350);
  String[] f=hub.invite("201","::1",1,1).split("/");
  Room visitor=new Room("201");
  Room.run(()->visitor.join(f[1],f[3],pin,new Socket()));
  for(int j=0;j<40&&visitor.online.isEmpty();j++)Thread.sleep(100);
  if(!visitor.online.equals("200,201"))throw new AssertionError(hub.states());
  visitor.send("200","direct");
  if(!"201direct".equals(hub.inbox.poll(3,java.util.concurrent.TimeUnit.SECONDS)))throw new AssertionError();
  hub.decide("201",false);visitor.stop();hub.stop();
  System.out.println("Direct IPv6, pending isolation, revoke and replay passed");
 }
}
