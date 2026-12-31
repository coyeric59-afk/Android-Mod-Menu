package com.android.support;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.view.View;
import android.content.Intent;
import android.provider.Settings;
import android.net.Uri;
public class MainActivity extends Activity {
    TextView tv;
    @Override protected void onCreate(Bundle s){
        super.onCreate(s);
        try{ System.loadLibrary("MyLibName"); }catch(Throwable e){}
        LinearLayout ll=new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        tv=new TextView(this); tv.setTextSize(18);
        ll.addView(tv);
        Button b1=new Button(this); b1.setText("1. MINTA IZIN OVERLAY");
        b1.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())));
        }});
        ll.addView(b1);
        Button b2=new Button(this); b2.setText("2. JALANKAN MENU");
        b2.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            Intent si=new Intent(); si.setClassName(getPackageName(),"com.android.support.Launcher");
            startService(si);
            tv.setText("Menu jalan, pencet tombol MOD di kiri atas");
        }});
        ll.addView(b2);
        setContentView(ll);
    }
    @Override protected void onResume(){ super.onResume(); if(tv!=null) tv.setText("Izin overlay: "+Settings.canDrawOverlays(this)); }
}
