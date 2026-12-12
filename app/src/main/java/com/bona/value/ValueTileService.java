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

        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this,
                    "Enable Display over other apps for BONA Value first",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Collapse Quick Settings and launch only a transparent trampoline.
        // The trampoline starts the overlay service and immediately finishes.
        Intent intent = new Intent(this, OverlayLauncherActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivityAndCollapse(intent);
    }
}
