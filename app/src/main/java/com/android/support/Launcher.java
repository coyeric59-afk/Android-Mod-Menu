package com.android.support;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.Build;
import android.view.*;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.PixelFormat;
public class Launcher extends Service {
    WindowManager wm; TextView tv;
    @Override public IBinder onBind(Intent i){ return null; }
    @Override public void onCreate(){
        super.onCreate();
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        tv=new TextView(this);
        tv.setText("  MENU TES  ");
        tv.setTextColor(Color.WHITE);
        tv.setBackgroundColor(Color.RED);
        tv.setTextSize(20);
        int type = Build.VERSION.SDK_INT>=26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP|Gravity.LEFT;
        p.x=50; p.y=200;
        wm.addView(tv,p);
    }
    @Override public void onDestroy(){
        super.onDestroy();
        if(tv!=null) wm.removeView(tv);
    }
}
