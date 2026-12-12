package com.bona.value;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ValueTileService extends TileService {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView volumeValue;
    private TextView brightnessValue;
    private Dialog valuesDialog;

    private final Runnable refreshValues = new Runnable() {
        @Override
        public void run() {
            if (valuesDialog != null && valuesDialog.isShowing()) {
                updateValues();
                handler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();

        // The tile opens a compact Quick Settings dialog, not the app Activity.
        if (isLocked()) return;

        Dialog dialog = new Dialog(this);
        dialog.setContentView(createDialogContent());
        dialog.setCanceledOnTouchOutside(true);
        dialog.setOnDismissListener(d -> {
            handler.removeCallbacks(refreshValues);
            valuesDialog = null;
        });

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams params = window.getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            params.dimAmount = 0.35f;
            window.setAttributes(params);
        }

        valuesDialog = dialog;
        updateValues();
        showDialog(dialog);
        handler.post(refreshValues);
    }

    private View createDialogContent() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(22), dp(22), dp(22), dp(20));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(12, 16, 36));
        background.setCornerRadius(dp(24));
        root.setBackground(background);

        TextView title = new TextView(this);
        title.setText("BONA VALUE");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setTypeface(null, 1);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(44)));

        TextView subtitle = new TextView(this);
        subtitle.setText("LIVE DEVICE VALUES");
        subtitle.setTextColor(Color.rgb(205, 216, 239));
        subtitle.setTextSize(14);
        subtitle.setTypeface(null, 1);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(30));
        subtitleParams.bottomMargin = dp(12);
        root.addView(subtitle, subtitleParams);

        root.addView(createValueCard("🔊", "VOLUME", true));
        root.addView(createValueCard("☀️", "BRIGHTNESS", false));

        TextView hint = new TextView(this);
        hint.setText("Tap outside to close");
        hint.setTextColor(Color.rgb(145, 157, 184));
        hint.setTextSize(12);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(32));
        hintParams.topMargin = dp(8);
        root.addView(hint, hintParams);

        return root;
    }

    private View createValueCard(String icon, String label, boolean isVolume) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(14), dp(18), dp(14));

        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.rgb(29, 55, 99));
        cardBackground.setCornerRadius(dp(12));
        card.setBackground(cardBackground);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(27);
        row.addView(iconView, new LinearLayout.LayoutParams(dp(42), dp(38)));

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(Color.WHITE);
        labelView.setTextSize(22);
        labelView.setTypeface(null, 1);
        row.addView(labelView, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        card.addView(row);

        TextView valueView = new TextView(this);
        valueView.setText("--%");
        valueView.setTextColor(Color.WHITE);
        valueView.setTextSize(27);
        valueView.setTypeface(null, 1);
        LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(38));
        card.addView(valueView, valueParams);

        if (isVolume) {
            volumeValue = valueView;
        } else {
            brightnessValue = valueView;
        }

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(112));
        cardParams.bottomMargin = dp(14);
        card.setLayoutParams(cardParams);
        return card;
    }

    private void updateValues() {
        AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        if (audio == null) return;

        int maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int currentVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        int volume = maxVolume == 0 ? 0 :
                Math.round(currentVolume * 100f / maxVolume);

        int rawBrightness;
        try {
            rawBrightness = Settings.System.getInt(
                    getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
        } catch (Exception e) {
            rawBrightness = 128;
        }
        int brightness = Math.round(rawBrightness * 100f / 255f);

        if (volumeValue != null) volumeValue.setText(volume + "%");
        if (brightnessValue != null) brightnessValue.setText(brightness + "%");
        updateTileText(volume, brightness);
    }

    private void updateTile() {
        AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        if (audio == null) return;

        int maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int currentVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        int volume = maxVolume == 0 ? 0 :
                Math.round(currentVolume * 100f / maxVolume);

        int rawBrightness;
        try {
            rawBrightness = Settings.System.getInt(
                    getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
        } catch (Exception e) {
            rawBrightness = 128;
        }
        int brightness = Math.round(rawBrightness * 100f / 255f);
        updateTileText(volume, brightness);
    }

    private void updateTileText(int volume, int brightness) {
        Tile tile = getQsTile();
        if (tile == null) return;

        tile.setLabel("BONA Value");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle("Vol " + volume + "% • Bright " + brightness + "%");
        }
        tile.setState(Tile.STATE_ACTIVE);
        tile.updateTile();
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
