package ir.voice;
import android.app.*;
import android.content.*;
import android.os.*;
public final class TeamLive extends Service {
 static void start(Context c){
  try{c.startForegroundService(new Intent(c,TeamLive.class));}catch(RuntimeException ex){
   new Handler(Looper.getMainLooper()).post(()->android.widget.Toast.makeText(c,Updates.label(7)+" ⚠",1).show());
  }
 }
 static void end(Context c){c.stopService(new Intent(c,TeamLive.class));}
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){
  Lang.init(this);
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("presence",Updates.label(7),2));
  Intent open=new Intent(this,Team.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  PendingIntent pi=PendingIntent.getActivity(this,37,open,PendingIntent.FLAG_IMMUTABLE);
  try{startForeground(37,new Notification.Builder(this,"presence").setContentTitle(Updates.label(7))
   .setSmallIcon(android.R.drawable.stat_notify_sync).setContentIntent(pi).setVisibility(Notification.VISIBILITY_SECRET).setOngoing(true).build());}
  catch(RuntimeException e){stopSelf();}
  return START_NOT_STICKY;
 }
}
