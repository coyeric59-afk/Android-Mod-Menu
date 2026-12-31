package com.android.support;
import android.app.Service;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import java.lang.reflect.*;
import java.io.*;
public class Launcher extends Service {
    WindowManager wm;
    LinearLayout panel;
    Button ikon;
    WindowManager.LayoutParams pIkon, pPanel;
    boolean panelTampil=false;
    @Override public IBinder onBind(Intent i){ return null; }
    Object buatObjek(Class<?> c) throws Exception{
        Class<?> u=Class.forName("sun.misc.Unsafe");
        Field f=u.getDeclaredField("theUnsafe"); f.setAccessible(true);
        return u.getMethod("allocateInstance",Class.class).invoke(f.get(null),c);
    }
    String[] daftarFitur(){
        try{
            Object m=buatObjek(Menu.class);
            Method meth=Menu.class.getDeclaredMethod("GetFeatureList");
            meth.setAccessible(true);
            return (String[])meth.invoke(m);
        }catch(Throwable e){ return new String[]{"Category_Gagal baca fitur: "+e}; }
    }
    void kirim(final int num, final String nama, final int nilai, final boolean bool, final String str){
        try{
            Method meth=Preferences.class.getDeclaredMethod("Changes",Context.class,int.class,String.class,int.class,long.class,boolean.class,String.class);
            meth.setAccessible(true);
            Object target=Modifier.isStatic(meth.getModifiers())?null:buatObjek(Preferences.class);
            meth.invoke(target,this,num,nama,nilai,0L,bool,str);
        }catch(Throwable e){ Toast.makeText(this,"Changes error: "+e,Toast.LENGTH_LONG).show(); }
    }
    int tipeOverlay(){ return Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE; }
    @Override public void onCreate(){
        super.onCreate();
        try{ System.loadLibrary("MyLibName"); }catch(Throwable e){}
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.argb(235,25,25,35));
        panel.setPadding(24,24,24,24);
        TextView judul=new TextView(this);
        judul.setText("BUFF EFEK");
        judul.setTextColor(Color.WHITE); judul.setTextSize(20);
        panel.addView(judul);
        ScrollView sv=new ScrollView(this);
        LinearLayout isi=new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        sv.addView(isi);
        panel.addView(sv);
        String[] fitur=daftarFitur();
        int nomor=0;
        for(int idx=0;idx<fitur.length;idx++){
            String f=fitur[idx];
            if(f==null) continue;
            String sisa=f;
            int us=f.indexOf('_');
            if(us>0){
                try{ Integer.parseInt(f.substring(0,us)); sisa=f.substring(us+1); }catch(Exception e){}
            }
            int num=sisa.startsWith("Category_")?-1:nomor++;
            final int fnum=num;
            if(sisa.startsWith("Category_")){
                TextView t=new TextView(this);
                t.setText(sisa.substring(9)); t.setTextColor(Color.YELLOW); t.setTextSize(17);
                isi.addView(t);
            }else if(sisa.startsWith("Toggle_")){
                final String nama=sisa.substring(7);
                final CheckBox cb=new CheckBox(this);
                cb.setText(nama); cb.setTextColor(Color.WHITE); cb.setTextSize(16);
                cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){
                    public void onCheckedChanged(CompoundButton b,boolean cek){ kirim(fnum,nama,0,cek,null); }
                });
                isi.addView(cb);
            }else if(sisa.startsWith("SeekBar_")){
                String[] bag=sisa.substring(8).split("_");
                final String nama=bag[0];
                int min=0,max=100;
                try{ if(bag.length>=3){ min=Integer.parseInt(bag[1]); max=Integer.parseInt(bag[2]); } }catch(Exception e){}
                final int fmin=min;
                final TextView t=new TextView(this);
                t.setText(nama+": "+min); t.setTextColor(Color.WHITE); t.setTextSize(16);
                isi.addView(t);
                SeekBar sb=new SeekBar(this);
                sb.setMax(max-min);
                sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                    public void onProgressChanged(SeekBar s,int prog,boolean dariUser){
                        int nilai=fmin+prog;
                        t.setText(nama+": "+nilai);
                        if(dariUser) kirim(fnum,nama,nilai,false,null);
                    }
                    public void onStartTrackingTouch(SeekBar s){}
                    public void onStopTrackingTouch(SeekBar s){}
                });
                isi.addView(sb);
            }else if(sisa.startsWith("Spinner_")){
                String rest=sisa.substring(8);
                int us2=rest.indexOf('_');
                final String nama=us2>=0?rest.substring(0,us2):rest;
                String daftar=us2>=0?rest.substring(us2+1):"";
                final String[] item=daftar.contains(",")?daftar.split(","):daftar.split("_");
                TextView t=new TextView(this);
                t.setText(nama); t.setTextColor(Color.WHITE); t.setTextSize(16);
                isi.addView(t);
                Spinner sp=new Spinner(this);
                ArrayAdapter<String> ad=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,item);
                sp.setAdapter(ad);
                sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
                    public void onItemSelected(AdapterView<?> parent,View v,int pos,long id){
                        kirim(fnum,nama,pos,false,item[pos]);
                    }
                    public void onNothingSelected(AdapterView<?> parent){}
                });
                isi.addView(sp);
            }else if(sisa.startsWith("Input_")){
                final String nama=sisa.substring(6);
                TextView t=new TextView(this); t.setText(nama); t.setTextColor(Color.WHITE); t.setTextSize(16); isi.addView(t);
                final EditText et=new EditText(this); et.setText("10181"); et.setTextColor(Color.WHITE);
                et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER); isi.addView(et);
                Button b=new Button(this); b.setText("SET "+nama);
                b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    kirim(fnum,nama,0,true,et.getText().toString());
                    Toast.makeText(Launcher.this,nama+": "+et.getText().toString(),Toast.LENGTH_SHORT).show();
                }});
                isi.addView(b);
            }else if(sisa.startsWith("Button_")){
                final String nama=sisa.substring(7);
                Button b=new Button(this); b.setText(nama);
                b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ kirim(fnum,nama,0,true,null); }});
                isi.addView(b);
            }else{
                TextView t=new TextView(this);
                t.setText(f); t.setTextColor(Color.LTGRAY); t.setTextSize(14);
                isi.addView(t);
            }
        }
        Button tutup=new Button(this); tutup.setText("TUTUP MENU");
        tutup.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ sembunyiPanel(); }});
        panel.addView(tutup);
        pPanel=new WindowManager.LayoutParams(750,1000,tipeOverlay(),0,PixelFormat.TRANSLUCENT);
        pPanel.gravity=Gravity.TOP|Gravity.LEFT; pPanel.x=10; pPanel.y=120;
        ikon=new Button(this); ikon.setText("MOD");
        ikon.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            if(panelTampil) sembunyiPanel(); else tampilPanel();
        }});
        pIkon=new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,tipeOverlay(),0,PixelFormat.TRANSLUCENT);
        pIkon.gravity=Gravity.TOP|Gravity.LEFT; pIkon.x=10; pIkon.y=120;
        wm.addView(ikon,pIkon);
    }
    void tampilPanel(){ if(!panelTampil){ wm.addView(panel,pPanel); panelTampil=true; } }
    void sembunyiPanel(){ if(panelTampil){ try{wm.removeView(panel);}catch(Exception e){} panelTampil=false; } }
    @Override public void onDestroy(){
        super.onDestroy();
        sembunyiPanel();
        if(ikon!=null) try{wm.removeView(ikon);}catch(Exception e){}
    }
}
