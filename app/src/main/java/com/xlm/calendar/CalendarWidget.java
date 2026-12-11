package com.xlm.calendar;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import java.util.*;
public class CalendarWidget extends AppWidgetProvider{
 public void onUpdate(Context c,AppWidgetManager m,int[] ids){
  for(int id:ids){
   Calendar now=Calendar.getInstance();
   RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_calendar);
   v.setTextViewText(R.id.day,String.valueOf(now.get(Calendar.DATE)));
   v.setTextViewText(R.id.ym,now.get(Calendar.YEAR)+"年"+(now.get(Calendar.MONTH)+1)+"月");
   v.setTextViewText(R.id.week,Cal.WEEK[now.get(Calendar.DAY_OF_WEEK)-1]);
   v.setTextViewText(R.id.lunar,"农历 "+Cal.lunarFull(now.getTime()));
   String f=Cal.festival(now.getTime());
   v.setTextViewText(R.id.festival,f==null?"":f);
   Intent i=new Intent(c,MainActivity.class);
   v.setOnClickPendingIntent(R.id.root,PendingIntent.getActivity(c,id,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
   m.updateAppWidget(id,v);
  }
 }
}
