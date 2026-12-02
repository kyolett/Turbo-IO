package com.turboio.addon;

import android.os.*;
import org.json.JSONObject;
import java.util.Map;
import java.util.UUID;

/** Pure-display line on the stock AI_SUBTITLE overlay (business 19), trimmed from Turbo IO NavGlasses.
 * Opens a temporary display session, pushes one text line, never starts ASR. Main-thread only.
 * Safe by construction: stops on device change, on lifetime expiry, and if the SDK refuses a submit. */
final class GlassCaption {
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static String phase="idle",device="",sid="",latest="",sent="",note="Idle";
    private static long started,deadline,lastSend;private static boolean pending;
    private static long lifetime=3600000,interval=800;
    private GlassCaption(){}

    static boolean active(){return !phase.equals("idle")&&!phase.equals("uncertain");}
    static String status(){return note;}
    private static void mark(String p,String n){phase=p;note=n;}

    private static String connected(){try{return MiniTransfer.connected();}catch(Exception e){return "";}}

    /** Start (or reuse) the display session and show text. Returns false with a reason in note. */
    static boolean show(String text){
        String t=HudCodec.clip(text==null?"":text,384);
        if(phase.equals("ready")||phase.equals("starting")){
            if(!device.equals(connected())){stop();return false;}
            latest=t;return true;
        }
        if(phase.equals("stopping")){note="Closing the previous session, try again";return false;}
        try{
            device=connected();if(device.isEmpty()){mark("idle","Glasses not connected");return false;}
            sid=UUID.randomUUID().toString().replace("-","");
            latest=t;sent="";lastSend=0;pending=false;started=SystemClock.elapsedRealtime();deadline=started+10000;
            JSONObject config=new JSONObject().put("font_size",2).put("content_width",100).put("max_lines",5)
                    .put("position","center").put("is_display",true).put("straight_view","original");
            mark("starting","Opening the glasses display channel…");
            send(7,new JSONObject().put("sid",sid).put("force",false).put("scope","temporary").put("config",config));
            MAIN.removeCallbacks(tick);MAIN.postDelayed(tick,1000);return true;
        }catch(Exception e){mark("uncertain","Could not open; check the glasses connection");return false;}
    }

    static void offer(String text){if(active())latest=HudCodec.clip(text==null?"":text,384);}

    static void stop(){
        if(phase.equals("idle")||phase.equals("stopping")||phase.equals("uncertain"))return;
        try{mark("stopping","Closing the glasses display…");deadline=SystemClock.elapsedRealtime()+8000;pending=false;
            send(3,new JSONObject().put("sid",sid).put("reason_code",10).put("text",""));
        }catch(Exception e){mark("uncertain","Exit not confirmed; close it from the glasses");}
    }

    /** User asserts the overlay is free again (not a protocol ACK). */
    static void confirmIdle(){MAIN.removeCallbacks(tick);sid="";device="";latest="";pending=false;mark("idle","Ready");}

    private static void send(int type,JSONObject json)throws Exception{
        if(!device.equals(connected()))throw new IllegalStateException("device_changed");
        final String owner=sid;final int t=type;
        submit(device,type,json.toString(),ok->{
            if(!sid.equals(owner))return;
            if(t==5){pending=false;if(ok)mark(phase,"Showing on glasses");}
            if(!ok){if(t==3)mark("uncertain","SDK refused exit; close from the glasses");else stop();}
        });
    }

    /** One AI_SUBTITLE submission to the host queue; done(ok) runs on main with the SDK completion. */
    private static void submit(String device,int type,String json,java.util.function.Consumer<Boolean> done)throws Exception{
        Object business=NavReflect.call(NavReflect.type(HostAbi.business()),"valueOf","AI_SUBTITLE");
        Object priority=NavReflect.call(NavReflect.type(HostAbi.priority()),"valueOf","NORMAL");
        Object manager=NavReflect.field(NavReflect.type(HostAbi.manager()),"h");
        Object message=NavReflect.make(HostAbi.message(),HudCodec.packet(type,json),
                UUID.randomUUID().toString(),device,business,null,priority,false,false,null,null);
        Object callback=NavReflect.proxy("kotlin.jvm.functions.Function2",
                (name,args)->MAIN.post(()->done.accept(!(args.length>1&&args[1]!=null))));
        NavReflect.call(manager,HostAbi.send(),message,callback);
    }

    private static final Runnable tick=new Runnable(){public void run(){
        long now=SystemClock.elapsedRealtime();
        try{
            if(phase.equals("starting")&&now>=deadline)stop();
            else if(phase.equals("ready")){
                if(now-started>=lifetime)stop();
                else if(pending&&now>=deadline)stop();
                else if(!pending&&!latest.isEmpty()&&!latest.equals(sent)&&now-lastSend>=interval){
                    pending=true;deadline=now+8000;lastSend=now;sent=latest;
                    send(5,new JSONObject().put("sid",sid).put("mode",3).put("status",0)
                            .put("content",new JSONObject().put("source_transcript",latest)));
                }
            }else if(phase.equals("stopping")&&now>=deadline)mark("uncertain","Exit submitted; confirm on the glasses");
        }catch(Exception e){stop();}
        if(phase.equals("starting")||phase.equals("ready")||phase.equals("stopping"))MAIN.postDelayed(this,1000);
    }};

    /** Observe-only: AI_SUBTITLE acks from our device. Never suppresses vendor processing. */
    static void event(String kind,Map<?,?> data){
        if(!"messageReceived".equals(kind)||!active())return;
        try{Object raw=data.get("message");if(!(raw instanceof Map))return;Map<?,?> m=(Map<?,?>)raw;
            String d=String.valueOf(m.get("deviceId"));if(!d.equals(device))return;
            if(HostBusiness.id(m.get("businessId"))!=19)return;
            Object bytes=m.get("payload");if(!(bytes instanceof byte[]))return;
            HudCodec.Envelope e=HudCodec.decode((byte[])bytes);if(e==null)return;
            final JSONObject j=e.type==4?new JSONObject():new JSONObject(e.json);
            MAIN.post(()->{if(!device.equals(d))return;
                if(e.type==4){stop();return;}
                if(!sid.equals(j.optString("sid")))return;
                if(e.type==8&&phase.equals("starting")){
                    Object code=j.opt("code");
                    if(code instanceof Number&&(((Number)code).doubleValue()==1||((Number)code).doubleValue()==2))
                        mark("ready","Glasses accepted the display");
                    else stop();
                }
                if(e.type==3)stop();
            });
        }catch(Exception ignored){}
    }
}
