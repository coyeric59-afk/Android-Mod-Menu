package com.android.support;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import java.lang.reflect.*;
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle s){
        super.onCreate(s);
        try{ System.loadLibrary("MyLibName"); }catch(Throwable e){}
        TextView tv=new TextView(this);
        tv.setTextSize(13);
        StringBuilder sb=new StringBuilder();
        String[] kelas={"com.android.support.Menu","com.android.support.Preferences","com.android.support.Launcher","com.android.support.MainActivity"};
        for(String kn:kelas){
            sb.append("== ").append(kn).append(" ==\n");
            try{
                Class<?> c=Class.forName(kn);
                for(Method m:c.getDeclaredMethods()){
                    if(Modifier.isNative(m.getModifiers())){
                        sb.append(m.getName()).append("(");
                        Class<?>[] p=m.getParameterTypes();
                        for(int i=0;i<p.length;i++){ if(i>0)sb.append(","); sb.append(p[i].getSimpleName()); }
                        sb.append(") -> ").append(m.getReturnType().getSimpleName()).append("\n");
                    }
                }
            }catch(Throwable e){ sb.append("ERR ").append(e).append("\n"); }
        }
        tv.setText(sb.toString());
        ScrollView sv=new ScrollView(this);
        sv.addView(tv);
        setContentView(sv);
    }
}
