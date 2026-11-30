package com.rrweather;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 30, 24, 24);
        root.setBackgroundColor(Color.rgb(12, 18, 30));

        TextView brand = new TextView(this);
        brand.setText("R&K");
        brand.setTextColor(Color.WHITE);
        brand.setTextSize(25);
        brand.setGravity(Gravity.START);

        TextView heading = new TextView(this);
        heading.setText("Weather");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(32);
        heading.setPadding(0, 60, 0, 20);

        TextView message = new TextView(this);
        message.setText("Welcome to R&K Weather");
        message.setTextColor(Color.LTGRAY);
        message.setTextSize(18);

        root.addView(brand);
        root.addView(heading);
        root.addView(message);

        setContentView(root);
    }
}
