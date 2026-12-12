package com.bona.value;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.media.AudioManager;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView volumeValue, brightnessValue;
    private final android.os.Handler handler = new android.os.Handler();
    private final Runnable refresh = new Runnable() {
        @Override public void run() { updateValues(); handler.postDelayed(this, 1000); }
    };
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(12,14,22));
        getWindow().setNavigationBarColor(Color.rgb(12,14,22));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(28,48,28,28);
        root.setGravity(Gravity.CENTER_HORIZONTAL); root.setBackgroundColor(Color.rgb(12,14,22));
        TextView title = new TextView(this); title.setText("BONA VALUE"); title.setTextColor(Color.WHITE); title.setTextSize(27); title.setGravity(Gravity.CENTER); title.setTypeface(null,1);
        TextView sub = new TextView(this); sub.setText("LIVE DEVICE VALUES"); sub.setTextColor(Color.rgb(150,160,180)); sub.setTextSize(12); sub.setGravity(Gravity.CENTER);
        volumeValue = card(root, "🔊  VOLUME"); brightnessValue = card(root, "☀  BRIGHTNESS");
        root.addView(title, new LinearLayout.LayoutParams(-1,70)); root.addView(sub, new LinearLayout.LayoutParams(-1,40));
        // Move the cards below the heading while retaining their references.
        root.removeView(volumeValue.getParent() instanceof android.view.View ? (android.view.View) volumeValue.getParent() : null);
        setContentView(root);
        addCard(root, "🔊  VOLUME", volumeValue); addCard(root, "☀  BRIGHTNESS", brightnessValue);
        updateValues();
    }
    private TextView card(LinearLayout root, String label) {
        TextView v = new TextView(this); v.setText(label + "\n--%"); v.setTextColor(Color.WHITE); v.setTextSize(22); v.setPadding(24,24,24,24); v.setGravity(Gravity.CENTER_VERTICAL); v.setBackgroundColor(Color.rgb(32,38,52)); return v;
    }
    private void addCard(LinearLayout root, String label, TextView v) {
        v.setText(label + "\n--%"); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,150); p.setMargins(0,22,0,0); root.addView(v,p);
    }
    private void updateValues() {
        AudioManager audio = (AudioManager)getSystemService(Context.AUDIO_SERVICE);
        int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int current = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        int volume = max == 0 ? 0 : Math.round(current * 100f / max);
        int raw;
        try { raw = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS); } catch (Exception e) { raw = 128; }
        int brightness = Math.round(raw * 100f / 255f);
        if (volumeValue != null) volumeValue.setText("🔊  VOLUME\n" + volume + "%");
        if (brightnessValue != null) brightnessValue.setText("☀  BRIGHTNESS\n" + brightness + "%");
    }
    @Override protected void onResume() { super.onResume(); handler.post(refresh); }
    @Override protected void onPause() { super.onPause(); handler.removeCallbacks(refresh); }
}
