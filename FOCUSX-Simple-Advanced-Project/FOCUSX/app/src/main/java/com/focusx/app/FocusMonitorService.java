package com.focusx.app;

import android.app.*;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.*;
import java.util.*;

public class FocusMonitorService extends Service {
    private final Handler handler=new Handler(Looper.getMainLooper());
    private boolean blockOpen=false;
    private final Runnable monitor=new Runnable(){public void run(){
        android.content.SharedPreferences prefs=getSharedPreferences(MainActivity.PREFS,0);
        long end=prefs.getLong("ends_at",0);
        if(end==0){stopSelf();return;}
        if(System.currentTimeMillis()>=end){MainActivity.finishSession(FocusMonitorService.this);stopSelf();return;}
        Set<String> blocked=prefs.getStringSet(MainActivity.APPS,new HashSet<>());
        String foreground=currentPackage();
        if(foreground!=null && blocked.contains(foreground) && !blockOpen){
            blockOpen=true; Intent i=new Intent(FocusMonitorService.this,BlockActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP); startActivity(i);
        } else if(foreground!=null && !blocked.contains(foreground)){blockOpen=false;}
        handler.postDelayed(this,1000);
    }};
    @Override public void onCreate(){
        super.onCreate();
        Intent open=new Intent(this,MainActivity.class);
        PendingIntent pi=PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(this,"focusx").setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("FOCUSX session active").setContentText("Your selected distraction apps are paused.")
            .setContentIntent(pi).setOngoing(true).build();
        if(Build.VERSION.SDK_INT>=34)startForeground(9,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(9,n);
        handler.post(monitor);
    }
    private String currentPackage(){
        UsageStatsManager manager=(UsageStatsManager)getSystemService(USAGE_STATS_SERVICE); long now=System.currentTimeMillis();
        List<UsageStats> list=manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY,now-15000,now);
        if(list==null||list.isEmpty())return null; UsageStats latest=null;
        for(UsageStats u:list)if(latest==null||u.getLastTimeUsed()>latest.getLastTimeUsed())latest=u;
        return latest==null||now-latest.getLastTimeUsed()>10000?null:latest.getPackageName();
    }
    @Override public int onStartCommand(Intent i,int flags,int id){return START_NOT_STICKY;}
    @Override public void onDestroy(){handler.removeCallbacks(monitor);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).cancel(9);super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
