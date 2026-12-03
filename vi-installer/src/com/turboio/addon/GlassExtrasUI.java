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
        NowCard.init(a);
        EditorialUI.Screen s=new EditorialUI.Screen(a,"Glasses extras");

        s.body.addView(EditorialUI.text(a,
            "Show a Now Playing tile on the glasses dashboard: album art, song and artist, and a progress bar, "+
            "read from Spotify, YouTube Music or any player on your phone. Needs the CROWN2+Vietnamese firmware. "+
            "Album art is black-and-white, and the progress bar refreshes every ~25 seconds.",
            15,EditorialUI.INK));

        LinearLayout card=EditorialUI.card(a,s.body);
        TextView statusView=EditorialUI.text(a,"",14,EditorialUI.MUTED);
        card.addView(statusView);

        Runnable refresh=()->MAIN.post(()->statusView.setText(NowCard.status()));
        NowCard.changed=refresh;refresh.run();

        EditorialUI.toggle(a,card,"Now Playing tile on dashboard",NowCard.enabled(),(v,on)->{
            if(on&&!NowCard.hasAccess()){
                v.setChecked(false);
                EditorialUI.confirm(a,"Allow notification access?",
                    "To read what’s playing, the RayNeo app needs notification access (it likely already has it for "+
                    "notification mirroring). Open the system setting now?",
                    ()->openListenerSettings(a));
                return;
            }
            NowCard.setEnabled(on);refresh.run();
        });

        if(!NowCard.hasAccess())
            EditorialUI.button(a,s.body,"Grant notification access",false,()->openListenerSettings(a));

        // Reader: import your own PDF/EPUB/TXT books and read them on the glasses home-menu reader.
        EditorialUI.button(a,s.body,"Reader (PDF / EPUB / TXT)",false,()->ReaderUI.show(a));

        // Plugins: features added as small .dex files without rebuilding the app.
        EditorialUI.gap(a,s.body,8);
        s.body.addView(EditorialUI.text(a,"Plugins — "+PluginHost.status(),14,EditorialUI.MUTED));
        for(Feature f:PluginHost.list()){
            final Feature feat=f;
            EditorialUI.button(a,s.body,f.name(),false,()->{try{feat.openMenu(a);}catch(Throwable t){EditorialUI.notice(a,"Plugin error");}});
        }
        EditorialUI.button(a,s.body,"Import plugin…",false,()->PluginHost.importViaPicker(a));

        if(OfficialOtaBridge.enabled())
            EditorialUI.button(a,s.body,"Firmware installer (advanced)",false,()->OfficialOtaBridge.show(a));

        EditorialUI.gap(a,s.body,8);
        s.body.addView(EditorialUI.text(a,
            "Safe by design: off by default, reads the dashboard before changing it, keeps your other cards, and "+
            "stops if the glasses disconnect or refuse a change.",13,EditorialUI.MUTED));
    }

    private static void openListenerSettings(Activity a){
        try{a.startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}
        catch(Exception e){EditorialUI.notice(a,"Open Settings → Apps → Special access → Notification access, and enable RayNeo.");}
    }
}
