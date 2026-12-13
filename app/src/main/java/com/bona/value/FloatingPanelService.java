package com.bona.value;

import android.app.Service;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

public class FloatingPanelService extends Service {
    private WindowManager wm;
    private View panel;
    private WindowManager.LayoutParams params;
    private AudioManager audio;

    private final int[] streams = {
        AudioManager.STREAM_RING,
        AudioManager.STREAM_NOTIFICATION,
        AudioManager.STREAM_ALARM,
        AudioManager.STREAM_MUSIC,
        AudioManager.STREAM_VOICE_CALL
    };
    private final String[] labels = {
        "Ringtone", "Notifications", "Alarms",
        "Music, videos & games", "Calls"
    };
    private final String[] icons = { "▯", "▯", "◷", "◖))", "☎" };

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        audio = (AudioManager) getSystemService(AUDIO_SERVICE);
    }

    @Override public int onStartCommand(android.content.Intent intent, int flags, int startId) {
        if (panel == null) showPanel();
        return START_NOT_STICKY;
    }

    private void showPanel() {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(dp(16), dp(12), dp(16), dp(12));
        outer.setBackgroundColor(Color.TRANSPARENT);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(14), dp(20), dp(18));
        card.setBackground(rounded(Color.WHITE, 28));
        outer.addView(card, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("Sound & haptics");
        title.setTextColor(Color.rgb(24, 27, 32));
        title.setTextSize(21);
        title.setTypeface(null, 1);
        header.addView(title, new LinearLayout.LayoutParams(0, dp(48), 1));

        TextView close = new TextView(this);
        close.setText("×");
        close.setTextColor(Color.rgb(45, 49, 56));
        close.setTextSize(30);
        close.setGravity(Gravity.CENTER);
        close.setBackground(rounded(Color.rgb(239, 241, 245), 24));
        header.addView(close, new LinearLayout.LayoutParams(dp(44), dp(44)));
        close.setOnClickListener(v -> stopSelf());
        card.addView(header);

        TextView heading = new TextView(this);
        heading.setText("VOLUME");
        heading.setTextColor(Color.rgb(100, 105, 114));
        heading.setTextSize(15);
        heading.setPadding(dp(2), dp(12), 0, dp(4));
        card.addView(heading);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(dp(2), dp(4), dp(2), dp(4));

        for (int i = 0; i < streams.length; i++) {
            final int stream = streams[i];
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, dp(3), 0, dp(5));

            LinearLayout labelRow = new LinearLayout(this);
            labelRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView icon = new TextView(this);
            icon.setText(icons[i]);
            icon.setTextColor(Color.rgb(90, 95, 104));
            icon.setTextSize(19);
            icon.setGravity(Gravity.CENTER_VERTICAL);
            labelRow.addView(icon, new LinearLayout.LayoutParams(dp(34), dp(32)));

            TextView name = new TextView(this);
            name.setText(labels[i]);
            name.setTextColor(Color.rgb(28, 31, 37));
            name.setTextSize(16);
            labelRow.addView(name, new LinearLayout.LayoutParams(0, dp(32), 1));
            row.addView(labelRow);

            SeekBar seek = new SeekBar(this);
            seek.setMax(Math.max(1, audio.getStreamMaxVolume(stream)));
            seek.setProgress(audio.getStreamVolume(stream));
            seek.setContentDescription(labels[i] + " volume");
            seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                    if (fromUser) {
                        try { audio.setStreamVolume(stream, value, 0); }
                        catch (SecurityException ignored) {}
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar bar) {}
                @Override public void onStopTrackingTouch(SeekBar bar) {}
            });
            LinearLayout.LayoutParams seekParams = new LinearLayout.LayoutParams(-1, dp(36));
            seekParams.topMargin = dp(0);
            row.addView(seek, seekParams);
            rows.addView(row);
        }
        scroll.addView(rows);
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        int availableScrollHeight = Math.max(dp(170), Math.min(dp(390), (int)(screenHeight * 0.62f) - dp(125)));
        card.addView(scroll, new LinearLayout.LayoutParams(-1, availableScrollHeight));

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int panelWidth = Math.min(dp(340), screenWidth - dp(24));
        int panelHeight = Math.min(dp(500), Math.max(dp(300),
                getResources().getDisplayMetrics().heightPixels - dp(80)));
        params = new WindowManager.LayoutParams(
                panelWidth,
                panelHeight,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                android.graphics.PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = dp(24);

        header.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float downX, downY;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = params.x; startY = params.y;
                    downX = e.getRawX(); downY = e.getRawY();
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = startX + (int)(e.getRawX() - downX);
                    params.y = Math.max(0, startY + (int)(e.getRawY() - downY));
                    try { wm.updateViewLayout(panel, params); } catch (Exception ignored) {}
                    return true;
                }
                return e.getAction() == MotionEvent.ACTION_UP;
            }
        });

        panel = outer;
        wm.addView(panel, params);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override public void onDestroy() {
        if (panel != null) {
            try { wm.removeView(panel); } catch (Exception ignored) {}
            panel = null;
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(android.content.Intent intent) { return null; }
}
