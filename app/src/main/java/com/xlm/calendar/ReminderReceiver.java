package com.xlm.calendar;
import android.app.*;
import android.content.*;
import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver{
 public void onReceive(Context c,Intent i){
  String title=i.getStringExtra("title");if(title==null)title="日历事件";
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  if(nm==null)return;
  if(Build.VERSION.SDK_INT>=26)
   nm.createNotificationChannel(new NotificationChannel("events","事件提醒",NotificationManager.IMPORTANCE_HIGH));
  Intent open=new Intent(c,MainActivity.class);open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  PendingIntent pi=PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"events"):new Notification.Builder(c);
  b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("日历提醒").setContentText(title)
   .setAutoCancel(true).setContentIntent(pi);
  nm.notify((int)(i.getLongExtra("id",1)&0x7fffffff),b.build());
  Events.scheduleAll(c);
 }
}
