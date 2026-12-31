package com.android.support;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.Build;
import android.view.*;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.PixelFormat;
import java.io.*;
public class Launcher extends Service {
    WindowManager wm; TextView tv;
    @Override public IBinder onBind(Intent i){ return null; }
    void tampil(String teks,int warna){
        tv=new TextView(this);
        tv.setText(teks);
        tv.setTextColor(Color.WHITE);
        tv.setBackgroundColor(warna);
        tv.setTextSize(13);
        int type = Build.VERSION.SDK_INT>=26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP|Gravity.LEFT;
        p.x=10; p.y=100;
        wm.addView(tv,p);
    }
    @Override public void onCreate(){
        super.onCreate();
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        try{
            Menu menu=new Menu(this);
            menu.ShowMenu();
            tampil("MENU ASLI JALAN MET", Color.rgb(0,130,0));
        }catch(Throwable e){
            StringWriter sw=new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            tampil("ERROR MENU:\n"+sw.toString(), Color.RED);
        }
    }
    @Override public void onDestroy(){
        super.onDestroy();
        if(tv!=null) try{ wm.removeView(tv); }catch(Exception e){}
    }
}
