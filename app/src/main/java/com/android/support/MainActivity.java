package com.android.support;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.view.View;
import java.lang.reflect.*;
import java.io.*;
public class MainActivity extends Activity {
    TextView tv;
    Object menuObj;
    String[] methods={"Icon","IconWebViewData","getFeatureList","SettingsList","IsGameLibLoaded"};
    @Override protected void onCreate(Bundle s){
        super.onCreate(s);
        try{ System.loadLibrary("MyLibName"); }catch(Throwable e){}
        LinearLayout ll=new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        tv=new TextView(this);
        tv.setText("Pencet tombol satu-satu dari atas met");
        tv.setTextSize(15);
        ScrollView sv=new ScrollView(this);
        sv.addView(tv);
        for(final String nama: methods){
            Button b=new Button(this);
            b.setText("TES "+nama);
            b.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){ tes(nama); }
            });
            ll.addView(b);
        }
        ll.addView(sv);
        setContentView(ll);
    }
    Object buatMenu() throws Exception{
        if(menuObj!=null) return menuObj;
        Class<?> unsafeClass=Class.forName("sun.misc.Unsafe");
        Field f=unsafeClass.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        Object unsafe=f.get(null);
        Method alloc=unsafeClass.getMethod("allocateInstance", Class.class);
        menuObj=alloc.invoke(unsafe, Menu.class);
        return menuObj;
    }
    void tes(String nama){
        try{
            Object m=buatMenu();
            Method meth=Menu.class.getDeclaredMethod(nama);
            meth.setAccessible(true);
            Object hasil=meth.invoke(m);
            String teks;
            if(hasil instanceof String[]){
                String[] arr=(String[])hasil;
                teks=nama+" OK, isi "+arr.length+":\n";
                for(String x:arr) teks+=x+"\n";
            }else{
                teks=nama+" OK: "+String.valueOf(hasil);
                if(teks.length()>500) teks=teks.substring(0,500)+"...";
            }
            tv.setText(teks);
        }catch(Throwable e){
            Throwable sebab=e;
            if(e instanceof InvocationTargetException && ((InvocationTargetException)e).getCause()!=null)
                sebab=((InvocationTargetException)e).getCause();
            StringWriter sw=new StringWriter();
            sebab.printStackTrace(new PrintWriter(sw));
            tv.setText(nama+" ERROR:\n"+sw.toString());
        }
    }
}
