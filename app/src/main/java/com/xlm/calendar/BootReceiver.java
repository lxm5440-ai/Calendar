package com.xlm.calendar;
import android.content.*;
public class BootReceiver extends BroadcastReceiver{
 public void onReceive(Context c,Intent i){Events.scheduleAll(c);}
}
