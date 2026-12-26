package com.focusx.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class BlockActivity extends Activity {
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);getWindow().setStatusBarColor(Color.rgb(10,10,16));getWindow().setNavigationBarColor(Color.rgb(10,10,16));
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setGravity(Gravity.CENTER);root.setPadding(30,30,30,30);root.setBackgroundColor(Color.rgb(10,10,16));
        TextView logo=new TextView(this);logo.setText("FOCUSX");logo.setTextSize(30);logo.setTextColor(Color.rgb(151,103,255));logo.setTypeface(null,Typeface.BOLD);logo.setGravity(Gravity.CENTER);root.addView(logo);
        TextView title=new TextView(this);title.setText("Not right now.");title.setTextSize(27);title.setTextColor(Color.WHITE);title.setTypeface(null,Typeface.BOLD);title.setGravity(Gravity.CENTER);title.setPadding(0,25,0,8);root.addView(title);
        TextView msg=new TextView(this);msg.setText("You chose to pause this app during your focus session. Take a breath and return to what matters.");msg.setTextSize(16);msg.setTextColor(Color.rgb(177,171,194));msg.setGravity(Gravity.CENTER);root.addView(msg);
        Button home=new Button(this);home.setText("BACK TO HOME");home.setTextColor(Color.WHITE);home.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(100,65,170)));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=30;root.addView(home,p);
        home.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_HOME);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);finish();});
        Button stop=new Button(this);stop.setText("END FOCUS SESSION");stop.setTextColor(Color.WHITE);stop.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(35,32,48)));
        LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(-1,-2);q.topMargin=10;root.addView(stop,q);
        stop.setOnClickListener(v->{MainActivity.finishSession(this);stopService(new Intent(this,FocusMonitorService.class));finish();});
        setContentView(root);
    }
}
