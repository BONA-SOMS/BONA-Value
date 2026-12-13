package com.bona.value;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

public class OverlayLauncherActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);

        // Never send the user to Settings automatically on every tile tap.
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this,
                    "BONA Value overlay permission is still off. Turn it on in Android Settings, then tap the tile again.",
                    Toast.LENGTH_LONG).show();
            finish();
            overridePendingTransition(0, 0);
            return;
        }

        try {
            startService(new Intent(this, FloatingPanelService.class));
        } catch (Exception e) {
            Toast.makeText(this, "Could not show BONA Volume. Please try again.",
                    Toast.LENGTH_LONG).show();
        }
        finish();
        overridePendingTransition(0, 0);
    }
}
