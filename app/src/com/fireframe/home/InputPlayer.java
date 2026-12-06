package com.fireframe.home;

import android.app.Activity;
import android.content.Intent;
import android.media.tv.TvContract;
import android.media.tv.TvView;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Toast;

// Shows a TV input (an HDMI port) full screen, for the input tiles on the dock (see HomeScreen.INPUTS).
// Fire OS sends the standard "open this input" intent to Amazon's Live TV, and Amazon's own input
// player only takes Amazon's apps, so FireFrame plays the input itself. Back or Home leaves it.
public class InputPlayer extends Activity {
    static final String EXTRA_INPUT = "input";
    TvView tv;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        tv = new TvView(this);
        tv.setCallback(new TvView.TvInputCallback() {
            @Override
            public void onConnectionFailed(String inputId) { fail(); }

            @Override
            public void onDisconnected(String inputId) { fail(); }
        });
        setContentView(tv);
        tune(getIntent());
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        tune(i);
    }

    void tune(Intent i) {
        String id = i.getStringExtra(EXTRA_INPUT);
        if (id == null) { finish(); return; }
        tv.tune(id, TvContract.buildChannelUriForPassthroughInput(id));
    }

    void fail() {
        Toast.makeText(this, L.t("Couldn't open that input"), Toast.LENGTH_SHORT).show();
        finish();
    }

    // Leaving (Home, another app) lets go of the input, so the next tile press starts clean.
    @Override
    protected void onStop() {
        super.onStop();
        tv.reset();
        finish();
    }
}
