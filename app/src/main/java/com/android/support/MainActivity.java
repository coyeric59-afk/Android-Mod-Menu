package com.android.support;
import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ScrollView;
import java.io.StringWriter;
import java.io.PrintWriter;
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle s){
        super.onCreate(s);
        TextView tv=new TextView(this);
        try{
            System.loadLibrary("MyLibName");
            tv.setText("LIB KELOAD AMAN MET");
        }catch(Throwable e){
            StringWriter sw=new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            tv.setText("LIB GAGAL:\n\n"+sw.toString());
        }
        tv.setTextSize(14);
        ScrollView sv=new ScrollView(this);
        sv.addView(tv);
        setContentView(sv);
    }
}
