package com.bona.value;

import android.app.Service;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FloatingPanelService extends Service {
    private WindowManager windowManager;
    private View panel;
    private WindowManager.LayoutParams params;
    private AudioManager audio;
    private TextView percent;
    private VolumeSlider slider;

    @Override public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        audio = (AudioManager) getSystemService(AUDIO_SERVICE);
    }

    @Override public int onStartCommand(android.content.Intent intent, int flags, int startId) {
        if (panel == null) showPanel();
        return START_NOT_STICKY;
    }

    private void showPanel() {
        int width = dp(232);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(18), dp(14), dp(18), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(47, 49, 50));
        bg.setCornerRadius(dp(32));
        box.setBackground(bg);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER);
        TextView title = new TextView(this);
        title.setText("BONA Volume");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, 1);
        header.addView(title);
        box.addView(header, new LinearLayout.LayoutParams(-1, dp(46)));

        percent = new TextView(this);
        percent.setTextColor(Color.WHITE);
        percent.setTextSize(18);
        percent.setGravity(Gravity.CENTER);
        box.addView(percent, new LinearLayout.LayoutParams(-1, dp(30)));

        slider = new VolumeSlider(this);
        box.addView(slider, new LinearLayout.LayoutParams(dp(82), dp(178)));

        TextView media = new TextView(this);
        media.setText("Media");
        media.setTextColor(Color.WHITE);
        media.setTextSize(15);
        media.setGravity(Gravity.CENTER);
        box.addView(media, new LinearLayout.LayoutParams(-1, dp(34)));

        TextView close = new TextView(this);
        close.setText("×");
        close.setTextColor(Color.rgb(210, 210, 210));
        close.setTextSize(22);
        close.setGravity(Gravity.CENTER);
        box.addView(close, new LinearLayout.LayoutParams(-1, dp(28)));
        close.setOnClickListener(v -> stopSelf());

        params = new WindowManager.LayoutParams(
                width, WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                android.graphics.PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.x = 0;
        params.y = dp(110);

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
                    params.y = startY + (int)(e.getRawY() - downY);
                    windowManager.updateViewLayout(panel, params);
                    return true;
                }
                return e.getAction() == MotionEvent.ACTION_UP;
            }
        });

        panel = box;
        windowManager.addView(panel, params);
        updateVolume();
    }

    private void updateVolume() {
        int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int value = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        int pct = max == 0 ? 0 : Math.round(value * 100f / max);
        if (percent != null) percent.setText(pct + "%");
        if (slider != null) slider.invalidate();
    }

    private class VolumeSlider extends View {
        private final Paint paint = new Paint(3);
        private final RectF track = new RectF();
        private float downY;
        VolumeSlider(Context context) { super(context); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w = getWidth(), h = getHeight();
            float left = w * .25f, right = w * .75f;
            float top = dp(4), bottom = h - dp(4);
            track.set(left, top, right, bottom);
            paint.setColor(Color.rgb(22, 23, 24));
            c.drawRoundRect(track, dp(40), dp(40), paint);
            int max = Math.max(1, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
            int current = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
            float fraction = current / (float) max;
            float fillTop = bottom - (bottom - top) * fraction;
            paint.setColor(Color.rgb(211, 196, 151));
            RectF fill = new RectF(left, fillTop, right, bottom);
            c.drawRoundRect(fill, dp(40), dp(40), paint);
            paint.setColor(Color.WHITE);
            c.drawCircle(w / 2f, fillTop, dp(7), paint);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE) {
                float top = dp(4), bottom = getHeight() - dp(4);
                float fraction = 1f - Math.max(0f, Math.min(1f, (e.getY() - top) / (bottom - top)));
                int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                int value = Math.round(fraction * max);
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, value, 0);
                updateVolume();
                return true;
            }
            return true;
        }
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override public void onDestroy() {
        if (panel != null) {
            try { windowManager.removeView(panel); } catch (Exception ignored) {}
            panel = null;
        }
        super.onDestroy();
    }
    @Override public IBinder onBind(android.content.Intent intent) { return null; }
}