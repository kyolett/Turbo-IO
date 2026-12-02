package com.turboio.addon;

import android.os.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Lean message lane for the dashboard-card feature: LAUNCHER (business 15) send + receive only.
 * No file transfer. Trimmed from Turbo IO NativeTransfer; coexists with the OTA installer by
 * refusing to lease while the OTA guard is armed/pending. Main-thread only for send. */
public final class NativeTransfer {
    interface Receiver { void message(String peer, byte[] bytes); }
    static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final List<Receiver> receivers = new ArrayList<>();
    private static final AtomicInteger QUEUED = new AtomicInteger();
    private static String messageOwner = "";

    private NativeTransfer(){}

    static void receive(Receiver r){ if(!receivers.contains(r)) receivers.add(r); }

    static String connected(){ try { return MiniTransfer.connected(); } catch(Exception e){ return ""; } }

    static boolean busy(){ try { return OfficialOtaBridge.busy(); } catch(Throwable t){ return false; } }

    static boolean acquireMessages(String owner){
        if(owner==null||owner.isEmpty()||!messageOwner.isEmpty()||busy()||connected().isEmpty()) return false;
        messageOwner = owner; return true;
    }
    static void releaseMessages(String owner){ if(messageOwner.equals(owner)) messageOwner=""; }

    /** One LAUNCHER (business 15) message to the host queue; failed runs on main if the SDK rejects it. */
    static void sendMessage(String owner, String device, byte[] payload, Runnable failed) throws Exception {
        if(!messageOwner.equals(owner) || !device.equals(connected()) || payload.length>8192) throw new IllegalStateException();
        Object manager  = NavReflect.field(NavReflect.type(HostAbi.manager()), "h");
        Object business = NavReflect.call(NavReflect.type(HostAbi.business()), "valueOf", "LAUNCHER");
        Object priority = NavReflect.call(NavReflect.type(HostAbi.priority()), "valueOf", "NORMAL");
        Object message  = NavReflect.make(HostAbi.message(), payload, UUID.randomUUID().toString(),
                device, business, null, priority, false, false, null, null);
        Object callback = NavReflect.proxy("kotlin.jvm.functions.Function2",
                (name,args)->{ if(args.length>1 && args[1]!=null) MAIN.post(failed); });
        NavReflect.call(manager, HostAbi.send(), message, callback);
    }

    /** Observe-only, from MiniAddon.event: route inbound LAUNCHER (business 15) frames to receivers. */
    public static void event(String kind, Map<?,?> data){
        if(data==null || !"messageReceived".equals(kind) || QUEUED.get()>=64) return;
        try{
            Object raw = data.get("message"); if(!(raw instanceof Map)) return;
            Map<?,?> m = (Map<?,?>)raw;
            if(HostBusiness.id(m.get("businessId"))!=15) return;
            Object dev = m.get("deviceId"); Object payload = m.get("payload");
            if(!(dev instanceof String) || ((String)dev).isEmpty() || !(payload instanceof byte[]) || ((byte[])payload).length>8192) return;
            String d=(String)dev; byte[] b=((byte[])payload).clone();
            if(QUEUED.incrementAndGet()>64){ QUEUED.decrementAndGet(); return; }
            MAIN.post(()->{ try{ for(Receiver r:new ArrayList<>(receivers)){ try{ r.message(d,b); }catch(RuntimeException ignored){} } } finally { QUEUED.decrementAndGet(); } });
        }catch(RuntimeException ignored){}
    }
}
