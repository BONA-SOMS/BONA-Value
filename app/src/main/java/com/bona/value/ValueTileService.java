package com.bona.value;

import android.content.Intent;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

public class ValueTileService extends TileService {
    @Override public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile != null) {
            tile.setLabel("BONA Volume");
            tile.setState(Tile.STATE_ACTIVE);
            tile.updateTile();
        }
    }

    @Override public void onClick() {
        super.onClick();

        // Do not launch MainActivity or any launcher activity.
        // The Quick Settings tile starts the floating panel directly.
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this,
                    "Enable Display over other apps for BONA Value first",
                    Toast.LENGTH_LONG).show();
            return;
        }

        try {
            startService(new Intent(this, FloatingPanelService.class));
        } catch (Exception e) {
            Toast.makeText(this, "Could not open BONA Volume panel",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
