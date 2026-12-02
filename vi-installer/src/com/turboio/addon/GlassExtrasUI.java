package com.turboio.addon;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.*;

/** "Glasses extras" screen: toggle now-playing text onto the stock subtitle overlay, plus a link
 * to the firmware installer. Text only; the real album-art widget would need a firmware patch. */
final class GlassExtrasUI {
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private GlassExtrasUI(){}

    static void show(Activity a){
        NowPlaying.init(a);
        EditorialUI.Screen s=new EditorialUI.Screen(a,"Glasses extras");

        s.body.addView(EditorialUI.text(a,
            "Show the song and artist from Spotify, YouTube Music or any player on the glasses, using the "+
            "subtitle overlay your firmware already has. Text only — album art would need a firmware patch. "+
            "While this is on it uses the subtitle overlay, so turn it off to use live captions.",
            15,EditorialUI.INK));

        LinearLayout card=EditorialUI.card(a,s.body);
        TextView statusView=EditorialUI.text(a,"",14,EditorialUI.MUTED);
        card.addView(statusView);

        Runnable refresh=()->MAIN.post(()->statusView.setText(
            "Now playing: "+NowPlaying.status()+"\nGlasses: "+GlassCaption.status()));
        NowPlaying.changed=refresh;refresh.run();

        EditorialUI.toggle(a,card,"Show now playing on glasses",NowPlaying.enabled(),(v,on)->{
            if(on&&!NowPlaying.hasAccess()){
                v.setChecked(false);
                EditorialUI.confirm(a,"Allow notification access?",
                    "To read what’s playing, the RayNeo app needs notification access (it likely already has it for "+
                    "notification mirroring). Open the system setting now?",
                    ()->openListenerSettings(a));
                return;
            }
            NowPlaying.setEnabled(on);refresh.run();
        });

        if(!NowPlaying.hasAccess())
            EditorialUI.button(a,s.body,"Grant notification access",false,()->openListenerSettings(a));

        EditorialUI.button(a,s.body,"Overlay stuck? Mark it free",false,()->{
            GlassCaption.confirmIdle();refresh.run();
            EditorialUI.notice(a,"Marked the overlay as free. If the glasses still show a stale line, close it from the glasses.");
        });

        if(OfficialOtaBridge.enabled())
            EditorialUI.button(a,s.body,"Firmware installer (advanced)",false,()->OfficialOtaBridge.show(a));

        EditorialUI.gap(a,s.body,8);
        s.body.addView(EditorialUI.text(a,
            "Safe by design: off by default, only touches the subtitle overlay, and stops itself if the glasses "+
            "disconnect or refuse a line.",13,EditorialUI.MUTED));
    }

    private static void openListenerSettings(Activity a){
        try{a.startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}
        catch(Exception e){EditorialUI.notice(a,"Open Settings → Apps → Special access → Notification access, and enable RayNeo.");}
    }
}
