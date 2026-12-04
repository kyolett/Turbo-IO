package com.turboio.addon;

import android.content.Context;
import android.media.AudioManager;
import android.os.*;

/** Crown -> media volume. The firmware forwards a crown detent (business-15, "turbo_vol_v1")
 * only while the glasses are on the home screen; here we raise/lower the phone's media volume,
 * but only when music is actually playing, so a stray turn elsewhere does nothing. */
final class VolumeControl {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static AudioManager audio;
    private static boolean started;

    static void init(Context c){
        if(started) return;
        audio = (AudioManager) c.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
        NativeTransfer.receive(VolumeControl::onMessage);
        started = true;
    }

    private static void onMessage(String peer, byte[] bytes){
        byte[] d = CustomEnvelope.decode(bytes, "turbo_vol_v1", 1);
        if(d == null) return;                 // not a volume message
        final boolean up = d[0] != 0;         // 01 = up, 00 = down
        MAIN.post(() -> {
            if(audio == null || !audio.isMusicActive()) return;   // only while music plays
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                up ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER,
                AudioManager.FLAG_SHOW_UI);
        });
    }
}
