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
  h.configure(directory,keys);Room.run(()->h.serve(ctx,ip,"",""));Thread.sleep(400);
  for(int i=0;i<8;i++){int k=i;Room.run(()->clients[k].join(ip,keys[k],pin,new Socket()));}
  for(Room c:clients){
   for(int i=0;i<100&&c.online.split(",").length<9;i++)Thread.sleep(70);
   if(!directory.equals(c.numbers)||c.online.split(",").length!=9)throw new AssertionError(c.online);
  }
  clients[7].send("203","hello");
  if(!"208hello".equals(clients[2].inbox.poll(3,java.util.concurrent.TimeUnit.SECONDS)))throw new AssertionError();
  System.out.println("Eight TLS guests with variable-length directory, 910001 to 12345678 passed");
  for(Room c:clients)c.stop();h.stop();
 }
}
