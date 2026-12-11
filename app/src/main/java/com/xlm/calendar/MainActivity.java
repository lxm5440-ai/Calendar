package com.xlm.calendar;
import android.Manifest;
import android.app.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity{
 Calendar view=Calendar.getInstance(),sel=Calendar.getInstance();
 LinearLayout gridBox,detailBox,eventBox,listBox;
 TextView bigMonth,yearMonth,prevNum,nextNum;
 boolean listMode=false;
 float downX,downY;
 static final int RED=0xFFE5484D,DARK=0xFF222222,GRAY=0xFF888888,LIGHT=0xFFCCCCCC;
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color,int r){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(r));return g;}
 TextView tv(String s,int sp,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);return t;}
 protected void onCreate(Bundle b){
  super.onCreate(b);
  Events.scheduleAll(this);
  ScrollView sv=new ScrollView(this);sv.setBackgroundColor(0xFFF7F7F7);sv.setFillViewport(true);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(16),dp(10),dp(16),dp(12));
  sv.addView(root);setContentView(sv);
  LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
  prevNum=tv("",20,GRAY,true);prevNum.setGravity(Gravity.CENTER);
  prevNum.setOnClickListener(v->changeMonth(-1));
  head.addView(prevNum,new LinearLayout.LayoutParams(dp(42),dp(56)));
  LinearLayout center=new LinearLayout(this);center.setOrientation(LinearLayout.VERTICAL);center.setGravity(Gravity.CENTER);
  bigMonth=tv("",42,RED,true);bigMonth.setGravity(Gravity.CENTER);bigMonth.setPadding(0,-dp(6),0,-dp(4));
  yearMonth=tv("",12,GRAY,false);yearMonth.setGravity(Gravity.CENTER);
  center.addView(bigMonth);center.addView(yearMonth);
  head.addView(center,new LinearLayout.LayoutParams(dp(84),-2));
  nextNum=tv("",20,GRAY,true);nextNum.setGravity(Gravity.CENTER);
  nextNum.setOnClickListener(v->changeMonth(1));
  head.addView(nextNum,new LinearLayout.LayoutParams(dp(42),dp(56)));
  View sp=new View(this);head.addView(sp,new LinearLayout.LayoutParams(0,1,1));
  head.addView(btn("今天",v->{view=Calendar.getInstance();sel=Calendar.getInstance();listMode=false;render();}));
  head.addView(btn("节日",v->{listMode=!listMode;render();}));
  root.addView(head);
  TextView hint=tv("左右滑动切换月份 · 点日期添加事件",11,LIGHT,false);hint.setGravity(Gravity.CENTER);hint.setPadding(0,dp(2),0,dp(6));
  root.addView(hint);
  gridBox=card();gridBox.setPadding(dp(8),dp(8),dp(8),dp(8));root.addView(gridBox);
  detailBox=card();detailBox.setPadding(dp(14),dp(10),dp(14),dp(10));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);root.addView(detailBox,lp);
  eventBox=card();eventBox.setPadding(dp(14),dp(8),dp(14),dp(8));
  LinearLayout.LayoutParams lp3=new LinearLayout.LayoutParams(-1,-2);lp3.topMargin=dp(10);root.addView(eventBox,lp3);
  listBox=card();listBox.setPadding(dp(16),dp(8),dp(16),dp(8));
  LinearLayout.LayoutParams lp2=new LinearLayout.LayoutParams(-1,-2);lp2.topMargin=dp(10);root.addView(listBox,lp2);
  render();
 }
 LinearLayout card(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setBackground(bg(Color.WHITE,18));return l;}
 public boolean dispatchTouchEvent(MotionEvent e){
  if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();}
  if(e.getAction()==MotionEvent.ACTION_UP&&!listMode){
   float dx=e.getX()-downX,dy=e.getY()-downY;
   if(Math.abs(dx)>dp(64)&&Math.abs(dx)>Math.abs(dy)*1.5f){changeMonth(dx<0?1:-1);return true;}
  }
  return super.dispatchTouchEvent(e);
 }
 void changeMonth(int delta){
  int day=sel.get(Calendar.DATE);
  view.add(Calendar.MONTH,delta);
  sel=(Calendar)view.clone();
  sel.set(Calendar.DATE,Math.min(day,sel.getActualMaximum(Calendar.DATE)));
  listMode=false;render();
 }
 Button btn(String s,View.OnClickListener l){
  Button b=new Button(this);b.setText(s);b.setTextSize(14);b.setTextColor(RED);b.setAllCaps(false);
  b.setBackground(bg(0xFFFFE9E9,16));b.setPadding(dp(12),dp(2),dp(12),dp(2));b.setOnClickListener(l);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(34));lp.leftMargin=dp(8);b.setLayoutParams(lp);
  return b;
 }
 boolean sameDay(Calendar a,Calendar b){return a.get(Calendar.YEAR)==b.get(Calendar.YEAR)&&a.get(Calendar.DAY_OF_YEAR)==b.get(Calendar.DAY_OF_YEAR);}
 void render(){
  int y=view.get(Calendar.YEAR),m=view.get(Calendar.MONTH);
  bigMonth.setText(String.valueOf(m+1));
  yearMonth.setText(y+"年"+(m+1)+"月");
  prevNum.setText(String.valueOf(((m+11)%12)+1));
  nextNum.setText(String.valueOf(((m+1)%12)+1));
  gridBox.removeAllViews();detailBox.removeAllViews();eventBox.removeAllViews();listBox.removeAllViews();
  gridBox.setVisibility(listMode?View.GONE:View.VISIBLE);
  detailBox.setVisibility(listMode?View.GONE:View.VISIBLE);
  eventBox.setVisibility(listMode?View.GONE:View.VISIBLE);
  listBox.setVisibility(listMode?View.VISIBLE:View.GONE);
  if(listMode){renderList();return;}
  List<Events.Ev> evs=Events.load(this);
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
    cell.setPadding(0,dp(4),0,dp(3));
    if(isSel)cell.setBackground(bg(RED,14));
    else if(isToday){GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(14));g.setStroke(dp(1),RED);cell.setBackground(g);}
    String fest=Cal.festival(day.getTime());
    int dc=isSel?Color.WHITE:!inMonth?LIGHT:(weekend||fest!=null)?RED:DARK;
    TextView d=tv(String.valueOf(day.get(Calendar.DATE)),17,dc,isToday||isSel);d.setGravity(Gravity.CENTER);
    String sub=fest!=null?fest:Cal.lunarShort(day.getTime());
    if(sub.length()>3)sub=sub.substring(0,3);
    TextView s=tv(sub,10,isSel?0xFFFFD9D9:!inMonth?LIGHT:fest!=null?RED:GRAY,false);s.setGravity(Gravity.CENTER);
    cell.addView(d);cell.addView(s);
    boolean has=false;for(Events.Ev e:evs)if(Events.occursOn(e,day)){has=true;break;}
    View dot=new View(this);
    GradientDrawable dg=new GradientDrawable();dg.setShape(GradientDrawable.OVAL);dg.setColor(has?(isSel?Color.WHITE:RED):Color.TRANSPARENT);
    dot.setBackground(dg);
    LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(dp(5),dp(5));dlp.topMargin=dp(2);dlp.gravity=Gravity.CENTER_HORIZONTAL;
    cell.addView(dot,dlp);
    cell.setOnClickListener(v->{sel=(Calendar)day.clone();if(day.get(Calendar.MONTH)!=m)view=(Calendar)day.clone();render();});
    r.addView(cell,new LinearLayout.LayoutParams(0,-2,1));
    cur.add(Calendar.DATE,1);
   }
   gridBox.addView(r);
  }
  renderDetail(evs);
  renderEvents(evs);
 }
 void renderDetail(List<Events.Ev> evs){
  LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
  top.addView(tv(sel.get(Calendar.YEAR)+"年"+(sel.get(Calendar.MONTH)+1)+"月"+sel.get(Calendar.DATE)+"日 "+Cal.WEEK[sel.get(Calendar.DAY_OF_WEEK)-1],17,DARK,true),new LinearLayout.LayoutParams(0,-2,1));
  top.addView(btn("+ 事件",v->addEventDialog()));
  detailBox.addView(top);
  Date sd=sel.getTime();
  TextView lu=tv("农历 "+Cal.lunarFull(sd),14,GRAY,false);lu.setPadding(0,dp(4),0,0);detailBox.addView(lu);
  String fest=Cal.festival(sd);
  if(fest!=null){TextView f=tv(fest+(isStatutory(fest)?" · 法定假日":""),14,RED,true);f.setPadding(0,dp(4),0,0);detailBox.addView(f);}
  boolean any=false;
  for(Events.Ev e:evs)if(Events.occursOn(e,sel)){any=true;detailBox.addView(eventRow(e,true));}
  if(!any){TextView n=tv("当天暂无事件，点「+ 事件」添加",12,LIGHT,false);n.setPadding(0,dp(6),0,dp(2));detailBox.addView(n);}
 }
 void renderEvents(List<Events.Ev> evs){
  eventBox.addView(tv("我的事件",15,DARK,true));
  if(evs.isEmpty()){
   TextView n=tv("还没有事件",12,LIGHT,false);n.setPadding(0,dp(6),0,dp(6));eventBox.addView(n);return;
  }
  long now=System.currentTimeMillis();
  List<Events.Ev> sorted=new ArrayList<>(evs);
  Collections.sort(sorted,(a,b)->{
   long ta=Events.nextTime(a,now),tb=Events.nextTime(b,now);
   if(ta<0&&tb<0)return 0;if(ta<0)return 1;if(tb<0)return -1;return Long.compare(ta,tb);
  });
  for(Events.Ev e:sorted)eventBox.addView(eventRow(e,false));
 }
 View eventRow(Events.Ev e,boolean compact){
  LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(0,dp(7),0,dp(7));
  View bar=new View(this);bar.setBackground(bg(RED,2));
  LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(dp(3),dp(30));blp.rightMargin=dp(10);r.addView(bar,blp);
  LinearLayout left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);
  left.addView(tv(e.title,15,DARK,true));
  long next=Events.nextTime(e,System.currentTimeMillis());
  String sub=String.format(Locale.CHINA,"%02d:%02d · %s",e.hour,e.min,Events.REPEAT[e.repeat]);
  if(!compact){
   if(next>0){Calendar n=Calendar.getInstance();n.setTimeInMillis(next);
    sub+=" · 下次 "+n.get(Calendar.YEAR)+"/"+(n.get(Calendar.MONTH)+1)+"/"+n.get(Calendar.DATE);}
   else sub+=" · 已结束";
  }
  left.addView(tv(sub,12,GRAY,false));
  r.addView(left,new LinearLayout.LayoutParams(0,-2,1));
  TextView del=tv("✕",16,RED,true);del.setGravity(Gravity.CENTER);del.setPadding(dp(10),dp(6),dp(4),dp(6));
  del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("删除事件").setMessage("删除「"+e.title+"」？")
   .setNegativeButton("取消",null)
   .setPositiveButton("删除",(d,w)->{
    List<Events.Ev> list=Events.load(this);
    for(Iterator<Events.Ev> it=list.iterator();it.hasNext();)if(it.next().id==e.id)it.remove();
    Events.save(this,list);Events.cancelOne(this,e);render();
   }).show());
  r.addView(del);
  return r;
 }
 void addEventDialog(){
  LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(20),dp(8),dp(20),0);
  EditText input=new EditText(this);input.setHint("事件名称，如：交房租 / 生日");input.setSingleLine(true);
  box.addView(input);
  int[] hm={9,0};
  Button timeBtn=new Button(this);timeBtn.setAllCaps(false);timeBtn.setText("提醒时间 09:00");
  timeBtn.setOnClickListener(v->new TimePickerDialog(this,(p,h,mi)->{
   hm[0]=h;hm[1]=mi;timeBtn.setText(String.format(Locale.CHINA,"提醒时间 %02d:%02d",h,mi));
  },hm[0],hm[1],true).show());
  box.addView(timeBtn);
  TextView lab=tv("重复",13,GRAY,true);lab.setPadding(0,dp(10),0,dp(2));box.addView(lab);
  Spinner spin=new Spinner(this);
  spin.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,
   new String[]{"一次（仅当天）","每周（同一星期）","每月（同一日）","每年（同一月日）"}));
  box.addView(spin);
  new AlertDialog.Builder(this)
   .setTitle(sel.get(Calendar.YEAR)+"年"+(sel.get(Calendar.MONTH)+1)+"月"+sel.get(Calendar.DATE)+"日 添加事件")
   .setView(box).setNegativeButton("取消",null)
   .setPositiveButton("保存",(d,w)->{
    String title=input.getText().toString().trim();
    if(title.isEmpty()){Toast.makeText(this,"先填事件名称",Toast.LENGTH_SHORT).show();return;}
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
     requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},1);
    Events.Ev e=new Events.Ev();
    e.id=System.currentTimeMillis();e.title=title;
    e.y=sel.get(Calendar.YEAR);e.m=sel.get(Calendar.MONTH);e.d=sel.get(Calendar.DATE);
    e.hour=hm[0];e.min=hm[1];e.repeat=spin.getSelectedItemPosition();
    List<Events.Ev> list=Events.load(this);list.add(e);Events.save(this,list);Events.scheduleOne(this,e);
    Toast.makeText(this,"已添加，"+Events.REPEAT[e.repeat]+"提醒",Toast.LENGTH_SHORT).show();
    render();
   }).show();
 }
 static boolean isStatutory(String f){return Arrays.asList("元旦","春节","除夕","清明节","劳动节","端午节","中秋节","国庆节").contains(f);}
 void renderList(){
  bigMonth.setText(String.valueOf(view.get(Calendar.MONTH)+1));
  Calendar c=Calendar.getInstance();c.set(Calendar.HOUR_OF_DAY,0);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);
  long todayMs=c.getTimeInMillis();
  int shown=0;
  for(int i=0;i<400&&shown<40;i++){
   String f=Cal.festival(c.getTime());
   if(f!=null){
    LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(0,dp(10),0,dp(10));
    LinearLayout left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);
    left.addView(tv(f+(isStatutory(f)?"  休":""),16,isStatutory(f)?RED:DARK,true));
    String lf=Cal.lunarFull(c.getTime());
    left.addView(tv(c.get(Calendar.YEAR)+"年"+(c.get(Calendar.MONTH)+1)+"月"+c.get(Calendar.DATE)+"日 "+Cal.WEEK[c.get(Calendar.DAY_OF_WEEK)-1]+" · 农历"+lf.substring(lf.indexOf('）')+1),12,GRAY,false));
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
