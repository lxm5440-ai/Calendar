package com.xlm.calendar;
import android.app.*;
import android.content.*;
import android.os.Build;
import org.json.*;
import java.util.*;
public class Events{
 static class Ev{long id;String title;int y,m,d,hour,min,repeat;}
 static final String[] REPEAT={"一次","每周","每月","每年"};
 static List<Ev> load(Context c){
  List<Ev> out=new ArrayList<>();
  try{
   JSONArray a=new JSONArray(c.getSharedPreferences("events",0).getString("list","[]"));
   for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);Ev e=new Ev();
    e.id=o.getLong("id");e.title=o.getString("t");e.y=o.getInt("y");e.m=o.getInt("m");e.d=o.getInt("d");
    e.hour=o.getInt("h");e.min=o.getInt("min");e.repeat=o.getInt("r");out.add(e);}
  }catch(Exception ignored){}
  return out;
 }
 static void save(Context c,List<Ev> list){
  try{JSONArray a=new JSONArray();
   for(Ev e:list){JSONObject o=new JSONObject();o.put("id",e.id);o.put("t",e.title);o.put("y",e.y);o.put("m",e.m);o.put("d",e.d);o.put("h",e.hour);o.put("min",e.min);o.put("r",e.repeat);a.put(o);}
   c.getSharedPreferences("events",0).edit().putString("list",a.toString()).apply();
  }catch(Exception ignored){}
 }
 static Calendar dateOnly(int y,int m,int d){Calendar c=Calendar.getInstance();c.clear();c.set(y,m,d);return c;}
 static boolean occursOn(Ev e,Calendar day){
  Calendar start=dateOnly(e.y,e.m,e.d),cur=dateOnly(day.get(Calendar.YEAR),day.get(Calendar.MONTH),day.get(Calendar.DATE));
  if(cur.before(start))return false;
  switch(e.repeat){
   case 0:return cur.equals(start);
   case 1:return cur.get(Calendar.DAY_OF_WEEK)==start.get(Calendar.DAY_OF_WEEK);
   case 2:return cur.get(Calendar.DATE)==Math.min(e.d,cur.getActualMaximum(Calendar.DATE));
   case 3:return cur.get(Calendar.MONTH)==e.m&&cur.get(Calendar.DATE)==Math.min(e.d,cur.getActualMaximum(Calendar.DATE));
  }
  return false;
 }
 static long nextTime(Ev e,long now){
  Calendar cur=Calendar.getInstance();cur.setTimeInMillis(now);
  Calendar start=dateOnly(e.y,e.m,e.d);
  Calendar day=dateOnly(cur.get(Calendar.YEAR),cur.get(Calendar.MONTH),cur.get(Calendar.DATE));
  if(day.before(start))day=(Calendar)start.clone();
  for(int i=0;i<2200;i++){
   if(occursOn(e,day)){
    Calendar t=(Calendar)day.clone();t.set(Calendar.HOUR_OF_DAY,e.hour);t.set(Calendar.MINUTE,e.min);t.set(Calendar.SECOND,0);t.set(Calendar.MILLISECOND,0);
    if(t.getTimeInMillis()>now)return t.getTimeInMillis();
    if(e.repeat==0)return -1;
   }
   day.add(Calendar.DATE,1);
  }
  return -1;
 }
 static PendingIntent pending(Context c,Ev e){
  Intent i=new Intent(c,ReminderReceiver.class);i.putExtra("title",e.title);i.putExtra("id",e.id);
  return PendingIntent.getBroadcast(c,(int)(e.id&0x7fffffff),i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 }
 static void scheduleOne(Context c,Ev e){
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
  if(am==null)return;
  PendingIntent pi=pending(c,e);am.cancel(pi);
  long t=nextTime(e,System.currentTimeMillis());
  if(t<0)return;
  try{
   if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms())
    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t,pi);
   else
    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t,pi);
  }catch(SecurityException ex){
   try{am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t,pi);}catch(Exception ignored){}
  }
 }
 static void cancelOne(Context c,Ev e){
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
  if(am!=null)am.cancel(pending(c,e));
 }
 static void scheduleAll(Context c){for(Ev e:load(c))scheduleOne(c,e);}
}
