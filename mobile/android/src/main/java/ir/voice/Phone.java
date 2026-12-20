package ir.voice;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.media.*;
import android.util.Base64;
import android.security.keystore.*;
import java.io.*;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import org.json.*;
import java.nio.charset.StandardCharsets;
public class Phone extends Activity {
 PermissionRequest scan;
 void allowScan(){
  PermissionRequest p=scan;scan=null;if(p==null)return;
  if(!isFinishing()&&checkSelfPermission("android.permission.CAMERA")==0)p.grant(p.getResources());else p.deny();
 }
 protected void onStop(){web.evaluateJavascript("closePair()",null);super.onStop();}
 static {System.loadLibrary("voice");}
 native int start(String h,String u,String p,String ca,int profile,int port,int mode,String auth,int slot,int rtp,int seconds);
 native int meter();
 native int gain(int mic,int spk);
 native int action(String c,String a);
 native byte[] status();
 native void stop();
 WebView web;
 HandlerThread thread=new HandlerThread("SIP");
 Handler worker;
 volatile boolean closed;
 volatile boolean started,ring;
 Ringtone bell;
 AudioManager audio;
 String pending;
 SharedPreferences prefs;
 byte[] asset(String name)throws Exception{
    try(InputStream in=getAssets().open(name);ByteArrayOutputStream b=new ByteArrayOutputStream()){
        byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)b.write(buf,0,n);return b.toByteArray();
    }
 }
 void js(String s){runOnUiThread(()->{if(!closed)web.evaluateJavascript(s,null);});}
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
 native int rules(int flags);
 native int identity(String host,int port,String ca,String cert,String privatePem);
 boolean bound;
 String b64(byte[] b){return Base64.encodeToString(b,Base64.NO_WRAP);}
 byte[] un64(String s){return Base64.decode(s,Base64.DEFAULT);}
 String sha(byte[] buf)throws Exception{
    StringBuilder b=new StringBuilder();
    for(byte v:MessageDigest.getInstance("SHA-256").digest(buf))b.append(String.format(java.util.Locale.ROOT,"%02x",v&255));
    return b.toString();
 }
 void notifyCall(boolean incoming){
    NotificationManager nm=getSystemService(NotificationManager.class);
    if(!incoming){nm.cancel(505);return;}
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)return;
    NotificationChannel ch=new NotificationChannel("qsipCalls",Lang.t("تماس‌های ورودی"),NotificationManager.IMPORTANCE_HIGH);
    ch.setSound(null,null);nm.createNotificationChannel(ch);
    Intent open=new Intent(this,Phone.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
    PendingIntent show=PendingIntent.getActivity(this,5,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    nm.notify(505,new Notification.Builder(this,"qsipCalls").setSmallIcon(android.R.drawable.sym_call_incoming)
      .setContentTitle(Lang.t("تماس ورودی Qsip")).setContentText(Lang.t("برای پاسخ برنامه را باز کنید"))
      .setCategory(Notification.CATEGORY_CALL).setVisibility(Notification.VISIBILITY_PRIVATE)
      .setOngoing(true).setContentIntent(show).build());
 }
 void makeKey()throws Exception{
    if(prefs.contains("public"))return;
    KeyPairGenerator g=KeyPairGenerator.getInstance("EC");
    g.initialize(new java.security.spec.ECGenParameterSpec("secp256r1"));
    KeyPair kp=g.generateKeyPair();
    byte[] pk=kp.getPrivate().getEncoded();
    try{
      if(!prefs.edit().putString("secret",secure(b64(pk),true)).putString("public",b64(kp.getPublic().getEncoded())).commit())throw new IOException();
    }finally{java.util.Arrays.fill(pk,(byte)0);}
 }
 byte[] privateData()throws Exception{return un64(secure(prefs.getString("secret",""),false));}
 void requestFile(android.net.Uri uri){
    worker.post(()->{
      try{
       makeKey();
       byte[] pub=un64(prefs.getString("public",""));
       Signature sig=Signature.getInstance("SHA256withECDSA");
       byte[] pk=privateData();
       try{sig.initSign(KeyFactory.getInstance("EC").generatePrivate(new java.security.spec.PKCS8EncodedKeySpec(pk)));}
       finally{java.util.Arrays.fill(pk,(byte)0);}
       sig.update(pub);
       JSONObject out=new JSONObject().put("public",b64(pub)).put("signature",b64(sig.sign()));
       try(OutputStream stream=getContentResolver().openOutputStream(uri,"wt")){
        stream.write(out.toString().getBytes(StandardCharsets.UTF_8));
       }
       displayIdentity();js(Lang.t("note('فایل درخواست عمومی ذخیره شد')"));
      }catch(Exception e){js(Lang.t("note('ساخت فایل درخواست ناموفق بود')"));}
    });
 }
 java.security.cert.X509Certificate parseCertificate(String s)throws Exception{
    java.security.cert.X509Certificate cert=(java.security.cert.X509Certificate)java.security.cert.CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(s.getBytes(StandardCharsets.US_ASCII)));
    cert.checkValidity();return cert;
 }
 String pem(String name,byte[] b){return "-----BEGIN "+name+"-----\n"+Base64.encodeToString(b,Base64.NO_WRAP)+"\n-----END "+name+"-----\n";}
 void verifyDevice(JSONObject o)throws Exception{
    String h=o.getString("host");int p=o.getInt("port");
    if(!h.matches("[A-Za-z0-9.-]{1,240}")||p<1||p>65535||!o.getString("ext").matches("[0-9]{1,32}"))throw new IOException();
    java.security.cert.X509Certificate cert=parseCertificate(o.getString("cert")),ca=parseCertificate(o.getString("ca"));
    if(ca.getBasicConstraints()<0||cert.getBasicConstraints()>=0||!cert.getExtendedKeyUsage().contains("1.3.6.1.5.5.7.3.2")||!b64(cert.getPublicKey().getEncoded()).equals(prefs.getString("public","")))throw new IOException();
    ca.verify(ca.getPublicKey());
    o.put("cert",pem("CERTIFICATE",cert.getEncoded()));o.put("ca",pem("CERTIFICATE",ca.getEncoded()));
 }
 void readProfile(android.net.Uri uri){
   worker.post(()->{
    try(InputStream is=getContentResolver().openInputStream(uri);ByteArrayOutputStream out=new ByteArrayOutputStream()){
      byte[] buf=new byte[2048];int n;
      while((n=is.read(buf))>0){out.write(buf,0,n);if(out.size()>24576)throw new IOException();}
      JSONObject o=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));
      verifyDevice(o);
      String fingerprint=sha(out.toByteArray()),host=o.getString("host");
      runOnUiThread(()->new AlertDialog.Builder(this).setTitle(Lang.t("تأیید هویت سرور")).setMessage(host+"\nSHA-256\n"+fingerprint+Lang.t("\nفقط پس از تطبیق این مقدار با مدیر از کانالی مستقل تأیید کنید. حساب‌های فعلی از برنامه خارج می‌شوند و فقط اتصال امن به همین سرور مجاز می‌شود."))
       .setNegativeButton(Lang.t("لغو"),null).setPositiveButton(Lang.t("تطبیق دادم"),(dialog,which)->worker.post(()->{
         try{
          if(speaking){js(Lang.t("note('ابتدا تماس را پایان دهید')"));return;}
          SharedPreferences.Editor change=prefs.edit().putString("bound",secure(o.toString(),true));
          for(int i=0;i<4;i++)change.remove("slot"+i);
          if(!change.commit())throw new IOException();
          if(started){stop();started=false;connectedSlots=0;Live.end(Phone.this);}
          bound=false;displayIdentity();js("applyImport()");
         }catch(Exception ex){js(Lang.t("note('ذخیره پروفایل انجام نشد')"));}
       })).show());
    }catch(Exception e){js(Lang.t("note('پروفایل معتبر این دستگاه را انتخاب کنید. تاریخ اعتبار و کلید را بررسی کنید.')"));}
   });
 }
 JSONObject activeProfile()throws Exception{return new JSONObject(secure(prefs.getString("bound",""),false));}
 void displayIdentity(){
   try{
    JSONObject d=new JSONObject();
    if(prefs.contains("public"))d.put("fingerprint",sha(un64(prefs.getString("public",""))));
    if(prefs.contains("bound")){
      JSONObject o=activeProfile();
      d.put("host",o.getString("host")).put("port",o.getInt("port")).put("ext",o.getString("ext"));
      try{d.put("until",parseCertificate(o.getString("cert")).getNotAfter().getTime());}catch(Exception e){d.put("until",0);}
    }
    js("identityView("+d+")");
   }catch(Exception e){js(Lang.t("note('دسترسی به کلید دستگاه ممکن نیست')"));}
 }
 int authorize(JSONObject account){
   try{
    if(!prefs.contains("bound"))return 0;
    JSONObject o=activeProfile();verifyDevice(o);
    String host=o.getString("host");int port=o.getInt("port");
    if(!host.equalsIgnoreCase(account.getString("host"))||account.getInt("port")!=port||account.getInt("mode")!=0)return -21;
    if(!bound){
      byte[] pk=privateData();
      try{int r=identity(host,port,o.getString("ca"),o.getString("cert"),pem("PRIVATE KEY",pk));if(r!=0)return r;bound=true;}
      finally{java.util.Arrays.fill(pk,(byte)0);}
    }
    return 0;
   }catch(Exception e){return -20;}
 }
 void policy(int flags,int days){
   if(days!=0&&days!=7&&days!=30&&days!=90)return;
   int r=rules(flags&511);
   if(r!=0)js(Lang.t("note('پردازش صوتی انتخابی در این دستگاه فعال نشد')"));
   if(days!=0){
     File[] files=getFilesDir().listFiles();
     if(files!=null)for(File f:files)if(!f.getName().equals(current)&&f.getName().matches("Qsip-[0-9]+[.]wav")&&f.lastModified()>0&&f.lastModified()<System.currentTimeMillis()-days*86400000L)f.delete();
   }
 }
 int connectedSlots;
 void prepareLogin(String data){
  Live.start(this);
  worker.post(()->{login(data);if(connectedSlots==0)Live.end(this);});
 }
 void login(String data){
    try{
      JSONObject o=new JSONObject(data);
      int guard=authorize(o);if(guard!=0){js("result("+guard+")");return;}
      int slot=o.optInt("slot",0); String key="slot"+slot;
      File ca=new File(getFilesDir(),"roots.pem");
      try(FileOutputStream out=new FileOutputStream(ca)){out.write(asset("ca.pem"));}
      int r=start(o.getString("host"),o.getString("ext"),o.getString("pass"),ca.getPath(),o.getInt("profile"),o.getInt("port"),o.getInt("mode"),o.getString("auth"),slot,o.optInt("rtp",10000),o.optInt("expires",300));
      started=started||r==0;if(r==0)connectedSlots|=1<<slot;
      if(r==0){
        prefs.edit().remove(key).apply();
        if(o.optBoolean("save"))try{prefs.edit().putString(key,secure(data,true)).apply();}catch(Exception e){js(Lang.t("note('ذخیرهٔ امن در دسترس نیست')"));}
      }
      js("result("+r+")");
    }catch(Exception e){js("result(-99)");}
 }
 String current="";
 File exporting;
 MediaPlayer player;
 void releasePlayer(){
    if(player!=null){player.release();player=null;}
 }
 void library(){
   JSONArray files=new JSONArray();
   File[] list=getFilesDir().listFiles();
   if(list!=null)for(File f:list)if(f.getName().matches("Qsip-[0-9]+[.]wav")&&!current.equals(f.getName())&&f.length()>44){
    files.put(new JSONArray().put(f.getName()).put(f.lastModified()).put(f.length()));
   }
   js("filesReady("+files+")");
 }
 void openApp(boolean contact){
   try{
    Intent i=contact?new Intent(Intent.ACTION_PICK,android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI):new Intent(Intent.ACTION_VIEW,android.provider.CallLog.Calls.CONTENT_URI);
    startActivityForResult(i,contact?71:72);
   }catch(Exception e){
    if(!contact)try{startActivity(new Intent(Intent.ACTION_DIAL));return;}catch(Exception ignored){}
    js(Lang.t("note('برنامهٔ مناسب در گوشی پیدا نشد')"));
   }
 }
 protected void onActivityResult(int req,int code,Intent data){
   super.onActivityResult(req,code,data);
   if(code!=RESULT_OK||data==null||data.getData()==null)return;
   if(req==81){requestFile(data.getData());return;}
   if(req==82){readProfile(data.getData());return;}
   if(req==75){readLog(data.getData());return;}
   if(req==71){
    String[] fields={"display_name","data1"};
    try(android.database.Cursor c=getContentResolver().query(data.getData(),fields,null,null,null)){
      if(c!=null&&c.moveToFirst())js("picked("+JSONObject.quote(c.getString(0))+","+JSONObject.quote(c.getString(1))+")");
      else js(Lang.t("note('شماره‌ای برنگشت')"));
    }catch(Exception e){js(Lang.t("note('خواندن این مخاطب ممکن نشد')"));}
   }
   if(req==73&&exporting!=null){
    File source=exporting;exporting=null;
    new Thread(()->{
      try(InputStream in=new FileInputStream(source);OutputStream out=getContentResolver().openOutputStream(data.getData())){
        byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);
      }catch(Exception e){js(Lang.t("note('ذخیرهٔ فایل انجام نشد')"));return;}
      js(Lang.t("note('نسخهٔ فایل ذخیره شد')"));
    }).start();
   }
 }
 final java.util.concurrent.ExecutorService historyThread=java.util.concurrent.Executors.newSingleThreadExecutor();
 android.database.sqlite.SQLiteDatabase db;
  static final String[] kinds={"سایر","ورودی","خروجی","بی‌پاسخ","پیام‌گیر","رد شده","مسدود","پاسخ در دستگاه دیگر"};
 void database(){
  if(db!=null)return;
  db=openOrCreateDatabase("calls.db",0,null);
  db.execSQL("CREATE TABLE IF NOT EXISTS calls(t INTEGER,n TEXT,d INTEGER,kind TEXT,person TEXT,src TEXT, UNIQUE(t,n,d,kind,src))");
 }
 String clean(String s){
  if(s==null||s.equals("null"))return "";
  return s.substring(0,Math.min(s.length(),256)).replaceAll("[\\p{Cntrl}]"," ").trim();
 }
 int addRow(long time,String number,long duration,String type,String name,String src){
  if(time<1||time>253402300799999L||duration<0)return -1;
  ContentValues v=new ContentValues();
  String n=clean(number);
  if(n.matches("[+0-9 ().-]+"))n=n.replaceAll("[ ().-]","");
  if(n.isEmpty()||n.matches("-[123]"))n=Lang.t("ناشناس");
  v.put("n",n);v.put("t",time);v.put("d",duration);v.put("src",clean(src));v.put("person",clean(name));v.put("kind",clean(type));
  return db.insertWithOnConflict("calls",null,v,android.database.sqlite.SQLiteDatabase.CONFLICT_IGNORE)==-1?0:1;
 }
 String direction(int k){return kinds[k>=0&&k<kinds.length?k:0];}
 void readLog(android.net.Uri uri){
  historyThread.execute(()->{
   try{
    database();int count=0,added=0,invalid=0;
    db.beginTransaction();
    try{
     if(uri==null){
      try(android.database.Cursor c=getContentResolver().query(android.provider.CallLog.Calls.CONTENT_URI,
       new String[]{"date","number","duration","type","name"},null,null,"date DESC")){
       if(c==null)throw new IOException();
       while(c.moveToNext()){
        int r=addRow(c.getLong(0),c.getString(1),c.getLong(2),direction(c.getInt(3)),c.getString(4),"گوشی");
        count++;if(r>0)added++;if(r<0)invalid++;
       }
      }
     }else{
      try(InputStream in=getContentResolver().openInputStream(uri)){
       org.xmlpull.v1.XmlPullParser x=android.util.Xml.newPullParser();
       x.setFeature(org.xmlpull.v1.XmlPullParser.FEATURE_PROCESS_DOCDECL,false);
       x.setInput(in,null);
       boolean root=false;
       for(int e=x.nextToken();e!=x.END_DOCUMENT;e=x.nextToken()){
        if(e==x.DOCDECL)throw new IOException();
        if(e!=x.START_TAG)continue;
        if(x.getDepth()==1){root="calls".equals(x.getName());if(!root)throw new IOException();}
        if(!root||!"call".equals(x.getName()))continue;
        count++;
        try{
         long t=Long.parseLong(x.getAttributeValue(null,"date"));
         int k=Integer.parseInt(x.getAttributeValue(null,"type"));
         String d=x.getAttributeValue(null,"duration");
         int r=addRow(t,x.getAttributeValue(null,"number"),d==null?0:Long.parseLong(d),direction(k),x.getAttributeValue(null,"contact_name"),"گوشی");
         if(r>0)added++;if(r<0)invalid++;
        }catch(NumberFormatException bad){invalid++;}
       }
       if(!root)throw new IOException();
      }
     }
     db.setTransactionSuccessful();
    }finally{db.endTransaction();}
    js("importDone("+count+","+added+","+invalid+")");
   }catch(Exception e){js(uri==null?"denied()":Lang.t("historyMsg('فایل معتبر XML با ریشه calls و ردیف‌های call انتخاب کنید.')"));}
  });
 }
 void historyPage(int offset,String q){
  database();JSONArray a=new JSONArray();
  String where="instr(n,?)>0 OR instr(person,?)>0 OR instr(src,?)>0 OR instr(kind,?)>0";
  String[] args={q,q,q,q};
  long total=android.database.DatabaseUtils.queryNumEntries(db,"calls",where,args);
  try(android.database.Cursor c=db.query("calls",null,where,args,null,null,"t DESC,rowid DESC",Math.max(offset,0)+",60")){
   while(c.moveToNext())a.put(new JSONArray().put(c.getLong(0)).put(c.getString(1)).put(c.getLong(2)).put(Lang.t(c.getString(3))).put(c.getString(4)).put(Lang.t(c.getString(5))));
  }
  js("historyReady("+offset+","+total+","+a+")");
 }
 void pickBackup(){
  try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),75);}
  catch(Exception e){js(Lang.t("historyMsg('انتخابگر فایل پیدا نشد')"));}
 }
 public class Bridge {
    @JavascriptInterface public void team(String invite){
      if(invite==null||invite.length()>300||(!invite.isEmpty()&&!invite.matches("QB2/[a-zA-Z0-9.:-]{2,120}/20[1-8]/[a-f0-9]{32}/[a-f0-9]{32}/[-D]")))return;
      runOnUiThread(()->{
       Team.scanned=invite.isEmpty()?null:invite;
       startActivity(new Intent(Phone.this,Team.class));
      });
    }
  @JavascriptInterface public void alerts(){runOnUiThread(()->Updates.menu(Phone.this));}

  @JavascriptInterface public boolean language(String code){
    if(ring||speaking || !Lang.save(Phone.this,code))return false;
    worker.post(()->{
      if(closed)return;
      if(started){
        try{if(new JSONArray(new String(status(),StandardCharsets.UTF_8)).optInt(2)>0){js("alert("+JSONObject.quote(Lang.t("ابتدا تماس را پایان دهید"))+")");return;}}catch(Exception e){return;}
        stop();started=false;connectedSlots=0;Live.end(Phone.this);
      }
      runOnUiThread(()->{if(!closed)recreate();});
    });return true;
  }

    @JavascriptInterface public void options(int flags,int days){worker.post(()->policy(flags,days));}
    @JavascriptInterface public void device(String op){
     runOnUiThread(()->{
      try{
       if(op.equals("contactNumber")){
        startActivity(new Intent(Intent.ACTION_DIAL,android.net.Uri.fromParts("tel","+989122272694",null)));
        return;
       }
       if(op.equals("request"))startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,"Qsip-request.json"),81);
       if(op.equals("install"))startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),82);
       if(op.equals("notifications")&&Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},87);else if(op.equals("notifications"))startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName()));
      }catch(Exception e){js(Lang.t("note('این گزینه در گوشی در دسترس نیست')"));}
     });
    }

    @JavascriptInterface public void history(String op,String arg,int offset){
      if(op.equals("phone")){
        runOnUiThread(()->{
         try{
          if(checkSelfPermission(android.Manifest.permission.READ_CALL_LOG)==0)readLog(null);
          else requestPermissions(new String[]{android.Manifest.permission.READ_CALL_LOG},76);
         }catch(Exception e){js("denied()");}
        });return;
      }
      if(op.equals("xml")){runOnUiThread(()->pickBackup());return;}
      historyThread.execute(()->{
       try{
        database();
        if(op.equals("clear"))db.delete("calls",null,null);
        if(op.equals("add")){
          JSONObject o=new JSONObject(arg);
          addRow(o.getLong("t"),o.getString("n"),o.optLong("seconds"),Lang.canonical(o.optString("dir")),"","Qsip "+o.optString("line"));
          return;
        }
        historyPage(offset,arg);
       }catch(Exception e){js(Lang.t("historyMsg('خطای خواندن یا ذخیرهٔ سابقه')"));}
      });
    }
    @JavascriptInterface public void levels(int mic,int spk){
      worker.post(()->{if(gain(mic,spk)!=0)js(Lang.t("note('تغییر سطح صدا ممکن نشد')"));});
    }

    @JavascriptInterface public void open(String type){runOnUiThread(()->openApp(type.equals("contact")));}
    @JavascriptInterface public void recordings(String op,String name){
      worker.post(()->{
       if(op.equals("list")){library();return;}
       if(!name.matches("Qsip-[0-9]+[.]wav")||name.equals(current))return;
       File file=new File(getFilesDir(),name);
       if(op.equals("delete")){releasePlayer();if(!file.delete())js(Lang.t("note('حذف ناموفق بود')"));library();return;}
       if(op.equals("export")){
         runOnUiThread(()->{
          try{exporting=file;startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/wav").putExtra(Intent.EXTRA_TITLE,name),73);}
          catch(Exception e){js(Lang.t("note('پوشهٔ مقصد در دسترس نیست')"));}
         });return;
       }
       releasePlayer();
       if(op.equals("play")&&!speaking)try{
         player=new MediaPlayer();player.setDataSource(file.getAbsolutePath());player.prepare();
         player.setOnCompletionListener(m->{releasePlayer();js("stopped()");});player.start();
       }catch(Exception e){releasePlayer();js(Lang.t("stopped();note('پخش ناموفق بود')"));}
      });
    }

    @JavascriptInterface public void connect(String data){
      runOnUiThread(()->{
       if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=0){
        pending=data;requestPermissions(Build.VERSION.SDK_INT>=33?new String[]{android.Manifest.permission.RECORD_AUDIO,android.Manifest.permission.POST_NOTIFICATIONS}:new String[]{android.Manifest.permission.RECORD_AUDIO},1);
       }else {prepareLogin(data);if(!prefs.getBoolean("asked",false)){prefs.edit().putBoolean("asked",true).apply();Updates.permission(Phone.this);}}
      });
    }
    @JavascriptInterface public void init(){
      worker.post(()->{
       displayIdentity();
       for(int i=0;i<4;i++){String s=prefs.getString("slot"+i,"");
       if(!s.isEmpty())try{js("restore("+JSONObject.quote(secure(s,false))+")");}catch(Exception e){js(Lang.t("note('حساب ذخیره شده باز نشد')"));}}
      });
    }
    @JavascriptInterface public void send(String c,String arg){
      worker.post(()->{
       if(c.equals("forget")&&arg.matches("[0-3]")){prefs.edit().remove("slot"+arg).apply();return;}
       if(c.equals("remove")){
        if(!arg.matches("[0-3]"))return;
        if(started&&action("remove",arg)!=0){js(Lang.t("note('در حین تماس حذف ممکن نیست')"));return;}
        connectedSlots&=~(1<<Integer.parseInt(arg));if(connectedSlots==0)Live.end(Phone.this);
        prefs.edit().remove("slot"+arg).apply();js("removed("+arg+")");return;
       }
       if(c.equals("record")){
        if(getFilesDir().getUsableSpace()<24000000L){js(Lang.t("note('فضای کافی وجود ندارد')"));return;}
        String name="Qsip-"+System.currentTimeMillis()+".wav";
        File f=new File(getFilesDir(),name);
        if(action("record",f.getAbsolutePath())==0){current=name;js(Lang.t("note('ضبط شروع شد')"));}
        else js(Lang.t("note('برای ضبط فقط یک تماس فعال لازم است')"));
        return;
       }
       if(!c.matches("forward|retry|select|speaker|finish|hold|resume|mic|merge|transfer|tone|answer|call|end"))return;
       if(c.equals("speaker")){audio.setSpeakerphoneOn(arg.equals("1"));return;}
       int r=action(c,arg);
       if(r!=0)js(Lang.t("note('درخواست تماس انجام نشد • ")+r+"')");
      });
    }
 }
 public void onRequestPermissionsResult(int id,String[] perms,int[] g){
   if(id==921){allowScan();return;}if(id==919)return;
   if(id==87){js(Lang.t("note('وضعیت اعلان در تنظیمات اندروید قابل تغییر است')"));return;}
   if(id==76){if(g.length>0&&g[0]==0)readLog(null);else js("denied()");return;}
   String s=pending;pending=null;
   if(g.length>0&&g[0]==0&&s!=null)prepareLogin(s);else js("result(-88)");
 }
 Runnable tick=new Runnable(){public void run(){
   if(closed)return;
   if(started){
    String s=new String(status(),StandardCharsets.UTF_8);
    try{
     JSONArray arr=new JSONArray(s);
     if(!current.isEmpty()&&arr.optInt(16)==0){
       current="";js(Lang.t("note('ضبط پایان یافت • بخش ضبط‌ها')"));
     }
     boolean incoming=arr.optInt(3)==1;
     if(incoming!=ring){ring=incoming;runOnUiThread(()->{if(closed)return;notifyCall(ring);if(bell!=null){if(ring)bell.play();else bell.stop();}});}
     boolean live=arr.optInt(2)>0;
     if(live!=speaking){speaking=live;if(live){releasePlayer();js("stopped()");}if(!live)audio.setSpeakerphoneOn(false);audio.setMode(live?AudioManager.MODE_IN_COMMUNICATION:AudioManager.MODE_NORMAL);}
    }catch(Exception ignored){}
    js("syncPhone("+s+");audioSample("+(speaking?meter():0)+")");
   }
   worker.postDelayed(this,speaking?95:450);
 }};
 volatile boolean speaking;
 protected void onCreate(Bundle state){
    super.onCreate(state);Lang.init(this);Updates.schedule(this);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
    getWindow().setStatusBarColor(0xff101d34);getWindow().setNavigationBarColor(0xff101d34);
    prefs=getSharedPreferences("qs",MODE_PRIVATE);
    audio=(AudioManager)getSystemService(AUDIO_SERVICE);
    bell=RingtoneManager.getRingtone(this,RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE));
    thread.start();worker=new Handler(thread.getLooper());
    web=new WebView(this);setContentView(web);
    web.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});
    WebSettings w=web.getSettings();w.setJavaScriptEnabled(true);w.setDomStorageEnabled(true);
    w.setAllowFileAccess(false);w.setAllowContentAccess(false);w.setBlockNetworkLoads(true);
    web.setWebChromeClient(new WebChromeClient(){
      public void onPermissionRequest(PermissionRequest p){
       String[] resources=p.getResources();
       if(scan!=null||!"https".equals(p.getOrigin().getScheme())||!"qsip.invalid".equals(p.getOrigin().getHost())||
        resources.length!=1||!resources[0].equals(PermissionRequest.RESOURCE_VIDEO_CAPTURE)){p.deny();return;}
       scan=p;
       if(checkSelfPermission("android.permission.CAMERA")==0)allowScan();
       else requestPermissions(new String[]{"android.permission.CAMERA"},921);
      }
      public void onPermissionRequestCanceled(PermissionRequest p){if(scan==p)scan=null;}
    });
    web.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
    web.addJavascriptInterface(new Bridge(),"SIP");
    try{
      String html=new String(asset(Lang.file()),"UTF-8").replace("url(vazir.ttf)","url(data:font/ttf;base64,"+Base64.encodeToString(asset("vazir.ttf"),2)+")");
      html=html.replace("/*PAIR_LIB*/",new String(asset("pair-lib.js"),StandardCharsets.UTF_8));
      web.loadDataWithBaseURL("https://qsip.invalid/",html,"text/html","UTF-8",null);
    }catch(Exception e){throw new RuntimeException(e);}
    worker.post(tick);
 }
 public void onBackPressed(){web.evaluateJavascript("back()",r->{if("false".equals(r))moveTaskToBack(true);});}
 protected void onDestroy(){
    Live.end(this);closed=true;notifyCall(false);historyThread.execute(()->{if(db!=null)db.close();});historyThread.shutdown();if(bell!=null)bell.stop();
    worker.post(()->{releasePlayer();if(started)stop();if(speaking){audio.setSpeakerphoneOn(false);audio.setMode(AudioManager.MODE_NORMAL);}thread.quitSafely();});
    web.destroy();super.onDestroy();
 }
}
