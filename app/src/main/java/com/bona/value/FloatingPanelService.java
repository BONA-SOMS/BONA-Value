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
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(18), dp(22), dp(22));
        box.setBackground(rounded(Color.rgb(248, 249, 252), 30));

        // Top bar: title on the left, close button in the top-right corner.
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("Sound & volume");
        title.setTextColor(Color.rgb(25, 28, 34));
        title.setTextSize(21);
        title.setTypeface(null, 1);
        header.addView(title, new LinearLayout.LayoutParams(0, dp(48), 1));

        TextView close = new TextView(this);
        close.setText("×");
        close.setTextColor(Color.rgb(55, 60, 68));
        close.setTextSize(30);
        close.setGravity(Gravity.CENTER);
        close.setBackground(rounded(Color.rgb(232, 235, 241), 24));
        header.addView(close, new LinearLayout.LayoutParams(dp(42), dp(42)));
        close.setOnClickListener(v -> stopSelf());
        box.addView(header);

        TextView section = new TextView(this);
        section.setText("VOLUME");
        section.setTextColor(Color.rgb(105, 111, 122));
        section.setTextSize(15);
        section.setPadding(dp(2), dp(22), 0, dp(12));
        box.addView(section);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(18), dp(16), dp(20));
        card.setBackground(rounded(Color.WHITE, 24));

        LinearLayout labelRow = new LinearLayout(this);
        labelRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = new TextView(this);
        icon.setText("◖))");
        icon.setTextColor(Color.rgb(85, 91, 102));
        icon.setTextSize(19);
        labelRow.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(36)));

        TextView media = new TextView(this);
        media.setText("Music, videos & games");
        media.setTextColor(Color.rgb(35, 39, 46));
        media.setTextSize(17);
        labelRow.addView(media, new LinearLayout.LayoutParams(0, dp(36), 1));

        percent = new TextView(this);
        percent.setTextColor(Color.rgb(85, 91, 102));
        percent.setTextSize(14);
        labelRow.addView(percent);
        card.addView(labelRow);

        slider = new VolumeSlider(this);
        LinearLayout.LayoutParams sliderParams = new LinearLayout.LayoutParams(-1, dp(54));
        sliderParams.topMargin = dp(12);
        card.addView(slider, sliderParams);
        card.setOnClickListener(v -> updateVolume());
        box.addView(card);

        params = new WindowManager.LayoutParams(
                dp(340), WindowManager.LayoutParams.WRAP_CONTENT,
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

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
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
        VolumeSlider(Context context) { super(context); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float h = getHeight();
            float left = dp(2), right = getWidth() - dp(2);
            float cy = h / 2f, radius = dp(7);
            track.set(left, cy - radius, right, cy + radius);
            paint.setColor(Color.rgb(232, 234, 238));
            c.drawRoundRect(track, radius, radius, paint);

            int max = Math.max(1, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
            int current = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
            float fraction = current / (float) max;
            float end = left + (right - left) * fraction;
            track.set(left, cy - radius, Math.max(left, end), cy + radius);
            paint.setColor(Color.rgb(48, 119, 242));
            c.drawRoundRect(track, radius, radius, paint);

            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.FILL);
            c.drawCircle(end, cy, dp(13), paint);
            paint.setColor(Color.rgb(210, 214, 221));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            c.drawCircle(end, cy, dp(13), paint);
            paint.setStyle(Paint.Style.FILL);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE) {
                float fraction = Math.max(0f, Math.min(1f, e.getX() / Math.max(1f, getWidth())));
                int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(fraction * max), 0);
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
