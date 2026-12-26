package com.focusx.app;

import android.app.Activity;
import android.app.AppOpsManager;
import android.app.NotificationChannel;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.ViewGroup;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    static final String PREFS="focusx_prefs", APPS="blocked_apps";
    static final int BG=Color.rgb(10,10,16), PANEL=Color.rgb(25,22,38), PURPLE=Color.rgb(151,103,255), MUTED=Color.rgb(177,171,194);
    private final Set<String> selected=new HashSet<>();
    private TextView permissionStatus, todayStats, historyView, goalStatus;
    private EditText customMinutes, dailyGoalInput;
    private int minutes=25;

    @Override public void onCreate(Bundle state){
        super.onCreate(state); getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel("focusx","FOCUSX sessions",android.app.NotificationManager.IMPORTANCE_LOW);getSystemService(android.app.NotificationManager.class).createNotificationChannel(c);}
        selected.addAll(getPrefs().getStringSet(APPS,new HashSet<>())); render();
    }
    @Override protected void onResume(){super.onResume();if(permissionStatus!=null){updateStats();permissionStatus.setText(hasUsageAccess()?"● Usage access is enabled":"○ Usage access is required");}}

    private void render(){
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);
        LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(22),dp(26),dp(22),dp(26));scroll.addView(page);
        page.addView(label("FOCUSX",30,Color.WHITE,true));page.addView(label("LESS SCROLL. MORE SOUL.",11,PURPLE,true));
        addTop(page,label("Take back your focus.",25,Color.WHITE,true),dp(26));
        page.addView(label("Choose distracting apps and start a focus session.",14,MUTED,false));

        LinearLayout stats=card();todayStats=label("TODAY: 0 MINUTES  •  0 SESSIONS",14,Color.WHITE,true);stats.addView(todayStats);
        goalStatus=label("Daily goal: 60 minutes",12,MUTED,false);stats.addView(goalStatus);addTop(page,stats,dp(18));

        LinearLayout permission=card();permissionStatus=label("",13,Color.rgb(100,220,160),true);permission.addView(permissionStatus);
        Button grant=button("Grant Usage Access");grant.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));permission.addView(grant);addTop(page,permission,dp(12));

        addTop(page,label("FOCUS DURATION",12,MUTED,true),dp(22));
        LinearLayout durations=new LinearLayout(this);durations.setOrientation(0);
        for(int m:new int[]{25,45,60}){Button b=button(m+" MIN");b.setTextSize(12);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(m==minutes?PURPLE:PANEL));b.setOnClickListener(v->{minutes=m;customMinutes.setText("");for(int i=0;i<durations.getChildCount();i++){Button x=(Button)durations.getChildAt(i);x.setBackgroundTintList(android.content.res.ColorStateList.valueOf(x==b?PURPLE:PANEL));}});LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(46),1);p.setMargins(0,0,dp(7),0);durations.addView(b,p);}
        page.addView(durations);
        customMinutes=new EditText(this);customMinutes.setSingleLine(true);customMinutes.setInputType(2);customMinutes.setTextColor(Color.WHITE);customMinutes.setHintTextColor(MUTED);customMinutes.setHint("Or enter custom minutes (1–180)");customMinutes.setPadding(dp(12),0,dp(12),0);customMinutes.setBackgroundColor(PANEL);addTop(page,customMinutes,dp(8));

        addTop(page,label("DAILY FOCUS GOAL",12,MUTED,true),dp(18));
        LinearLayout goalRow=new LinearLayout(this);goalRow.setOrientation(0);dailyGoalInput=new EditText(this);dailyGoalInput.setSingleLine(true);dailyGoalInput.setInputType(2);dailyGoalInput.setTextColor(Color.WHITE);dailyGoalInput.setHintTextColor(MUTED);dailyGoalInput.setHint("Minutes per day");dailyGoalInput.setText(String.valueOf(getPrefs().getInt("daily_goal",60)));dailyGoalInput.setPadding(dp(12),0,dp(12),0);dailyGoalInput.setBackgroundColor(PANEL);goalRow.addView(dailyGoalInput,new LinearLayout.LayoutParams(0,dp(46),1));Button saveGoal=button("SAVE GOAL");saveGoal.setOnClickListener(v->saveGoal());goalRow.addView(saveGoal);page.addView(goalRow);

        addTop(page,label("YOUR DISTRACTION LIST",12,MUTED,true),dp(22));page.addView(label("Select non-essential apps to interrupt during a session.",12,MUTED,false));
        LinearLayout list=card();addTop(page,list,dp(9));loadApps(list);
        Button start=button("START FOCUS SESSION");addTop(page,start,dp(22));start.setOnClickListener(v->startSession());
        Button stop=button("STOP FOCUS SESSION");stop.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PANEL));addTop(page,stop,dp(9));stop.setOnClickListener(v->{finishSession(this);stopService(new Intent(this,FocusMonitorService.class));updateStats();Toast.makeText(this,"Focus session stopped",Toast.LENGTH_SHORT).show();});

        addTop(page,label("RECENT SESSIONS",12,MUTED,true),dp(22));LinearLayout history=card();historyView=label("No sessions yet. Your completed sessions will appear here.",13,Color.WHITE,false);history.addView(historyView);addTop(page,history,dp(9));
        addTop(page,label("Runs locally on your phone. App interruption depends on Android permissions and background limits; it is not tamper-proof.",11,MUTED,false),dp(15));
        permissionStatus.setText(hasUsageAccess()?"● Usage access is enabled":"○ Usage access is required");updateStats();setContentView(scroll);
    }
    private void loadApps(LinearLayout list){
        PackageManager pm=getPackageManager();Intent q=new Intent(Intent.ACTION_MAIN);q.addCategory(Intent.CATEGORY_LAUNCHER);List<ApplicationInfo> apps=new ArrayList<>();
        for(android.content.pm.ResolveInfo r:pm.queryIntentActivities(q,0)){ApplicationInfo a=r.activityInfo.applicationInfo;if(!a.packageName.equals(getPackageName())&&!apps.contains(a))apps.add(a);}
        apps.sort(Comparator.comparing(a->pm.getApplicationLabel(a).toString().toLowerCase(Locale.ROOT)));
        for(ApplicationInfo a:apps){CheckBox cb=new CheckBox(this);cb.setText(pm.getApplicationLabel(a));cb.setTextColor(Color.WHITE);cb.setTextSize(15);cb.setButtonTintList(android.content.res.ColorStateList.valueOf(PURPLE));cb.setChecked(selected.contains(a.packageName));cb.setOnCheckedChangeListener((v,on)->{if(on)selected.add(a.packageName);else selected.remove(a.packageName);getPrefs().edit().putStringSet(APPS,new HashSet<>(selected)).apply();});list.addView(cb);}
        if(apps.isEmpty())list.addView(label("No launchable apps found.",14,MUTED,false));
    }
    private void startSession(){
        if(!hasUsageAccess()){Toast.makeText(this,"Please grant Usage Access first.",Toast.LENGTH_LONG).show();startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));return;}
        if(selected.isEmpty()){Toast.makeText(this,"Select at least one app first.",Toast.LENGTH_LONG).show();return;}
        String custom=customMinutes.getText().toString().trim();if(!custom.isEmpty()){try{minutes=Integer.parseInt(custom);}catch(Exception e){minutes=0;}if(minutes<1||minutes>180){Toast.makeText(this,"Enter a duration from 1 to 180 minutes.",Toast.LENGTH_LONG).show();return;}}
        long now=System.currentTimeMillis();getPrefs().edit().putStringSet(APPS,new HashSet<>(selected)).putLong("started_at",now).putLong("ends_at",now+minutes*60000L).apply();
        Intent service=new Intent(this,FocusMonitorService.class);if(Build.VERSION.SDK_INT>=26)startForegroundService(service);else startService(service);Toast.makeText(this,minutes+" minute focus session started",Toast.LENGTH_SHORT).show();
    }
    static void finishSession(Context c){
        android.content.SharedPreferences p=c.getSharedPreferences(PREFS,0);long start=p.getLong("started_at",0),end=p.getLong("ends_at",0);if(start==0||end==0)return;
        long now=System.currentTimeMillis();int mins=(int)Math.max(0,(Math.min(now,end)-start)/60000L);if(mins>0){String old=p.getString("session_history","");String entry=now+"|"+mins;String next=entry+(old.isEmpty()?"":"\n"+old);String[] lines=next.split("\n");StringBuilder keep=new StringBuilder();for(int i=0;i<Math.min(10,lines.length);i++){if(i>0)keep.append('\n');keep.append(lines[i]);}p.edit().putString("session_history",keep.toString()).apply();}
        p.edit().remove("started_at").remove("ends_at").apply();
    }
    private void saveGoal(){try{int g=Integer.parseInt(dailyGoalInput.getText().toString().trim());if(g<1||g>1440)throw new Exception();getPrefs().edit().putInt("daily_goal",g).apply();updateStats();Toast.makeText(this,"Daily goal saved",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"Enter a goal from 1 to 1440 minutes.",Toast.LENGTH_SHORT).show();}}
    private void updateStats(){if(todayStats==null)return;String h=getPrefs().getString("session_history","");int total=0,count=0;long dayStart=Calendar.getInstance().getTimeInMillis();Calendar cal=Calendar.getInstance();cal.set(Calendar.HOUR_OF_DAY,0);cal.set(Calendar.MINUTE,0);cal.set(Calendar.SECOND,0);cal.set(Calendar.MILLISECOND,0);dayStart=cal.getTimeInMillis();StringBuilder display=new StringBuilder();
        if(!h.isEmpty())for(String line:h.split("\n")){String[] a=line.split("\\|");if(a.length!=2)continue;try{long t=Long.parseLong(a[0]);int m=Integer.parseInt(a[1]);if(t>=dayStart){total+=m;count++;}if(display.length()<500){display.append(new SimpleDateFormat("dd MMM, h:mm a",Locale.getDefault()).format(new Date(t))).append("  •  ").append(m).append(" min\n");}}catch(Exception ignored){}}
        todayStats.setText("TODAY: "+total+" MINUTES  •  "+count+" SESSIONS");int goal=getPrefs().getInt("daily_goal",60);goalStatus.setText("Daily goal: "+goal+" min  •  "+Math.min(100,total*100/goal)+"% complete");historyView.setText(display.length()==0?"No sessions yet. Your completed sessions will appear here.":display.toString().trim());
    }
    private boolean hasUsageAccess(){AppOpsManager o=(AppOpsManager)getSystemService(Context.APP_OPS_SERVICE);return o.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),getPackageName())==AppOpsManager.MODE_ALLOWED;}
    private LinearLayout card(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(14),dp(10),dp(14),dp(10));l.setBackgroundColor(PANEL);return l;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setPadding(0,dp(3),0,dp(3));return t;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setTextSize(13);b.setAllCaps(false);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PURPLE));return b;}
    private void addTop(LinearLayout p,android.view.View c,int margin){LinearLayout.LayoutParams x=new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);x.topMargin=margin;p.addView(c,x);}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private android.content.SharedPreferences getPrefs(){return getSharedPreferences(PREFS,0);}
}
