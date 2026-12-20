package ir.voice;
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
public class Team extends Activity{
 WebView web;String pending;
 SharedPreferences prefs;
 byte[] asset(String name)throws Exception{
  try(InputStream in=getAssets().open(name);ByteArrayOutputStream out=new ByteArrayOutputStream()){
   int n;byte[] b=new byte[8192];while((n=in.read(b))>0)out.write(b,0,n);return out.toByteArray();
  }
 }
 static volatile TeamRoom guest;
 volatile boolean visible;
 void openChat(Intent i){
  if(!"chat".equals(i.getAction()))return;
  String p=i.getStringExtra("peer");
  if(p!=null&&p.matches("20[0-8]"))web.evaluateJavascript("openThread('"+p+"')",null);
  i.setAction(null);
 }
 public void onNewIntent(Intent i){super.onNewIntent(i);openChat(i);useScan();}
 public void onResume(){super.onResume();visible=true;web.evaluateJavascript("if(typeof focusPeer==='function')focusPeer()",null);}
 public void onPause(){visible=false;ChatAlert.reading="";super.onPause();}
 TeamRoom room(){return guest;}
 static volatile String scanned;
 void useScan(){
  String code=scanned;scanned=null;
  if(code!=null)web.evaluateJavascript("importPair("+JSONObject.quote(code)+")",null);
 }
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

 void problem(){runOnUiThread(()->web.evaluateJavascript("alert(dict[11])",null));}
 protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);

  if(result!=RESULT_OK||data==null||data.getData()==null)return;
  android.net.Uri uri=data.getData();
  if(!"content".equals(uri.getScheme()))return;
  TeamRoom.run(()->{
   try{
if(code==72){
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
  @JavascriptInterface public void exit(){runOnUiThread(()->finish());}
  @JavascriptInterface public String options(){return getSharedPreferences("invites",0).getString("settings","{}");}
  @JavascriptInterface public void optionsSave(String settings){getSharedPreferences("invites",0).edit().putString("settings",settings).apply();}
  @JavascriptInterface public void pickImage(){runOnUiThread(()->{
   try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),72);}catch(Exception e){problem();}
  });}
  @JavascriptInterface public void reading(String peer){if(visible)ChatAlert.read(Team.this,peer);}
  @JavascriptInterface public void alerts(){runOnUiThread(()->Updates.menu(Team.this));}

  @JavascriptInterface public void leave(){
   TeamRoom g=guest;guest=null;TeamLive.end(Team.this);if(g!=null)TeamRoom.run(g::stop);
  }
  @JavascriptInterface public void join(String code){

   String[] f=code.split("/");
   if(f.length!=6||!"QB2".equals(f[0])||!f[2].matches("20[1-8]")||!f[3].matches("[a-f0-9]{32}")||!f[4].matches("[0-9a-f]{32}"))return;
   boolean remote=!f[5].equals("-");
   if(remote&&(!TeamRoom.endpoint(f[1])||!"D".equals(f[5])))return;
   leave();TeamRoom g=new TeamRoom(f[2]);guest=g;ChatAlert.watch(Team.this,g);
   runOnUiThread(()->{if(guest==g){TeamLive.start(Team.this);}});
   TeamRoom.run(()->{
    try{
     if(remote){g.join(f[1],f[3],f[4],new java.net.Socket());return;}
     android.net.ConnectivityManager cm=getSystemService(android.net.ConnectivityManager.class);
     android.net.Network net=cm.getActiveNetwork();android.net.NetworkCapabilities n=cm.getNetworkCapabilities(net);
     if(n==null||!n.hasTransport(1)||n.hasTransport(4)||!android.util.Patterns.IP_ADDRESS.matcher(f[1]).matches()||!java.net.InetAddress.getByName(f[1]).isSiteLocalAddress())throw new IOException();
     g.join(f[1],f[3],f[4],net.getSocketFactory().createSocket());
    }catch(Exception e){g.issue="local";}
    finally{runOnUiThread(()->{if(guest==g)TeamLive.end(Team.this);});}
   });
  }
  @JavascriptInterface public String messages(){
   TeamRoom r=room();if(r==null)return "{}";
   try{
    java.util.List<String> recv=new java.util.ArrayList<>();r.inbox.drainTo(recv,20);
    return new JSONObject().put("id",r.me).put("online",r.online).put("numbers",r.numbers).put("issue",Lang.t(r.issue)).put("pin",r.pin).put("items",new JSONArray(recv)).toString();
   }catch(Exception e){return "{}";}
  }
  @JavascriptInterface public void post(String to,String body){
   TeamRoom r=room();if(r!=null)r.send(to,body);
  }

 }
 public void onRequestPermissionsResult(int id,String[] p,int[] g){if(id==2)allowCamera();}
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
  web.setWebViewClient(new WebViewClient(){public void onPageFinished(WebView v,String url){openChat(getIntent());useScan();}public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
  web.addJavascriptInterface(new Interface(),"Box");
  try{
   String html=new String(asset("team/"+Lang.file()),StandardCharsets.UTF_8).replace("url(vazir.ttf)","url(data:font/ttf;base64,"+Base64.encodeToString(asset("vazir.ttf"),2)+")");
   html=html.replace("/*INVITES*/",new String(asset("team/client.js"),StandardCharsets.UTF_8)).replace("/*INVITE_STYLE*/",new String(asset("team/client.css"),StandardCharsets.UTF_8)).replace("/*PAIR_LIB*/",new String(asset("pair-lib.js"),StandardCharsets.UTF_8));
      web.loadDataWithBaseURL("https://box.invalid/",html,"text/html","UTF-8",null);
  }catch(Exception e){finish();}
 }
 public void onBackPressed(){web.evaluateJavascript("back()",r->{if("false".equals(r))finish();});}
 public void onStop(){web.evaluateJavascript("closePair()",null);super.onStop();web.evaluateJavascript("hideVideo()",null);}
 public void onDestroy(){ChatAlert.reading="";web.destroy();super.onDestroy();}
}
