package ir.qsip.box;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.util.Base64;
import android.security.keystore.*;
import java.io.*;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import org.json.*;
import java.nio.charset.StandardCharsets;
public class Home extends Activity{
 WebView web;String pending;
 SharedPreferences prefs;
 byte[] asset(String name)throws Exception{
  try(InputStream in=getAssets().open(name);ByteArrayOutputStream out=new ByteArrayOutputStream()){
   int n;byte[] b=new byte[8192];while((n=in.read(b))>0)out.write(b,0,n);return out.toByteArray();
  }
 }
 String secure(String data,boolean save)throws Exception{
    KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
    if(!store.containsAlias("qsip")){
      KeyGenerator gen=KeyGenerator.getInstance("AES","AndroidKeyStore");
      gen.init(new KeyGenParameterSpec.Builder("qsip",KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
      .setBlockModes("GCM").setEncryptionPaddings("NoPadding").build());gen.generateKey();
    }
    Key key=store.getKey("qsip",null);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
    if(save){c.init(Cipher.ENCRYPT_MODE,key);return Base64.encodeToString(c.getIV(),2)+"."+Base64.encodeToString(c.doFinal(data.getBytes("UTF-8")),2);}
    int i=data.indexOf('.');
    c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,Base64.decode(data.substring(0,i),2)));
    return new String(c.doFinal(Base64.decode(data.substring(i+1),2)),"UTF-8");
 }
 void startBox(){
  String s=pending;pending=null;
  if(s==null||Router.current!=null)return;
  try{
   if(!Router.standalone(s)&&checkSelfPermission("android.permission.RECORD_AUDIO")!=0){Router.error=Lang.t("مجوز میکروفون برای داخلی ۲۰۰ لازم است").replace("۲۰۰","").replace("200","");return;}
   if(new JSONObject(s).getBoolean("save"))prefs.edit().putString("line",secure(s,true)).apply();else prefs.edit().remove("line").apply();
   Router.error="";startForegroundService(new Intent(this,Router.class).putExtra("data",s));
  }catch(Exception e){Router.error=Lang.t("خطا در ذخیره یا شروع سرویس");}
 }
 static volatile Room guest;
 volatile boolean visible;
 void openChat(Intent i){
  if(!"chat".equals(i.getAction()))return;
  String p=i.getStringExtra("peer");
  if(p!=null&&p.matches("20[0-8]"))web.evaluateJavascript("openThread('"+p+"')",null);
  i.setAction(null);
 }
 public void onNewIntent(Intent i){super.onNewIntent(i);openChat(i);}
 public void onResume(){super.onResume();visible=true;web.evaluateJavascript("if(typeof focusPeer==='function')focusPeer()",null);}
 public void onPause(){visible=false;ChatAlert.reading="";super.onPause();}
 Room room(){Router r=Router.current;return r==null?guest:r.room;}
 PermissionRequest camera;
 String[] missingMedia(PermissionRequest req){
  java.util.ArrayList<String> missing=new java.util.ArrayList<>();
  for(String resource:req.getResources()){
   String permission=PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)?"android.permission.CAMERA":"android.permission.RECORD_AUDIO";
   if(checkSelfPermission(permission)!=0)missing.add(permission);
  }
  return missing.toArray(new String[0]);
 }
 void allowCamera(){
  PermissionRequest req=camera;camera=null;if(req==null)return;
  if(missingMedia(req).length==0&&!isFinishing())req.grant(req.getResources());
  else req.deny();
 }
 byte[] saving;
 void problem(){runOnUiThread(()->web.evaluateJavascript("alert(dict[11])",null));}
 protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);
  byte[] png=saving;saving=null;
  if(result!=RESULT_OK||data==null||data.getData()==null)return;
  android.net.Uri uri=data.getData();
  if(!"content".equals(uri.getScheme()))return;
  Room.run(()->{
   try{
    if(code==71&&png!=null){
     try(OutputStream out=getContentResolver().openOutputStream(uri)){out.write(png);}
    }else if(code==72){
     android.graphics.BitmapFactory.Options opts=new android.graphics.BitmapFactory.Options();opts.inJustDecodeBounds=true;
     try(InputStream in=getContentResolver().openInputStream(uri)){android.graphics.BitmapFactory.decodeStream(in,null,opts);}
     int n=Math.max(opts.outWidth,opts.outHeight);if(n<1||n>20000)throw new IOException();
     opts.inJustDecodeBounds=false;opts.inSampleSize=1;while(n/opts.inSampleSize>1600)opts.inSampleSize*=2;
     try(InputStream in=getContentResolver().openInputStream(uri)){
      android.graphics.Bitmap b=android.graphics.BitmapFactory.decodeStream(in,null,opts);
      ByteArrayOutputStream out=new ByteArrayOutputStream();b.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out);b.recycle();
      String img=Base64.encodeToString(out.toByteArray(),2);
      runOnUiThread(()->web.evaluateJavascript("imageScan('"+img+"')",null));
     }
    }
   }catch(Exception e){problem();}
  });
 }
 public class Interface {
  @JavascriptInterface public int greetingSeconds(){
   return (int)(new File(getFilesDir(),"ivr.wav").length()+15955)/16000;
  }
  @JavascriptInterface public boolean greeting(String samples){
   if(Router.current!=null||samples==null||samples.length()>650000)return false;
   try{
    byte[] data=Base64.decode(samples,Base64.NO_WRAP);
    if(data.length<16000||data.length>480000||data.length%2!=0)return false;
    java.nio.ByteBuffer header=java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN);
    header.putInt(0x46464952).putInt(data.length+36).putInt(0x45564157).putInt(0x20746d66).putInt(16);
    header.putShort((short)1).putShort((short)1).putInt(8000).putInt(16000).putShort((short)2).putShort((short)16);
    header.putInt(0x61746164).putInt(data.length);
    File tmp=new File(getFilesDir(),"ivr.new");
    try(FileOutputStream out=new FileOutputStream(tmp)){out.write(header.array());out.write(data);}
    return tmp.renameTo(new File(getFilesDir(),"ivr.wav"));
   }catch(Exception ex){return false;}
  }

  @JavascriptInterface public String directAddress(){return directAddressFor(false);}
  @JavascriptInterface public String directIPv4(){return directAddressFor(true);}
  private String directAddressFor(boolean ipv4){
   try{
    android.net.ConnectivityManager cm=getSystemService(android.net.ConnectivityManager.class);
    String fallback="";
    for(android.net.LinkAddress link:cm.getLinkProperties(cm.getActiveNetwork()).getLinkAddresses()){
     java.net.InetAddress a=link.getAddress();
     if(a.isLinkLocalAddress()||a.isLoopbackAddress()||a.isAnyLocalAddress())continue;
     byte[] bytes=a.getAddress();
     if(bytes.length==16){if(!ipv4&&(bytes[0]&224)==32)return a.getHostAddress().split("%")[0];continue;}
     if(!a.isSiteLocalAddress()&&!(bytes[0]==100&&(bytes[1]&192)==64))fallback=a.getHostAddress();
    }
    return fallback;
   }catch(Exception e){return "";}
  }
  @JavascriptInterface public String options(){return getSharedPreferences("invites",0).getString("settings","{}");}
  @JavascriptInterface public void optionsSave(String settings){getSharedPreferences("invites",0).edit().putString("settings",settings).apply();}
  @JavascriptInterface public void pickImage(){runOnUiThread(()->{
   try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),72);}catch(Exception e){problem();}
  });}
  @JavascriptInterface public void exportQR(String value,boolean save){
   if(value.length()>1500000)return;
   runOnUiThread(()->{try{
    byte[] png=Base64.decode(value,2);
    if(png.length<8||png[0]!=-119||png[1]!=80||png[2]!=78||png[3]!=71)return;
    if(save){
     saving=png;startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/png").putExtra(Intent.EXTRA_TITLE,"QsipBox.png"),71);
    }else{
     android.net.Uri u=Invites.write(Home.this,png);
     Intent send=new Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM,u).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
     send.setClipData(ClipData.newUri(getContentResolver(),"Qsip Box",u));startActivity(Intent.createChooser(send,"Qsip Box"));
    }
   }catch(Exception e){problem();}});
  }
  @JavascriptInterface public String ticket(String id){
   Room r=room();return r==null?"":r.ticket(id);
  }
  @JavascriptInterface public boolean saveBook(String json){
   if(Router.current!=null)return false;
   try{
    JSONObject data=new JSONObject(read());JSONArray d=new JSONArray(json);
    data.put("directory",d).put("save",true);
    return prefs.edit().putString("line",secure(data.toString(),true)).commit();
   }catch(Exception e){return false;}
  }
  @JavascriptInterface public String invite(String id,String addr,int minutes,int grace){
   Room r=room();return r==null?"":r.invite(id,addr,minutes,grace);
  }
  @JavascriptInterface public void decide(String id,boolean allow){Room r=room();if(r!=null)r.decide(id,allow);}

  @JavascriptInterface public void reading(String peer){if(visible)ChatAlert.read(Home.this,peer);}
  @JavascriptInterface public void alerts(){runOnUiThread(()->Updates.menu(Home.this));}

  @JavascriptInterface public boolean language(String code){
    if(Router.current!=null||guest!=null || !Lang.save(Home.this,code))return false;
    runOnUiThread(()->recreate());return true;
  }

  @JavascriptInterface public void leave(){
   Room g=guest;guest=null;Live.end(Home.this);if(g!=null)Room.run(g::stop);
  }
  @JavascriptInterface public void join(String code){
   if(Router.current!=null)return;
   String[] f=code.split("/");
   if(f.length!=6||!"QB2".equals(f[0])||!f[2].matches("20[1-8]")||!f[3].matches("[a-f0-9]{32}")||!f[4].matches("[0-9a-f]{32}"))return;
   boolean remote=!f[5].equals("-");
   if(remote&&(!Room.endpoint(f[1])||!"D".equals(f[5])))return;
   leave();Room g=new Room(f[2]);guest=g;ChatAlert.watch(Home.this,g);
   runOnUiThread(()->{if(guest==g){Live.start(Home.this);}});
   Room.run(()->{
    try{
     if(remote){g.join(f[1],f[3],f[4],new java.net.Socket());return;}
     android.net.ConnectivityManager cm=getSystemService(android.net.ConnectivityManager.class);
     android.net.Network net=cm.getActiveNetwork();android.net.NetworkCapabilities n=cm.getNetworkCapabilities(net);
     if(n==null||!n.hasTransport(1)||n.hasTransport(4)||!android.util.Patterns.IP_ADDRESS.matcher(f[1]).matches()||!java.net.InetAddress.getByName(f[1]).isSiteLocalAddress())throw new IOException();
     g.join(f[1],f[3],f[4],net.getSocketFactory().createSocket());
    }catch(Exception e){g.issue=Lang.t("وای‌فای خصوصی و آدرس مرکز را بررسی کنید");}
    finally{runOnUiThread(()->{if(guest==g)Live.end(Home.this);});}
   });
  }
  @JavascriptInterface public String messages(){
   Room r=room();if(r==null)return "{}";
   try{
    java.util.List<String> recv=new java.util.ArrayList<>();r.inbox.drainTo(recv,20);
    return new JSONObject().put("id",r.me).put("states",r.states()).put("ready",r.context!=null&&!r.stopped&&r.listener!=null&&!r.listener.isClosed()).put("online",r.online).put("numbers",r.numbers).put("issue",Lang.t(r.issue)).put("pin",r.pin).put("items",new JSONArray(recv)).toString();
   }catch(Exception e){return "{}";}
  }
  @JavascriptInterface public void post(String to,String body){
   Room r=room();if(r!=null)r.send(to,body);
  }

  @JavascriptInterface public String read(){
   try{String config=Router.config;if(!config.isEmpty())return config;return prefs.contains("line")?secure(prefs.getString("line",""),false):"{}";}catch(Exception e){return "{}";}
  }
  @JavascriptInterface public String status(){
   try{return new JSONObject(Router.snapshot).put("error",Router.error).put("running",Router.current!=null).toString();}catch(Exception e){return "{}";}
  }
  @JavascriptInterface public void command(String msg){
   if(msg.equals("stop")){runOnUiThread(()->stopService(new Intent(Home.this,Router.class)));return;}
   if(msg.equals("forget")){new File(getFilesDir(),"ivr.wav").delete();prefs.edit().clear().apply();getSharedPreferences("invites",0).edit().clear().apply();return;}
   Router r=Router.current;if(r!=null)r.command(msg);
  }
  @JavascriptInterface public void start(String data){leave();
   runOnUiThread(()->{
    if(Router.current!=null||pending!=null)return;
    pending=data;
    if(!Router.standalone(data)&&checkSelfPermission("android.permission.RECORD_AUDIO")!=0)requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);
    else startBox();
   });
  }
 }
 public void onRequestPermissionsResult(int id,String[] p,int[] g){if(id==1)startBox();else if(id==2)allowCamera();}
 public void onCreate(Bundle state){
  super.onCreate(state);Lang.init(this);Updates.schedule(this);
  prefs=getSharedPreferences("p",MODE_PRIVATE);
  if(Build.VERSION.SDK_INT>=33&&!Updates.prefs(this).getBoolean("asked",false)){
   Updates.prefs(this).edit().putBoolean("asked",true).apply();
   Updates.permission(this);
  }
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  getWindow().setStatusBarColor(0xff103437);getWindow().setNavigationBarColor(0xff103437);
  web=new WebView(this);setContentView(web);
  web.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});
  web.getSettings().setJavaScriptEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);web.getSettings().setBlockNetworkLoads(true);
  web.getSettings().setMediaPlaybackRequiresUserGesture(false);web.setWebChromeClient(new WebChromeClient(){
   public void onPermissionRequest(PermissionRequest req){
    if(camera!=null||!"https".equals(req.getOrigin().getScheme())||!"box.invalid".equals(req.getOrigin().getHost())){req.deny();return;}
    for(String s:req.getResources())if(!PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(s)&&!PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(s)){req.deny();return;}
    camera=req;
    String[] missing=missingMedia(req);
    if(missing.length!=0)requestPermissions(missing,2);
    else allowCamera();
   }
   public void onPermissionRequestCanceled(PermissionRequest r){if(camera==r)camera=null;}
  });
  web.setWebViewClient(new WebViewClient(){public void onPageFinished(WebView v,String url){openChat(getIntent());}public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
  web.addJavascriptInterface(new Interface(),"Box");
  try{
   String html=new String(asset(Lang.file()),StandardCharsets.UTF_8).replace("url(vazir.ttf)","url(data:font/ttf;base64,"+Base64.encodeToString(asset("vazir.ttf"),2)+")");
   html=html.replace("/*INVITES*/",new String(asset("invites.js"),StandardCharsets.UTF_8)).replace("/*INVITE_STYLE*/",new String(asset("invites.css"),StandardCharsets.UTF_8)).replace("/*PAIR_LIB*/",new String(asset("pair-lib.js"),StandardCharsets.UTF_8));
      web.loadDataWithBaseURL("https://box.invalid/",html,"text/html","UTF-8",null);
  }catch(Exception e){finish();}
 }
 public void onBackPressed(){web.evaluateJavascript("back()",r->{if("false".equals(r))moveTaskToBack(true);});}
 public void onStop(){web.evaluateJavascript("closePair()",null);super.onStop();web.evaluateJavascript("hideVideo()",null);}
 public void onDestroy(){ChatAlert.reading="";web.destroy();super.onDestroy();}
}
