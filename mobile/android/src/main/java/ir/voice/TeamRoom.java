package ir.voice;
import javax.net.ssl.*;
import java.io.*;
import java.net.*;
import java.security.*;
import java.security.cert.*;
import java.util.*;
import java.util.concurrent.*;
import java.nio.charset.StandardCharsets;

/** TLS relay. A link's sender is assigned only after authentication. */
final class TeamRoom {
 static final int PORT=5100;
 final String me;
 volatile String numbers="";
 volatile String online="",issue="",pin="";
 volatile boolean stopped;

 volatile Socket connecting;
 final Map<String,Link> links=new ConcurrentHashMap<>();
 final BlockingQueue<String> inbox=new ArrayBlockingQueue<>(100);
 volatile java.util.function.Consumer<String> arrival;
 void deliver(String msg){
  if(!stopped&&inbox.offer(msg)&&arrival!=null)arrival.accept(msg);
 }
 final Semaphore cap=new Semaphore(12);
 TeamRoom(String id){me=id;}
 static String fingerprint(X509Certificate cert)throws GeneralSecurityException{
  byte[] sum=MessageDigest.getInstance("SHA-256").digest(cert.getEncoded());
  StringBuilder b=new StringBuilder();
  for(int i=0;i<16;i++)b.append(String.format(Locale.US,"%02x",sum[i]&255));
  return b.toString();
 }
 static void run(Runnable r){Thread t=new Thread(r,"BoxTeamRoom");t.setDaemon(true);t.start();}
 static void close(Closeable s){try{if(s!=null)s.close();}catch(Exception ignored){}}
 static boolean endpoint(String e){
  return e!=null&&e.length()<=120&&(e.matches("[a-zA-Z0-9][a-zA-Z0-9.-]{1,118}[a-zA-Z0-9]")||e.matches("[a-fA-F0-9:]{2,45}"));
 }
 synchronized void stop(){stopped=true;close(connecting);for(Link l:links.values())l.closeLink();online="";inbox.clear();}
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
    if(msg.startsWith("000")){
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
  {Link l=links.get("200");if(l!=null)l.send(to+body);}
 }
 // Only retry TCP on direct invitations, before TLS and ticket redemption.
 Socket dial(InetAddress[] routes, Socket first) throws IOException {
  Socket candidate=first;
  if(routes.length==0)throw new UnknownHostException();
  for(int i=0;;i++){
   connecting=candidate;
   try{
    if(stopped)throw new SocketException("cancelled");
    candidate.connect(new InetSocketAddress(routes[i],PORT),routes.length==1?7000:3500);
    return candidate;
   }catch(IOException ex){
    close(candidate);
    if(stopped || i+1>=routes.length || i>=3)throw ex;
    candidate=new Socket();
   }
  }
 }
 void join(String ip,String secret,String expected,Socket raw){
  connecting=raw;String failure="network";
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
   // Numeric local invitations keep the Network-bound socket.
   InetAddress[] routes=InetAddress.getAllByName(ip);
   try{raw=dial(routes,raw);}
   catch(SocketTimeoutException timeout){failure="timeout";throw timeout;}
   catch(NoRouteToHostException unreachable){failure="route";throw unreachable;}
   catch(ConnectException refused){failure="connect";throw refused;}
   raw.setTcpNoDelay(true);failure="tls";
   SSLSocket s=(SSLSocket)ctx.getSocketFactory().createSocket(raw,ip,PORT,true);
   Link l=new Link(s);
   if(!fingerprint((X509Certificate)s.getSession().getPeerCertificates()[0]).equals(expected))return;
   failure="ticket";l.out.writeUTF(me+secret);l.out.flush();
   links.put("200",l);l.start();l.read("200");
  }catch(UnknownHostException dns){failure="dns";}
  catch(Exception ignored){}finally{
   if(!stopped)issue=online.isEmpty()?failure:"ended";
   close(raw);online="";links.clear();
  }
 }
}
