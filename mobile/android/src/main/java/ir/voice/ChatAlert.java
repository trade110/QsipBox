package ir.voice;
import android.app.*;
import android.content.*;
import org.json.JSONObject;

final class ChatAlert {
 static volatile String reading="";
 static final int ID=601;
 static void watch(Context context,TeamRoom r){
  Context c=context.getApplicationContext();
  r.arrival=packet->{
   try{
    String from=packet.substring(0,3);
    if(!from.matches("20[0-8]")||from.equals(reading)||!packet.startsWith("{",3))return;
    if(packet.startsWith("{\"type\":\"frame\"",3)||packet.startsWith("{\"type\":\"sound\"",3))return;
    JSONObject m=new JSONObject(packet.substring(3));
    if(!"msg".equals(m.optString("type"))||!(m.opt("body") instanceof String)||m.optString("body").trim().isEmpty())return;
    NotificationManager nm=c.getSystemService(NotificationManager.class);
    if(!nm.areNotificationsEnabled()||!new JSONObject(c.getSharedPreferences("invites",0).getString("settings","{}")).optBoolean("alerts",true))return;
    NotificationChannel previous=nm.getNotificationChannel("messages");
    if(previous!=null&&previous.getImportance()==0)return;
    NotificationChannel channel=new NotificationChannel("messages_quiet",Updates.label(6),NotificationManager.IMPORTANCE_LOW);
    channel.setLockscreenVisibility(Notification.VISIBILITY_SECRET);channel.setSound(null,null);
    channel.enableVibration(false);nm.createNotificationChannel(channel);
    Intent open=new Intent(c,Team.class).setAction("chat").putExtra("peer",from)
      .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
    PendingIntent pi=PendingIntent.getActivity(c,Integer.parseInt(from),open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    nm.notify(ID+Integer.parseInt(from),new Notification.Builder(c,"messages_quiet").setOnlyAlertOnce(true)
     .setContentTitle("Qsip Plus").setContentText(Updates.label(6)).setAutoCancel(true)
     .setVisibility(Notification.VISIBILITY_SECRET).setCategory(Notification.CATEGORY_MESSAGE)
     .setSmallIcon(android.R.drawable.sym_action_chat).setContentIntent(pi).build());
   }catch(Exception ignored){}
  };
 }
 static void read(Context c,String id){
  reading=id.matches("20[0-8]")?id:"";
  if(!reading.isEmpty())c.getSystemService(NotificationManager.class).cancel(ID+Integer.parseInt(id));
 }
}
