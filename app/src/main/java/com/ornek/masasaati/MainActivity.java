package com.ornek.masasaati;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private TextView tvTime;
    private TextView tvDate;
    private LinearLayout colorBar;
    private Handler handler = new Handler();
    private SimpleDateFormat timeFormat;
    private SimpleDateFormat dateFormat;
    private SharedPreferences prefs;

    private final Runnable clockRunnable = new Runnable() {
        @Override
        public void run() {
            updateClock();
            long now = System.currentTimeMillis();
            long delay = 1000 - (now % 1000);
            handler.postDelayed(this, delay);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        setContentView(R.layout.activity_main);

        tvTime = (TextView) findViewById(R.id.tvTime);
        tvDate = (TextView) findViewById(R.id.tvDate);
        colorBar = (LinearLayout) findViewById(R.id.colorBar);
        RelativeLayout rootLayout = (RelativeLayout) findViewById(R.id.rootLayout);

        Locale trLocale = new Locale("tr", "TR");
        timeFormat = new SimpleDateFormat("HH:mm:ss", trLocale);
        dateFormat = new SimpleDateFormat("dd MMMM yyyy EEEE", trLocale);

        prefs = getSharedPreferences("SaatAyarlari", MODE_PRIVATE);
        int savedColor = prefs.getInt("yaziRengi", Color.WHITE);
        applyTextColor(savedColor);

        setupColorButton(R.id.btnWhite, "#FFFFFF");
        setupColorButton(R.id.btnGreen, "#00FF41");
        setupColorButton(R.id.btnCyan, "#00E5FF");
        setupColorButton(R.id.btnAmber, "#FFB300");
        setupColorButton(R.id.btnRed, "#FF1744");
        setupColorButton(R.id.btnPurple, "#D500F9");

        rootLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (colorBar.getVisibility() == View.VISIBLE) {
                    colorBar.setVisibility(View.GONE);
                } else {
                    colorBar.setVisibility(View.VISIBLE);
                }
                hideSystemUI();
            }
        });
    }

    private void setupColorButton(int buttonId, final String hexColor) {
        Button btn = (Button) findViewById(buttonId);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int color = Color.parseColor(hexColor);
                applyTextColor(color);
                prefs.edit().putInt("yaziRengi", color).apply();
            }
        });
    }

    private void applyTextColor(int color) {
        tvTime.setTextColor(color);
        tvDate.setTextColor(color);
    }

    private void updateClock() {
        Date now = new Date();
        tvTime.setText(timeFormat.format(now));
        tvDate.setText(dateFormat.format(now));
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUI();
        handler.post(clockRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockRunnable);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUI();
        }
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );
    }
}
