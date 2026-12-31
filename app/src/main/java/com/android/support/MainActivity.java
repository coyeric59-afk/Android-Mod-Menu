package com.android.support;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.view.Gravity;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        tv.setText("TES BUKA\n\nKalo tulisan ini muncul, APK dasar aman met");
        tv.setTextSize(22);
        tv.setGravity(Gravity.CENTER);
        setContentView(tv);
    }
}
