package com.turboio.addon;

import android.app.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Entry points called from the four hooks inserted into RayNeo AI 1.0.30. Install-only build.
 * Every hook fails closed for firmware messages and fails open for everything else. */
public final class MiniAddon {
    private MiniAddon(){}

    /** MainActivity.onPostResume (after the original): add a small "VI" button and start the active profile. */
    public static void install(Activity a){
        try{
            if(OfficialOtaBridge.enabled())OfficialOtaBridge.init(a);
            else if(OfficialOtaPreparation.enabled())OfficialOtaPreparation.init(a);
            NowPlaying.init(a);
            NowCard.init(a);
            ReaderLibrary.init(a);
            VolumeControl.init(a);
            PluginHost.load(a);
            PluginHost.onResume(a);
            ViewGroup root=(ViewGroup)a.getWindow().getDecorView();
            if(root.findViewWithTag("vi-installer")!=null)return;
            TextView b=new TextView(a);b.setTag("vi-installer");b.setText("VI");b.setTextSize(13);b.setTypeface(null,Typeface.BOLD);
            b.setTextColor(EditorialUI.BG);b.setGravity(Gravity.CENTER);b.setBackground(EditorialUI.shape(a,EditorialUI.LIME,22));
            b.setContentDescription("Vietnamese UI installer");
            int size=EditorialUI.dp(a,44);FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(size,size,Gravity.END|Gravity.CENTER_VERTICAL);
            p.rightMargin=EditorialUI.dp(a,6);b.setAlpha(0.85f);b.setOnClickListener(v->open(a));root.addView(b,p);
        }catch(Throwable ignored){}
    }
    static void open(Activity a){
        if(!HostAbi.matches()){EditorialUI.notice(a,"This app is not RayNeo AI 1.0.30. The installer is disabled.");return;}
        if(OfficialOtaPreparation.enabled()){OfficialOtaPreparation.show(a);return;}
        // Firmware is installed; the main menu is now Glasses extras, with the installer linked inside it.
        GlassExtrasUI.show(a);
    }

    /** Send-queue hook (coreconnect/y0.s): true = forward unchanged, false = block and report failure. */
    public static boolean allowQueue(Object message){
        try{
            Boolean guarded=OfficialOtaBridge.allowQueue(message);if(guarded!=null)return guarded;
            Boolean dry=OfficialOtaPreparation.allowQueue(message);if(dry!=null)return dry;
            // No profile active: never let a firmware message through by accident.
            Object biz=NavReflect.field(message,"c");
            return !(biz instanceof Enum)||!"MARS_FOTA".equals(((Enum<?>)biz).name());
        }catch(Throwable t){
            try{Object biz=NavReflect.field(message,"c");return !(biz instanceof Enum)||!"MARS_FOTA".equals(((Enum<?>)biz).name());}
            catch(Throwable u){return false;}
        }
    }
    /** Tell the official app a blocked message failed, so nothing waits forever. */
    public static void blocked(Object message){
        try{Object callback=NavReflect.field(message,"k");if(callback!=null)NavReflect.call(callback,"invoke",message,NavReflect.call(NavReflect.type(HostAbi.error()),"valueOf",HostAbi.sendFailed()));}catch(Throwable ignored){}
    }
    /** File-transfer hook (coreconnect/w.w): files are blocked during a guarded install and always in the dry run. */
    public static boolean allowFile(){
        try{return OfficialOtaBridge.allowFile()&&!OfficialOtaPreparation.enabled();}catch(Throwable t){return false;}
    }
    /** Event hook (rayneo_venus_sdk_plugin/r4.E), before the original: observe only, never consume. */
    public static void event(String kind,Map<?,?> data){
        try{if(OfficialOtaBridge.enabled())OfficialOtaBridge.observe(kind,data);}catch(Throwable ignored){}
        try{GlassCaption.event(kind,data);}catch(Throwable ignored){}
        try{NativeTransfer.event(kind,data);}catch(Throwable ignored){}
        try{ReaderTransfer.event(kind,data);}catch(Throwable ignored){}
        try{PluginHost.onEvent(kind,data);}catch(Throwable ignored){}
    }
}
