package com.turboio.addon;

import android.content.Context;
import android.media.AudioManager;
import android.os.*;

/** Crown -> media volume. The firmware forwards a crown detent (business-15, "turbo_vol_v1")
 * only while the glasses are on the home screen; here we raise/lower the phone's media volume,
 * but only when music is actually playing, so a stray turn elsewhere does nothing. */
final class VolumeControl {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /* Sensitivity: one volume step per DETENTS_PER_STEP crown detents. Higher = less
     * sensitive. The firmware forwards every detent; the throttling lives here so it's
     * easy to tune. */
    private static final int DETENTS_PER_STEP = 4;
    private static AudioManager audio;
    private static boolean started;
    private static int accum;                 // signed detent accumulator
    private static long lastMs;

    static void init(Context c){
        if(started) return;
        audio = (AudioManager) c.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
        NativeTransfer.receive(VolumeControl::onMessage);
        started = true;
    }

    private static void onMessage(String peer, byte[] bytes){
        byte[] d = CustomEnvelope.decode(bytes, "turbo_vol_v1", 1);
        if(d == null) return;                 // not a volume message
        final int dir = (d[0] != 0) ? 1 : -1; // 01 = up, 00 = down
        MAIN.post(() -> {
            if(audio == null || !audio.isMusicActive()) return;   // only while music plays
            long now = SystemClock.uptimeMillis();
            if(now - lastMs > 1200) accum = 0; // reset if the user paused turning
            lastMs = now;
            accum += dir;
            if(accum <= -DETENTS_PER_STEP || accum >= DETENTS_PER_STEP){
                int step = accum >= DETENTS_PER_STEP ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER;
                accum = 0;
                audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, step, AudioManager.FLAG_SHOW_UI);
            }
        });
    }
}
