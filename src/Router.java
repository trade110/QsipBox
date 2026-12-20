package ir.qsip.box;
import android.app.*;
import android.content.*;
import android.os.*;
import android.net.*;
import android.media.*;
import java.net.*;
import org.json.*;
public class Router extends Service{
 static {System.loadLibrary("box");}
 native int center(int mode,String number,int agents,int timeout,boolean trunks,String path,int length);
 native int codecs(String order);
 native int plan(String[] entries);
 native int boot(String[] args,int prefix,int port,int dst,boolean out);
 native int addLine(int i,String[] fields,int port,int dst,boolean out);
 volatile Room room;
 int[] failures=new int[5];
 native void tick();
 native String info();
 native int act(String action);
 native void shutdown();
 static volatile Router current;
 static volatile String config="",snapshot="{}",error="";
 HandlerThread loop=new HandlerThread("PBX");
 Handler h;
 Network net;
 ConnectivityManager cm;
 NotificationManager nm;
 PowerManager.WakeLock wake;
 Ringtone ringtone;
 AudioManager audio;
 String ip,kind;
 boolean live,ring,voice,lan;
 int counter=0;
 volatile boolean ending;
 public IBinder onBind(Intent intent){return null;}
 public void onCreate(){
  super.onCreate();Lang.init(this);loop.start();h=new Handler(loop.getLooper());
  nm=getSystemService(NotificationManager.class);cm=getSystemService(ConnectivityManager.class);audio=getSystemService(AudioManager.class);
  wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"qsip:box");
  ringtone=RingtoneManager.getRingtone(this,RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE));
  nm.createNotificationChannel(new NotificationChannel("box",Lang.t("مرکز تلفن"),NotificationManager.IMPORTANCE_LOW));
  NotificationChannel calls=new NotificationChannel("call_private",Lang.t("تماس ورودی"),NotificationManager.IMPORTANCE_LOW);
  calls.setSound(null,null);nm.createNotificationChannel(calls);
 }
 Notification notice(boolean call){
  PendingIntent pi=PendingIntent.getActivity(this,9,new Intent(this,Home.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE);
  PendingIntent end=PendingIntent.getService(this,5,new Intent(this,Router.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder b=new Notification.Builder(this,call?"call_private":"box").setContentTitle(call?Lang.t("تماس ورودی"):"Qsip Box").setContentText(call?Lang.t("تماس ورودی"):Lang.t("مرکز تلفن روشن است")).setSmallIcon(android.R.drawable.sym_call_incoming).setContentIntent(pi).setOngoing(true).setVisibility(Notification.VISIBILITY_SECRET);
  if(call)b.setCategory(Notification.CATEGORY_CALL);
  else b.addAction(new Notification.Action.Builder(android.R.drawable.ic_delete,Lang.t("خاموش"),end).build());
  return b.build();
 }
 public int onStartCommand(Intent intent,int flags,int id){
  if(intent==null||"stop".equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
  if(current!=null)return START_NOT_STICKY;
  config=intent.getStringExtra("data");current=this;error="";
  try{
   if(android.os.Build.VERSION.SDK_INT>=34&&standalone(config))startForeground(8,notice(false),android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
   else startForeground(8,notice(false));
   wake.acquire();h.post(()->open(intent.getStringExtra("data")));}
  catch(Exception e){fail(Lang.t("اندروید اجازه اجرای مرکز تلفن را نداد"));}
  return START_NOT_STICKY;
 }
 static boolean standalone(String data){
  try{JSONObject o=new JSONObject(data);return o.optBoolean("remoteOnly")||o.optBoolean("localBox");}catch(Exception ignored){return false;}
 }
 void fail(String s){error=s;ending=true;stopSelf();}
 boolean privateIP(byte[] a){int x=a[0]&255,y=a[1]&255;return x==10||x==192&&y==168||x==172&&y>=16&&y<=31;}
 void open(String data){
  try{
   JSONObject o=new JSONObject(data);
   if(o.optBoolean("remoteOnly")||o.optBoolean("localBox")){
    boolean local=o.optBoolean("localBox");
    String bind="::";
    if(local){
     Network selected=cm.getActiveNetwork();NetworkCapabilities cap=cm.getNetworkCapabilities(selected);
     LinkProperties props=cm.getLinkProperties(selected);bind="";
     if(cap!=null&&props!=null&&cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)&&!cap.hasTransport(NetworkCapabilities.TRANSPORT_VPN)){
      for(LinkAddress la:props.getLinkAddresses()){
       InetAddress addr=la.getAddress();
       if(addr instanceof Inet4Address&&privateIP(addr.getAddress())){bind=addr.getHostAddress();break;}
      }
     }
     if(bind.isEmpty()){fail(Lang.t("وای‌فای خصوصی و آدرس مرکز را بررسی کنید"));return;}
    }
    final String address=bind;
    JSONArray d=o.getJSONArray("directory");if(d.length()<2||d.length()>9)throw new IllegalArgumentException();
    String numbers="";
    for(int i=0;i<d.length();i++){
     String num=d.getJSONObject(i).getString("number");
     if(!num.matches("[1-9][0-9]{0,7}"))throw new IllegalArgumentException();
     numbers+=(i==0?"":",")+num;
    }
    Room hub=new Room("200");hub.configure(numbers,new String[d.length()-1]);room=hub;ChatAlert.watch(this,hub);
    Room.run(()->{LocalRoom.host(hub,address,null,null);if(!hub.stopped&&!ending)fail(hub.issue);});
    snapshot=new JSONObject().put("v",new JSONArray("[1]")).put("remote",!local).put("boxOnly",true).put("ip",local?address:"").put("kind",local?"Wi-Fi":"Internet").put("lan",local).toString();
    return;
   }
   net=cm.getActiveNetwork();NetworkCapabilities c=cm.getNetworkCapabilities(net);
   if(c==null||c.hasTransport(NetworkCapabilities.TRANSPORT_VPN)){fail(Lang.t("شبکه مستقیم اپراتور در دسترس نیست"));return;}
   boolean wifi=c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
   if(o.getBoolean("wifi")!=wifi||(!wifi&&!c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))){fail(Lang.t("نوع اینترنت انتخابی با شبکه فعال گوشی یکسان نیست"));return;}
   kind=wifi?"Wi-Fi":"SIM";
   LinkAddress addr=null;for(LinkAddress la:cm.getLinkProperties(net).getLinkAddresses())if(la.getAddress() instanceof Inet4Address&&!la.getAddress().isLoopbackAddress()){addr=la;break;}
   if(addr==null){fail(Lang.t("این شبکه آدرس IPv4 ندارد"));return;}
   ip=addr.getAddress().getHostAddress();lan=o.getBoolean("lan");
   if(lan&&(!wifi||!privateIP(addr.getAddress().getAddress())||addr.getPrefixLength()<16)){fail(Lang.t("داخلی‌های محلی به وای‌فای خصوصی با محدوده مناسب نیاز دارند"));return;}
   if(!cm.bindProcessToNetwork(net)){fail(Lang.t("اتصال به شبکه انتخابی ممکن نشد"));return;}
   if(ending)return;
   JSONArray directory=o.getJSONArray("directory");
   if(directory.length()<1||directory.length()>9)throw new IllegalArgumentException();
   String[] fields=new String[directory.length()*2],chatKeys=new String[directory.length()-1];
   StringBuilder numbers=new StringBuilder();
   for(int i=0;i<directory.length();i++){
    JSONObject entry=directory.getJSONObject(i);
    fields[2*i]=entry.getString("number");fields[2*i+1]=entry.optString("sip","");
    if(i>0){
     numbers.append(",");chatKeys[i-1]=entry.getString("chat");
     if(!chatKeys[i-1].matches("[A-Z2-9]{18}"))throw new IllegalArgumentException();
    }
    numbers.append(fields[2*i]);
   }
   if(codecs(new JSONObject(getSharedPreferences("invites",0).getString("settings","{}")).optString("sipOrder","AUGO"))!=0||plan(fields)!=0)throw new IllegalArgumentException();
   JSONObject menu=new JSONObject(getSharedPreferences("invites",0).getString("settings","{}")).optJSONObject("center");
   if(menu==null)menu=new JSONObject();
   int mode=menu.optInt("mode",0),agents=0;
   JSONArray members=menu.optJSONArray("members");
   if(mode>0&&members!=null)for(int m=0;m<members.length();m++){
    for(int i=1;i<directory.length();i++)if(members.getString(m).equals(fields[2*i]))agents|=1<<(i-1);
   }
   java.io.File greeting=new java.io.File(getFilesDir(),"ivr.wav");
   int seconds=(int)(greeting.length()+15955)/16000;
   if((mode>0&&!lan)||center(mode,menu.optString("num","700"),agents,menu.optInt("wait",60),menu.optBoolean("trunks",false),greeting.getAbsolutePath(),seconds)!=0){
    fail("SIP · IVR / Queue · "+Lang.t("داخلی‌های محلی به وای‌فای خصوصی با محدوده مناسب نیاز دارند"));return;
   }
   int r=boot(new String[]{ip,o.getString("a"),o.getString("b"),"","","","",""},lan?addr.getPrefixLength():0,5060,200,false);
   if(r!=0){fail(Lang.t("خطای شروع مرکز تلفن • ")+r);return;}
   if(lan){
    Room hub=new Room("200");hub.configure(numbers.toString(),chatKeys);room=hub;ChatAlert.watch(this,hub);
    Room.run(()->LocalRoom.host(hub,ip,o.optString("videoA"),o.optString("videoB")));
   }
   JSONArray lines=o.getJSONArray("lines");
   for(int i=0;i<lines.length()&&i<5;i++){
    JSONObject line=lines.getJSONObject(i);String peer="",host=line.getString("host");
    if(!line.optBoolean("enabled",true)){failures[i]=-10;continue;}
    try{
     for(InetAddress a:net.getAllByName(host))if(a instanceof Inet4Address&&!a.isAnyLocalAddress()&&!a.isLoopbackAddress()&&!a.isMulticastAddress()){peer=a.getHostAddress();break;}
    }catch(UnknownHostException ignore){}
    if(ending)return;
    if(peer.isEmpty()){failures[i]=-11;continue;}
    failures[i]=addLine(i,new String[]{host,peer,line.getString("number"),line.getString("auth"),line.getString("pass")},line.getInt("port"),line.getInt("route"),line.getBoolean("out"));
   }
   live=true;h.post(pump);
  }catch(Exception e){fail(Lang.t("راه‌اندازی کامل نشد • ")+e.getClass().getSimpleName());}
 }
 void command(String s){
  h.post(()->{
   if(!live||ending)return;
   if(s.equals("speaker")||s.equals("ear")){audio.setSpeakerphoneOn(s.equals("speaker"));return;}
   int r=act(s);error=r==0?"":r==-4?Lang.t("داخلی آفلاین است یا شماره و خط خروجی مجاز نیست"):Lang.t("درخواست انجام نشد • ")+r;
  });
 }
 Runnable pump=new Runnable(){public void run(){
  if(!live||ending)return;
  try{
   tick();
   if(counter++%18==0){
    if(!net.equals(cm.getActiveNetwork())){fail(Lang.t("اینترنت تغییر کرد. برای جلوگیری از تغییر مسیر، مرکز متوقف شد."));return;}
    LinkProperties lp=cm.getLinkProperties(net);boolean ok=false;
    if(lp!=null)for(LinkAddress a:lp.getLinkAddresses())if(ip.equals(a.getAddress().getHostAddress()))ok=true;
    if(!ok){fail(Lang.t("آدرس شبکه تغییر کرد. دوباره روشن کنید."));return;}
    JSONArray a=new JSONArray(info());
    for(int i=0;i<5;i++)if(failures[i]!=0)a.getJSONArray(11).put(i,failures[i]);
    snapshot=new JSONObject().put("v",a).put("ip",ip).put("kind",kind).put("lan",lan).toString();
    boolean ringing=a.getInt(5)==1;
    if(ring!=ringing){
     ring=ringing;
     if(ring){if(ringtone!=null)ringtone.play();nm.notify(9,notice(true));}
     else silence();
    }
    boolean talk=a.getInt(5)==3&&a.getInt(9)==1;
    if(voice!=talk){voice=talk;if(!voice)audio.setSpeakerphoneOn(false);audio.setMode(voice?AudioManager.MODE_IN_COMMUNICATION:AudioManager.MODE_NORMAL);}
   }
   h.postDelayed(this,12);
  }catch(Exception ex){fail(Lang.t("اجرای مرکز تلفن متوقف شد"));}
 }};
 void silence(){if(ringtone!=null)ringtone.stop();nm.cancel(9);}
 public void onDestroy(){
  ending=true;silence();
  h.post(()->{
   if(voice){audio.setSpeakerphoneOn(false);audio.setMode(AudioManager.MODE_NORMAL);}
   if(room!=null)room.stop();shutdown();live=false;cm.bindProcessToNetwork(null);
   if(wake.isHeld())wake.release();
   config="";snapshot="{}";current=null;loop.quitSafely();
  });
  super.onDestroy();
 }
}
