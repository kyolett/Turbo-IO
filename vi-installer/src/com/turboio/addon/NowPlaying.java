package com.turboio.addon;

import android.content.ComponentName;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.*;
import java.util.List;

/** Reads the active media session (Spotify/YouTube Music/etc.) and pushes "song — artist" to the
 * stock subtitle overlay via GlassCaption. Reuses the host app's already-enabled notification
 * listener for MediaSessionManager, so no new permission or manifest entry is needed.
 * Off by default; polling only runs while enabled. Text only — no album art on stock firmware. */
final class NowPlaying {
    // The host app's own enabled NotificationListenerService (RayNeo mirrors notifications through it).
    private static final String HOST_LISTENER="im.zoe.labs.flutter_notification_listener.NotificationsHandlerService";
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static Context app;
    private static boolean enabled;
    private static String note="Off";
    private static String lastText="";
    static Runnable changed;   // UI refresh hook

    private NowPlaying(){}

    static void init(Context c){if(app==null&&c!=null)app=c.getApplicationContext();}
    static boolean enabled(){return enabled;}
    static String status(){return note;}

    static void setEnabled(boolean on){
        if(on==enabled)return;
        enabled=on;
        if(on){note="Starting…";MAIN.removeCallbacks(poll);MAIN.post(poll);}
        else{MAIN.removeCallbacks(poll);GlassCaption.stop();note="Off";lastText="";notifyUI();}
    }

    /** True once the host listener is usable for media sessions (otherwise the user must grant access). */
    static boolean hasAccess(){
        try{sessions();return true;}catch(SecurityException e){return false;}catch(Exception e){return true;}
    }

    private static List<MediaController> sessions()throws Exception{
        MediaSessionManager msm=(MediaSessionManager)app.getSystemService(Context.MEDIA_SESSION_SERVICE);
        ComponentName cn=new ComponentName(app.getPackageName(),HOST_LISTENER);
        return msm.getActiveSessions(cn);
    }

    private static void notifyUI(){Runnable r=changed;if(r!=null)try{r.run();}catch(RuntimeException ignored){}}

    private static final Runnable poll=new Runnable(){public void run(){
        if(!enabled||app==null)return;
        String text;boolean playing=false;
        try{
            MediaController pick=null;
            for(MediaController c:sessions()){
                PlaybackState st=c.getPlaybackState();
                boolean isPlaying=st!=null&&st.getState()==PlaybackState.STATE_PLAYING;
                if(isPlaying){pick=c;playing=true;break;}
                if(pick==null)pick=c;   // fall back to a paused session
            }
            if(pick==null){text="";note="No media playing";}
            else{
                MediaMetadata md=pick.getMetadata();
                String title=md==null?null:md.getString(MediaMetadata.METADATA_KEY_TITLE);
                String artist=md==null?null:md.getString(MediaMetadata.METADATA_KEY_ARTIST);
                if(artist==null||artist.isEmpty())artist=md==null?null:md.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
                if(title==null||title.isEmpty()){text="";note="No track info";}
                else{
                    String line=(playing?"♪  ":"⏸  ")+title+(artist!=null&&!artist.isEmpty()?"  —  "+artist:"");
                    text=line;note=(playing?"Playing: ":"Paused: ")+title;
                }
            }
        }catch(SecurityException e){
            text=null;note="Grant notification access to the RayNeo app, then toggle on again";
            MAIN.post(()->{GlassCaption.stop();});enabled=false;notifyUI();return;
        }catch(Exception e){text="";note="Media read error";}

        if(text!=null){
            if(text.isEmpty()){
                // nothing playing: keep the overlay session but show a gentle placeholder, then idle it
                if(!lastText.isEmpty()){GlassCaption.offer("♪  —");lastText="";}
            }else if(!text.equals(lastText)){
                lastText=text;GlassCaption.show(text);
            }
        }
        notifyUI();
        if(enabled)MAIN.postDelayed(this,1500);
    }};
}
