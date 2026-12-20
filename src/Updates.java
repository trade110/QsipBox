package ir.qsip.box;
import android.app.*;
import android.app.job.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import java.io.*;
import java.net.*;
import org.json.JSONObject;

public final class Updates extends JobService {
 static final String ROOT="https://raw.githubusercontent.com/trade110/QsipBox/main/";
 static final String PAGE="https://github.com/trade110/QsipBox/tree/main/downloads";
 static final String KEY="box";
 static final int JOB=609;
 static final String[][] labels={
  {"Check for updates","فحص التحديثات","Vérifier les mises à jour","Updates suchen","检查更新","Проверить обновления","بررسی نسخهٔ جدید"},
  {"Daily GitHub alerts","تنبيهات GitHub اليومية","Alertes GitHub quotidiennes","Tägliche GitHub-Hinweise","每日 GitHub 提醒","Уведомления GitHub раз в день","اعلان روزانهٔ نسخهٔ جدید از گیت‌هاب"},
  {"New version","نسخة جديدة","Nouvelle version","Neue Version","新版本","Новая версия","نسخهٔ جدید"},
  {"Up to date","أحدث نسخة","À jour","Aktuell","已是最新版本","Последняя версия","نسخهٔ شما به‌روز است"},
  {"Cannot reach GitHub","تعذر الوصول إلى GitHub","GitHub inaccessible","GitHub nicht erreichbar","无法连接 GitHub","GitHub недоступен","بررسی گیت‌هاب ممکن نشد"},
  {"Download","تحميل","Télécharger","Herunterladen","下载","Скачать","دانلود"},
  {"New message","رسالة جديدة","Nouveau message","Neue Nachricht","新消息","Новое сообщение","پیام جدید"},
  {"Background connection","اتصال في الخلفية","Connexion en arrière-plan","Hintergrundverbindung","后台连接","Фоновое соединение","اتصال در پس‌زمینه"},
  {"Notifications","الإشعارات","Notifications","Benachrichtigungen","通知","Уведомления","تنظیمات اعلان‌ها"}
 };
 static String label(int n){return labels[n][Lang.idx<0?6:Lang.idx];}
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("updates",0);}
 static void permission(Activity a){
  if(Build.VERSION.SDK_INT>=33 && a.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
   a.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},919);
 }
 static void schedule(Context c){
  JobScheduler j=c.getSystemService(JobScheduler.class);
  if(!prefs(c).getBoolean("enabled",false)){j.cancel(JOB);return;}
  if(j.getPendingJob(JOB)==null)j.schedule(new JobInfo.Builder(JOB,new ComponentName(c,Updates.class))
    .setPersisted(true).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(86400000L).build());
 }
 static void menu(Activity a){
  new AlertDialog.Builder(a).setTitle(label(8)).setItems(new String[]{label(0), (prefs(a).getBoolean("enabled",false)?"☑ ":"☐ ")+label(1),label(8)},(d,i)->{
   if(i==0)new Thread(()->check(a,a)).start();
   if(i==1){
    boolean enable=!prefs(a).getBoolean("enabled",false);
    prefs(a).edit().putBoolean("enabled",enable).apply();schedule(a);
    if(enable){permission(a);new Thread(()->check(a,null)).start();}
    android.widget.Toast.makeText(a,(enable?"☑ ":"☐ ")+label(1),1).show();
   }
   if(i==2)try{a.startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,a.getPackageName()));}catch(Exception ignored){}
  }).show();
 }
 static void check(Context c,Activity manual){
  HttpURLConnection h=null;
  try{
   h=(HttpURLConnection)new URL(ROOT+"updates.json").openConnection();
   h.setInstanceFollowRedirects(false);h.setConnectTimeout(8000);h.setReadTimeout(8000);h.setUseCaches(false);
   if(h.getResponseCode()!=200)throw new IOException();
   ByteArrayOutputStream buf=new ByteArrayOutputStream();
   try(InputStream in=h.getInputStream()){
    byte[] block=new byte[1024];int n;
    while((n=in.read(block))!=-1){if(buf.size()+n>8192)throw new IOException();buf.write(block,0,n);}
   }
   JSONObject info=new JSONObject(buf.toString("UTF-8")).getJSONObject(KEY);
   if(!c.getPackageName().equals(info.getString("package")))throw new IOException();
   int code=info.getInt("code");
   String ver=info.getString("version");
   if(!ver.matches("[0-9]{1,4}([.][0-9]{1,4}){2}"))throw new IOException();
   if(code<=c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionCode){show(manual,label(3),false);return;}
   String title=label(2)+" · "+ver;
   if(manual!=null){show(manual,title,true);return;}
   if(!prefs(c).getBoolean("enabled",false)||prefs(c).getInt("seen",0)>=code)return;
   NotificationManager nm=c.getSystemService(NotificationManager.class);
   nm.createNotificationChannel(new NotificationChannel("updates",label(2),3));
   if(!nm.areNotificationsEnabled()||nm.getNotificationChannel("updates").getImportance()==0)return;
   PendingIntent pi=PendingIntent.getActivity(c,JOB,new Intent(Intent.ACTION_VIEW,Uri.parse(PAGE)),PendingIntent.FLAG_IMMUTABLE);
   nm.notify(JOB,new Notification.Builder(c,"updates").setVisibility(Notification.VISIBILITY_SECRET).setSmallIcon(android.R.drawable.stat_sys_download_done)
    .setContentTitle(title).setContentText(label(5)+" · GitHub").setAutoCancel(true).setContentIntent(pi).build());
   prefs(c).edit().putInt("seen",code).apply();
  }catch(Exception e){show(manual,label(4),false);}finally{if(h!=null)h.disconnect();}
 }
 static void show(Activity a,String msg,boolean download){
  if(a==null)return;
  a.runOnUiThread(()->{
   if(a.isFinishing()||a.isDestroyed())return;
   AlertDialog.Builder b=new AlertDialog.Builder(a).setMessage(msg).setNegativeButton(android.R.string.cancel,null);
   if(download)b.setPositiveButton(label(5),(d,i)->{try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(PAGE)));}catch(Exception ignored){}});
   b.show();
  });
 }
 public boolean onStartJob(JobParameters p){
  Lang.init(this);new Thread(()->{check(this,null);jobFinished(p,false);}).start();return true;
 }
 public boolean onStopJob(JobParameters p){return false;}
}
