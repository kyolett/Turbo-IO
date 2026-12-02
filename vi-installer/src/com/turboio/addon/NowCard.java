package com.turboio.addon;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.*;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/** Builds a "Now Playing" dashboard card (48x48 mono album art + title/artist text + progress bar)
 * from the phone's active media session and pushes it to the glasses via CardTransport.
 * Off by default. Reuses the host app's enabled notification listener for MediaSessionManager. */
final class NowCard {
    private static final String HOST_LISTENER="im.zoe.labs.flutter_notification_listener.NotificationsHandlerService";
    private static final String CARD_ID="turbo_ui_card_nowplaying";
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final long REFRESH_MS=25000;     // periodic progress refresh
    private static final long POLL_MS=4000;

    private static Context app;
    private static boolean enabled, installed;
    private static String lastTrack="", note="Off";
    private static long lastPublish;
    static Runnable changed;

    private NowCard(){}

    static void init(Context c){ if(app==null&&c!=null){ app=c.getApplicationContext(); CardTransport.init(); } }
    static boolean enabled(){ return enabled; }
    static String status(){ return note+"\n"+CardTransport.status(); }

    static boolean hasAccess(){ try{ sessions(); return true; }catch(SecurityException e){ return false; }catch(Exception e){ return true; } }

    static void setEnabled(boolean on){
        if(on==enabled) return;
        enabled=on;
        if(on){ note="Starting…"; lastTrack=""; lastPublish=0; MAIN.removeCallbacks(poll); MAIN.post(poll); }
        else { MAIN.removeCallbacks(poll); if(installed) CardTransport.remove(CARD_ID); installed=false; note="Off"; notifyUI(); }
    }

    private static void notifyUI(){ Runnable r=changed; if(r!=null) try{ r.run(); }catch(RuntimeException ignored){} }

    private static List<MediaController> sessions() throws Exception {
        MediaSessionManager msm=(MediaSessionManager)app.getSystemService(Context.MEDIA_SESSION_SERVICE);
        return msm.getActiveSessions(new ComponentName(app.getPackageName(), HOST_LISTENER));
    }

    private static final Runnable poll=new Runnable(){ public void run(){
        if(!enabled||app==null) return;
        if(CardTransport.busy()){ MAIN.postDelayed(this, POLL_MS); notifyUI(); return; }
        try{
            MediaController pick=null; boolean playing=false;
            for(MediaController c:sessions()){
                PlaybackState st=c.getPlaybackState();
                boolean p=st!=null&&st.getState()==PlaybackState.STATE_PLAYING;
                if(p){ pick=c; playing=true; break; }
                if(pick==null) pick=c;
            }
            if(pick==null){ note="No media playing"; }
            else {
                MediaMetadata md=pick.getMetadata();
                String title=md==null?null:md.getString(MediaMetadata.METADATA_KEY_TITLE);
                String artist=md==null?null:md.getString(MediaMetadata.METADATA_KEY_ARTIST);
                if(artist==null||artist.isEmpty()) artist=md==null?null:md.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
                if(title==null||title.isEmpty()){ note="No track info"; }
                else {
                    long dur=md==null?0:md.getLong(MediaMetadata.METADATA_KEY_DURATION);
                    long pos=0; PlaybackState st=pick.getPlaybackState(); if(st!=null) pos=st.getPosition();
                    int pct=dur>0?(int)Math.max(0,Math.min(100,pos*100/dur)):0;
                    String track=title+"\u0001"+(artist==null?"":artist);
                    boolean trackChanged=!track.equals(lastTrack);
                    long now=SystemClock.elapsedRealtime();
                    if(trackChanged || now-lastPublish>=REFRESH_MS){
                        Bitmap art=md==null?null:art(md);
                        Map<String,Object> doc=build(title, artist, pct, art);
                        boolean pinTop=!installed || trackChanged;
                        CardTransport.publish(doc, pinTop);
                        installed=true; lastTrack=track; lastPublish=now;
                        note=(playing?"Playing: ":"Paused: ")+title;
                    } else {
                        note=(playing?"Playing: ":"Paused: ")+title;
                    }
                }
            }
        }catch(SecurityException e){
            note="Grant notification access to the RayNeo app, then toggle on again";
            enabled=false; notifyUI(); return;
        }catch(Exception e){ note="Media read error"; }
        notifyUI();
        if(enabled) MAIN.postDelayed(this, POLL_MS);
    }};

    private static Bitmap art(MediaMetadata md){
        Bitmap b=md.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if(b==null) b=md.getBitmap(MediaMetadata.METADATA_KEY_ART);
        if(b==null) b=md.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
        return b;
    }

    /** 48x48 mono1-msb from a bitmap (bit set = lit pixel). Null bitmap -> null. */
    private static String cover(Bitmap src){
        if(src==null) return null;
        try{
            Bitmap s=Bitmap.createScaledBitmap(src,48,48,true);
            int[] px=new int[48*48]; s.getPixels(px,0,48,0,0,48,48);
            byte[] out=new byte[48*48/8];
            for(int i=0;i<px.length;i++){
                int lum=(Color.red(px[i])*54+Color.green(px[i])*183+Color.blue(px[i])*19)>>8;
                if(lum>=110) out[i/8]|=(byte)(128>>>(i%8));
            }
            return Base64.getEncoder().encodeToString(out);
        }catch(RuntimeException e){ return null; }
    }

    private static String clip(String s,int bytes){
        if(s==null) return "";
        StringBuilder b=new StringBuilder(); int n=0;
        for(int i=0;i<s.length();){
            int cp=s.codePointAt(i); String c=new String(Character.toChars(cp));
            if(cp<32||(cp>=127&&cp<=159)) c=" ";
            int sz=c.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
            if(n+sz>bytes) break; b.append(c); n+=sz; i+=Character.charCount(cp);
        }
        return b.toString();
    }

    private static Map<String,Object> build(String title,String artist,int pct,Bitmap art){
        java.util.List<Object> cs=new java.util.ArrayList<>();
        String coverBits=cover(art);
        if(coverBits!=null)
            cs.add(CardCodec.object("id","cover","kind","image","x",6,"y",6,"w",48,"h",48,"format","mono1-msb","pixels",coverBits));
        else
            cs.add(CardCodec.object("id","cover","kind","icon","x",6,"y",6,"w",48,"h",48,"icon",9)); // music note
        String t=clip(title,96); if(t.isEmpty()) t=" ";
        cs.add(CardCodec.object("id","title","kind","text","x",62,"y",6,"w",184,"h",24,"text",t,"font",20,"align","left"));
        String a=clip(artist,96);
        if(!a.isEmpty())
            cs.add(CardCodec.object("id","artist","kind","text","x",62,"y",34,"w",184,"h",20,"text",a,"font",16,"align","left"));
        cs.add(CardCodec.object("id","bar","kind","progress","x",62,"y",60,"w",184,"h",4,"value",Math.max(0,Math.min(100,pct))));
        return CardCodec.object("schema",1,"id",CARD_ID,"name","Now Playing","components",cs);
    }
}
