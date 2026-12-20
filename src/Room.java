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
 volatile String numbers="";
 String[] access;
 void configure(String numbers,String[] keys){
  this.numbers=numbers;
  this.access=keys.clone();
 }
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
 final Semaphore cap=new Semaphore(12);
 Room(String id){me=id;}
 static String fingerprint(X509Certificate cert)throws GeneralSecurityException{
  byte[] sum=MessageDigest.getInstance("SHA-256").digest(cert.getEncoded());
  StringBuilder b=new StringBuilder();
  for(int i=0;i<16;i++)b.append(String.format(Locale.US,"%02x",sum[i]&255));
  return b.toString();
 }
 static void run(Runnable r){Thread t=new Thread(r,"BoxRoom");t.setDaemon(true);t.start();}
 static void close(Closeable s){try{if(s!=null)s.close();}catch(Exception ignored){}}
 volatile SSLContext context;
 volatile String local;
 final Map<String,Ticket> tickets=new ConcurrentHashMap<>();
 final Set<String> waiting=Collections.newSetFromMap(new ConcurrentHashMap<String,Boolean>());
 static String random(){return UUID.randomUUID().toString().replace("-","");}
 static class Ticket{
  final String secret=random();
  final long until;
  final int grace;
  String payload;
  Ticket(int minutes,int grace){until=System.nanoTime()+TimeUnit.MINUTES.toNanos(minutes);this.grace=grace;}
  boolean valid(){return System.nanoTime()<until;}
 }
 static boolean endpoint(String e){
  return e!=null&&e.length()<=120&&(e.matches("[a-zA-Z0-9][a-zA-Z0-9.-]{1,118}[a-zA-Z0-9]")||e.matches("[a-fA-F0-9:]{2,45}"));
 }
 synchronized String ticket(String id){
  Ticket t=tickets.get(id);
  return t==null||!t.valid()||stopped?"":t.payload;
 }
 synchronized String invite(String id,String addr,int minutes,int grace){
  if(!me.equals("200")||stopped||context==null||pin.isEmpty()||!id.matches("20[1-8]")||Integer.parseInt(id)-201>=access.length||links.containsKey(id)||minutes<1||minutes>60||grace<1||grace>60)return "";
  boolean remote=!addr.isEmpty();
  if(remote?!endpoint(addr)||!"::".equals(local):local==null||"::".equals(local))return "";
  cancel(id);
  Ticket t=new Ticket(minutes,grace);tickets.put(id,t);
  return t.payload="QB2/"+(remote?addr:local)+"/"+id+"/"+t.secret+"/"+pin+"/"+(remote?"D":"-");
 }
 void cancel(String id){tickets.remove(id);}
 synchronized void decide(String id,boolean allow){
  if(!me.equals("200"))return;
  if(allow){if(waiting.remove(id))presence();return;}
  cancel(id);waiting.remove(id);Link l=links.remove(id);if(l!=null)l.closeLink();presence();
 }
 synchronized String states(){
  StringBuilder b=new StringBuilder();
  for(int i=201;i<=208;i++){
   String id=""+i;Ticket t=tickets.get(id);
   if(t!=null&&!t.valid()){cancel(id);t=null;}
   b.append(waiting.contains(id)?"P":links.containsKey(id)?"A":t==null?"-":"Q");
  }
  return b.toString();
 }
 synchronized boolean admit(String id,Link l,String value,String a,String b){
  if(stopped||links.containsKey(id))return false;
  Ticket t=tickets.get(id);
  if(t==null||!t.valid())return false;
  String expect=t.secret;
  if(expect==null||expect.length()<12||!MessageDigest.isEqual(expect.getBytes(StandardCharsets.UTF_8),value.getBytes(StandardCharsets.UTF_8)))return false;
  links.put(id,l);
  {
   tickets.remove(id);waiting.add(id);
   run(()->{try{
    long until=System.nanoTime()+TimeUnit.MINUTES.toNanos(t.grace);
    while(System.nanoTime()<until){
     if(stopped||links.get(id)!=l||!waiting.contains(id))return;
     Thread.sleep(1000);
    }
   }catch(Exception ignored){}
    synchronized(this){if(links.get(id)==l&&waiting.contains(id))decide(id,false);}
   });
  }
  return true;
 }
 synchronized void stop(){stopped=true;for(String id:tickets.keySet())cancel(id);close(listener);close(connecting);for(Link l:links.values())l.closeLink();online="";inbox.clear();}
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
    if(me.equals("200"))receive(this,id,msg);
    else if(msg.startsWith("000")){
     String[] list=msg.substring(3).split(";",2);
     if(list.length==2&&list[1].matches("[1-9][0-9]{0,7}(,[1-9][0-9]{0,7}){1,8}"))numbers=list[1];
     if(list.length==2&&list[1].startsWith("@")&&list[1].matches("@[0-9]{1,8},[0-9]{1,8}")){
      String[] pair=list[1].substring(1).split(",");
      StringBuilder labels=new StringBuilder(pair[0]);
      for(int i=201;i<Integer.parseInt(me);i++)labels.append(",");
      numbers=labels.append(",").append(pair[1]).toString();
     }
     online=list[0];
    }
    else deliver(msg);
   }
  }
 }
 void send(String to,String body){
  if(body.length()>18990||body.isEmpty())return;
  if(me.equals("200"))forward(me,to,body);
  else{Link l=links.get("200");if(l!=null)l.send(to+body);}
 }
 synchronized void receive(Link source,String id,String msg){
  if(links.get(id)==source&&!source.closed)forward(id,msg.substring(0,3),msg.substring(3));
 }
 synchronized void forward(String from,String to,String data){
  if(!from.equals(me)&&!to.equals(me)&&(waiting.contains(from)||waiting.contains(to)))return;
  if(from.equals(to)||!to.matches("20[0-8]"))return;
  if(to.equals(me)){deliver(from+data);return;}
  Link l=links.get(to);if(l!=null)l.send(from+data);
 }
 synchronized void presence(){
  StringBuilder ids=new StringBuilder("200");
  for(int i=201;i<=208;i++)if(links.containsKey(""+i))ids.append(",").append(i);
  online=stopped?"":ids.toString();
  String approved="200";
  for(String k:links.keySet())if(!waiting.contains(k))approved+=","+k;
  for(String k:links.keySet()){
   Link other=links.get(k);if(other==null)continue;
   if(waiting.contains(k)){
    String[] labels=numbers.split(",");
    other.send("000200,"+k+";@"+labels[0]+","+labels[Integer.parseInt(k)-200]);
   }else other.send("000"+approved+(numbers.isEmpty()?"":";"+numbers));
  }
 }
 void accept(SSLSocket s,String a,String b){
  Link l=null;String id="";
  try{
   l=new Link(s);String value=l.in.readUTF();if(value.length()<15)return;
   id=value.substring(0,3);
   if(!id.matches("20[1-8]"))return;
   if(!admit(id,l,value.substring(3),a,b))return;
   l.start();presence();l.read(id);
  }catch(Exception ignored){}finally{
   synchronized(this){if(l!=null&&links.remove(id,l)){waiting.remove(id);presence();}}
   close(s);cap.release();
  }
 }
 void serve(SSLContext ctx,String ip,String a,String b){
  try{
   listener=ctx.getServerSocketFactory().createServerSocket(PORT,12,InetAddress.getByName(ip));
   if(stopped)return;local=ip;context=ctx;presence();
   while(!stopped){
    SSLSocket s=(SSLSocket)listener.accept();
    if(tickets.isEmpty()||!cap.tryAcquire()){close(s);continue;}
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
   raw.connect(new InetSocketAddress(ip,PORT),7000);
   raw.setTcpNoDelay(true);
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
