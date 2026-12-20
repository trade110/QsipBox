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
   if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0){Router.error=Lang.t("مجوز میکروفون برای داخلی ۲۰۰ لازم است").replace("۲۰۰","").replace("200","");return;}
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
 void allowCamera(){
  PermissionRequest req=camera;camera=null;if(req==null)return;
  if(checkSelfPermission("android.permission.CAMERA")==0&&checkSelfPermission("android.permission.RECORD_AUDIO")==0&&!isFinishing())req.grant(req.getResources());
  else req.deny();
 }
 public class Interface {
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
   leave();String[] f=code.split("/");
   if(f.length!=4||!f[1].matches("20[1-8]")||!f[2].matches("[A-Za-z0-9]{18}")||!f[3].matches("[0-9a-f]{32}"))return;
   Room g=new Room(f[1]);guest=g;ChatAlert.watch(Home.this,g);
   runOnUiThread(()->{if(guest==g){Live.start(Home.this);Updates.permission(Home.this);}});
   Room.run(()->{
    try{
     android.net.ConnectivityManager cm=getSystemService(android.net.ConnectivityManager.class);
     android.net.Network net=cm.getActiveNetwork();android.net.NetworkCapabilities n=cm.getNetworkCapabilities(net);
     if(n==null||!n.hasTransport(1)||n.hasTransport(4)||!android.util.Patterns.IP_ADDRESS.matcher(f[0]).matches()||!java.net.InetAddress.getByName(f[0]).isSiteLocalAddress())throw new IOException();
     g.join(f[0],f[2],f[3],net.getSocketFactory().createSocket());
    }catch(Exception e){g.issue=Lang.t("وای‌فای خصوصی و آدرس مرکز را بررسی کنید");}
    finally{runOnUiThread(()->{if(guest==g)Live.end(Home.this);});}
   });
  }
  @JavascriptInterface public String messages(){
   Room r=room();if(r==null)return "{}";
   try{
    java.util.List<String> recv=new java.util.ArrayList<>();r.inbox.drainTo(recv,20);
    return new JSONObject().put("id",r.me).put("online",r.online).put("numbers",r.numbers).put("issue",Lang.t(r.issue)).put("pin",r.pin).put("items",new JSONArray(recv)).toString();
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
   if(msg.equals("forget")){prefs.edit().clear().apply();return;}
   Router r=Router.current;if(r!=null)r.command(msg);
  }
  @JavascriptInterface public void start(String data){leave();
   runOnUiThread(()->{
    if(Router.current!=null||pending!=null)return;
    pending=data;
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
     requestPermissions(new String[]{"android.permission.RECORD_AUDIO","android.permission.POST_NOTIFICATIONS"},1);
    else if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0)requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);
    else startBox();
   });
  }
 }
 public void onRequestPermissionsResult(int id,String[] p,int[] g){if(id==1)startBox();else if(id==2)allowCamera();}
 public void onCreate(Bundle state){
  super.onCreate(state);Lang.init(this);Updates.schedule(this);
  prefs=getSharedPreferences("p",MODE_PRIVATE);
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
    if(checkSelfPermission("android.permission.CAMERA")!=0||checkSelfPermission("android.permission.RECORD_AUDIO")!=0)
     requestPermissions(new String[]{"android.permission.CAMERA","android.permission.RECORD_AUDIO"},2);
    else allowCamera();
   }
   public void onPermissionRequestCanceled(PermissionRequest r){if(camera==r)camera=null;}
  });
  web.setWebViewClient(new WebViewClient(){public void onPageFinished(WebView v,String url){openChat(getIntent());}public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
  web.addJavascriptInterface(new Interface(),"Box");
  try{
   String html=new String(asset(Lang.file()),StandardCharsets.UTF_8).replace("url(vazir.ttf)","url(data:font/ttf;base64,"+Base64.encodeToString(asset("vazir.ttf"),2)+")");
   html=html.replace("/*PAIR_LIB*/",new String(asset("pair-lib.js"),StandardCharsets.UTF_8));
      web.loadDataWithBaseURL("https://box.invalid/",html,"text/html","UTF-8",null);
  }catch(Exception e){finish();}
 }
 public void onBackPressed(){web.evaluateJavascript("back()",r->{if("false".equals(r))moveTaskToBack(true);});}
 public void onStop(){web.evaluateJavascript("closePair()",null);super.onStop();web.evaluateJavascript("hideVideo()",null);}
 public void onDestroy(){ChatAlert.reading="";web.destroy();super.onDestroy();}
}
