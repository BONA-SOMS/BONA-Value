package com.bona.value;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.content.Intent;
import android.media.AudioManager;
import android.provider.Settings;

public class ValueTileService extends TileService {
    @Override public void onStartListening() { super.onStartListening(); updateTile(); }
    @Override public void onClick() {
        super.onClick();
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivityAndCollapse(intent);
    }
    private void updateTile() {
        Tile tile = getQsTile(); if (tile == null) return;
        AudioManager audio = (AudioManager)getSystemService(AUDIO_SERVICE);
        int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int vol = max == 0 ? 0 : Math.round(audio.getStreamVolume(AudioManager.STREAM_MUSIC) * 100f / max);
        int raw;
        try { raw = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS); } catch (Exception e) { raw = 128; }
        int bright = Math.round(raw * 100f / 255f);
        tile.setLabel("BONA Value"); tile.setSubtitle("Vol " + vol + "% • Bright " + bright + "%");
        tile.setState(Tile.STATE_ACTIVE); tile.updateTile();
    }
}
