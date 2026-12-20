package ir.qsip.box;
import javax.net.ssl.*;
import java.io.*;
import java.net.*;
import java.security.*;
import java.security.cert.*;
import java.util.*;
import java.util.concurrent.*;
import java.nio.charset.StandardCharsets;

/** TLS relay. A link's sender is assigned only after authentication. */
final class Room {
 static final int PORT=5100;
 final String me;
 volatile String online="",issue="",pin="";
 volatile boolean stopped;
 volatile ServerSocket listener;
 volatile Socket connecting;
 final Map<String,Link> links=new ConcurrentHashMap<>();
 final BlockingQueue<String> inbox=new ArrayBlockingQueue<>(100);
 volatile java.util.function.Consumer<String> arrival;
 void deliver(String msg){
  if(!stopped&&inbox.offer(msg)&&arrival!=null)arrival.accept(msg);
 }
 final Semaphore cap=new Semaphore(6);
 Room(String id){me=id;}
 static String fingerprint(X509Certificate cert)throws GeneralSecurityException{
  byte[] sum=MessageDigest.getInstance("SHA-256").digest(cert.getEncoded());
  StringBuilder b=new StringBuilder();
  for(int i=0;i<16;i++)b.append(String.format(Locale.US,"%02x",sum[i]&255));
  return b.toString();
 }
 static void run(Runnable r){Thread t=new Thread(r,"BoxRoom");t.setDaemon(true);t.start();}
 static void close(Closeable s){try{if(s!=null)s.close();}catch(Exception ignored){}}
 void stop(){stopped=true;close(listener);close(connecting);for(Link l:links.values())l.closeLink();online="";inbox.clear();}
 class Link{
  final SSLSocket sock;
  final DataInputStream in;
  final DataOutputStream out;
  final BlockingQueue<String> queue=new ArrayBlockingQueue<>(48);
  volatile boolean closed;
  Link(SSLSocket s)throws Exception{
   sock=s;s.setSoTimeout(8000);s.startHandshake();
   in=new DataInputStream(s.getInputStream());out=new DataOutputStream(s.getOutputStream());
  }
  void closeLink(){closed=true;close(sock);}
  void send(String s){if(!queue.offer(s))closeLink();}
  void start(){
   run(()->{try{while(!stopped&&!closed){
    String data=queue.poll(8,TimeUnit.SECONDS);out.writeUTF(data==null?"":data);out.flush();
   }}catch(Exception ignored){}finally{closeLink();}});
  }
  void read(String id)throws Exception{
   sock.setSoTimeout(28000);
   while(!stopped&&!closed){
    String msg=in.readUTF();if(msg.isEmpty())continue;
    if(msg.length()>19000||msg.length()<4)break;
    if(me.equals("200"))forward(id,msg.substring(0,3),msg.substring(3));
    else if(msg.startsWith("000"))online=msg.substring(3);
    else deliver(msg);
   }
  }
 }
 void send(String to,String body){
  if(body.length()>18990||body.isEmpty())return;
  if(me.equals("200"))forward(me,to,body);
  else{Link l=links.get("200");if(l!=null)l.send(to+body);}
 }
 void forward(String from,String to,String data){
  if(from.equals(to)||!to.matches("20[012]"))return;
  if(to.equals(me)){deliver(from+data);return;}
  Link l=links.get(to);if(l!=null)l.send(from+data);
 }
 synchronized void presence(){
  online=stopped?"":"200"+(links.containsKey("201")?",201":"")+(links.containsKey("202")?",202":"");
  for(Link other:links.values())other.send("000"+online);
 }
 void accept(SSLSocket s,String a,String b){
  Link l=null;String id="";
  try{
   l=new Link(s);String value=l.in.readUTF();if(value.length()<15)return;
   id=value.substring(0,3);
   if(!id.equals("201")&&!id.equals("202"))return;
   String expect=id.equals("201")?a:b;
   if(!MessageDigest.isEqual(expect.getBytes(StandardCharsets.UTF_8),value.substring(3).getBytes(StandardCharsets.UTF_8)))return;
   if(stopped||links.putIfAbsent(id,l)!=null)return;
   l.start();presence();l.read(id);
  }catch(Exception ignored){}finally{
   if(l!=null&&links.remove(id,l))presence();
   close(s);cap.release();
  }
 }
 void serve(SSLContext ctx,String ip,String a,String b){
  try{
   listener=ctx.getServerSocketFactory().createServerSocket(PORT,5,InetAddress.getByName(ip));
   presence();
   while(!stopped){
    SSLSocket s=(SSLSocket)listener.accept();
    if(!cap.tryAcquire()){close(s);continue;}
    run(()->accept(s,a,b));
   }
  }catch(Exception e){if(!stopped)issue="راه‌اندازی ارتباط داخلی ممکن نشد";}
  finally{close(listener);online="";}
 }
 void join(String ip,String secret,String expected,Socket raw){
  connecting=raw;
  try{
   if(stopped)return;
   SSLContext ctx=SSLContext.getInstance("TLS");
   ctx.init(null,new TrustManager[]{new X509TrustManager(){
    public X509Certificate[] getAcceptedIssuers(){return new X509Certificate[0];}
    public void checkClientTrusted(X509Certificate[] c,String t)throws CertificateException{throw new CertificateException();}
    public void checkServerTrusted(X509Certificate[] c,String t)throws CertificateException{
     try{if(c.length>0&&fingerprint(c[0]).equals(expected))return;}catch(Exception ignored){}
     throw new CertificateException("pin");
    }
   }},null);
   raw.connect(new InetSocketAddress(ip,PORT),6000);
   SSLSocket s=(SSLSocket)ctx.getSocketFactory().createSocket(raw,ip,PORT,true);
   Link l=new Link(s);
   if(!fingerprint((X509Certificate)s.getSession().getPeerCertificates()[0]).equals(expected))return;
   l.out.writeUTF(me+secret);l.out.flush();
   links.put("200",l);l.start();l.read("200");
  }catch(Exception ignored){}finally{
   if(!stopped)issue="اتصال قطع شد. شبکه و کد اختصاصی داخلی را بررسی کنید.";
   close(raw);online="";links.clear();
  }
 }
}
