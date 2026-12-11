package com.xlm.calendar;
import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity{
 Calendar view=Calendar.getInstance(),sel=Calendar.getInstance();
 LinearLayout root,gridBox,detailBox,listBox;
 TextView title;
 boolean listMode=false;
 static final int RED=0xFFE5484D,DARK=0xFF222222,GRAY=0xFF888888,LIGHT=0xFFCCCCCC;
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color,int r){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(r));return g;}
 TextView tv(String s,int sp,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);return t;}
 protected void onCreate(Bundle b){
  super.onCreate(b);
  ScrollView sv=new ScrollView(this);sv.setBackgroundColor(0xFFF7F7F7);
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(16),dp(20),dp(16),dp(20));
  sv.addView(root);setContentView(sv);
  LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
  title=tv("",24,DARK,true);head.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  head.addView(btn("今天",v->{view=Calendar.getInstance();sel=Calendar.getInstance();listMode=false;render();}));
  head.addView(btn("节日",v->{listMode=!listMode;render();}));
  root.addView(head);
  LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setPadding(0,dp(8),0,dp(4));
  nav.addView(btn("‹ 上月",v->{view.add(Calendar.MONTH,-1);render();}));
  nav.addView(btn("下月 ›",v->{view.add(Calendar.MONTH,1);render();}));
  root.addView(nav);
  gridBox=new LinearLayout(this);gridBox.setOrientation(LinearLayout.VERTICAL);
  gridBox.setBackground(bg(Color.WHITE,18));gridBox.setPadding(dp(8),dp(10),dp(8),dp(10));
  root.addView(gridBox);
  detailBox=new LinearLayout(this);detailBox.setOrientation(LinearLayout.VERTICAL);
  detailBox.setBackground(bg(Color.WHITE,18));detailBox.setPadding(dp(16),dp(14),dp(16),dp(14));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);root.addView(detailBox,lp);
  listBox=new LinearLayout(this);listBox.setOrientation(LinearLayout.VERTICAL);
  listBox.setBackground(bg(Color.WHITE,18));listBox.setPadding(dp(16),dp(8),dp(16),dp(8));
  LinearLayout.LayoutParams lp2=new LinearLayout.LayoutParams(-1,-2);lp2.topMargin=dp(12);root.addView(listBox,lp2);
  render();
 }
 Button btn(String s,View.OnClickListener l){
  Button b=new Button(this);b.setText(s);b.setTextSize(14);b.setTextColor(RED);b.setAllCaps(false);
  b.setBackground(bg(0xFFFFE9E9,16));b.setPadding(dp(14),dp(4),dp(14),dp(4));b.setOnClickListener(l);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(36));lp.leftMargin=dp(8);b.setLayoutParams(lp);
  return b;
 }
 boolean sameDay(Calendar a,Calendar b){return a.get(Calendar.YEAR)==b.get(Calendar.YEAR)&&a.get(Calendar.DAY_OF_YEAR)==b.get(Calendar.DAY_OF_YEAR);}
 void render(){
  int y=view.get(Calendar.YEAR),m=view.get(Calendar.MONTH);
  title.setText(y+"年"+(m+1)+"月");
  gridBox.removeAllViews();detailBox.removeAllViews();listBox.removeAllViews();
  gridBox.setVisibility(listMode?View.GONE:View.VISIBLE);
  detailBox.setVisibility(listMode?View.GONE:View.VISIBLE);
  listBox.setVisibility(listMode?View.VISIBLE:View.GONE);
  if(listMode){renderList();return;}
  String[] wk={"日","一","二","三","四","五","六"};
  LinearLayout hr=new LinearLayout(this);
  for(int i=0;i<7;i++){TextView t=tv(wk[i],13,(i==0||i==6)?RED:GRAY,true);t.setGravity(Gravity.CENTER);hr.addView(t,new LinearLayout.LayoutParams(0,-2,1));}
  gridBox.addView(hr);
  Calendar first=(Calendar)view.clone();first.set(Calendar.DATE,1);
  int start=first.get(Calendar.DAY_OF_WEEK)-1;
  Calendar cur=(Calendar)first.clone();cur.add(Calendar.DATE,-start);
  Calendar today=Calendar.getInstance();
  for(int row=0;row<6;row++){
   LinearLayout r=new LinearLayout(this);
   for(int col=0;col<7;col++){
    final Calendar day=(Calendar)cur.clone();
    boolean inMonth=day.get(Calendar.MONTH)==m;
    boolean isToday=sameDay(day,today),isSel=sameDay(day,sel);
    boolean weekend=col==0||col==6;
    LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);
    cell.setPadding(0,dp(6),0,dp(6));
    if(isSel)cell.setBackground(bg(RED,14));
    else if(isToday){GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(14));g.setStroke(dp(1),RED);cell.setBackground(g);}
    String fest=Cal.festival(day.getTime());
    int dc=isSel?Color.WHITE:!inMonth?LIGHT:(weekend||fest!=null)?RED:DARK;
    TextView d=tv(String.valueOf(day.get(Calendar.DATE)),17,dc,isToday||isSel);d.setGravity(Gravity.CENTER);
    String sub=fest!=null?fest:Cal.lunarShort(day.getTime());
    if(sub.length()>3)sub=sub.substring(0,3);
    TextView s=tv(sub,10,isSel?0xFFFFD9D9:!inMonth?LIGHT:fest!=null?RED:GRAY,false);s.setGravity(Gravity.CENTER);
    cell.addView(d);cell.addView(s);
    cell.setOnClickListener(v->{sel=(Calendar)day.clone();if(day.get(Calendar.MONTH)!=m)view=(Calendar)day.clone();render();});
    r.addView(cell,new LinearLayout.LayoutParams(0,-2,1));
    cur.add(Calendar.DATE,1);
   }
   gridBox.addView(r);
  }
  Date sd=sel.getTime();
  detailBox.addView(tv(sel.get(Calendar.YEAR)+"年"+(sel.get(Calendar.MONTH)+1)+"月"+sel.get(Calendar.DATE)+"日 "+Cal.WEEK[sel.get(Calendar.DAY_OF_WEEK)-1],18,DARK,true));
  TextView lu=tv("农历 "+Cal.lunarFull(sd),15,GRAY,false);lu.setPadding(0,dp(6),0,0);detailBox.addView(lu);
  String fest=Cal.festival(sd);
  if(fest!=null){TextView f=tv(fest+(isStatutory(fest)?" · 法定假日":""),15,RED,true);f.setPadding(0,dp(6),0,0);detailBox.addView(f);}
 }
 static boolean isStatutory(String f){return Arrays.asList("元旦","春节","除夕","清明节","劳动节","端午节","中秋节","国庆节").contains(f);}
 void renderList(){
  title.setText("节日 / 假日");
  Calendar c=Calendar.getInstance();c.set(Calendar.HOUR_OF_DAY,0);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);
  long todayMs=c.getTimeInMillis();
  int shown=0;
  for(int i=0;i<400&&shown<40;i++){
   String f=Cal.festival(c.getTime());
   if(f!=null){
    LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(0,dp(10),0,dp(10));
    LinearLayout left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);
    left.addView(tv(f+(isStatutory(f)?"  休":""),16,isStatutory(f)?RED:DARK,true));
    left.addView(tv(c.get(Calendar.YEAR)+"年"+(c.get(Calendar.MONTH)+1)+"月"+c.get(Calendar.DATE)+"日 "+Cal.WEEK[c.get(Calendar.DAY_OF_WEEK)-1]+" · 农历"+Cal.lunarFull(c.getTime()).substring(Cal.lunarFull(c.getTime()).indexOf('）')+1),12,GRAY,false));
    r.addView(left,new LinearLayout.LayoutParams(0,-2,1));
    long diff=(c.getTimeInMillis()-todayMs)/86400000L;
    r.addView(tv(diff==0?"今天":diff+"天后",14,RED,true));
    listBox.addView(r);
    View line=new View(this);line.setBackgroundColor(0xFFF0F0F0);listBox.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
    shown++;
   }
   c.add(Calendar.DATE,1);
  }
  TextView note=tv("法定假日的调休安排以官方公布为准。",12,GRAY,false);note.setPadding(0,dp(10),0,dp(6));listBox.addView(note);
 }
}
