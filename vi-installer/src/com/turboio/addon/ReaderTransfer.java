package com.turboio.addon;

import android.content.Context;
import android.os.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Isolated file-transfer + message lane for the reader only. Cloned from the Turbo IO
 * shared transport but trimmed: the only "other session" guard is the official OTA bridge,
 * so it never touches the card/ASR features and they never touch it. Transport success AND
 * a matching application ACK are both required before a send is treated as confirmed.
 * Uses the RayNeo AI 1.0.30 file ABI from HostAbi (manager method "w", core enum mc.q.SmallCore). */
public final class ReaderTransfer {
    interface Receiver { void message(String peer,byte[] bytes); }
    interface Completion { void done(TransferGate.State state,int result); }
    static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final ExecutorService IO=Executors.newSingleThreadExecutor();
    private static final AtomicInteger QUEUED=new AtomicInteger();
    private static final List<Receiver> receivers=new ArrayList<>();
    private static Context context;private static TransferGate gate;private static Completion completion;
    private static String peer="",task="",filename="";private static File spool;private static boolean writing;
    private static final ArrayDeque<Map<String,Object>> early=new ArrayDeque<>();
    private static long quarantine;

    static void init(Context c){ if(context==null) context=c.getApplicationContext(); }
    static void receive(Receiver r){ if(!receivers.contains(r)) receivers.add(r); }
    static String connected(){ try{ return MiniTransfer.connected(); }catch(Throwable t){ return ""; } }
    static boolean busy(){ boolean ota; try{ ota=OfficialOtaBridge.busy(); }catch(Throwable t){ ota=false; } return ota||writing||(gate!=null&&gate.busy()); }
    static boolean fileBusy(){ return writing||(gate!=null&&gate.busy()); }

    private static boolean blocked(long now){
        boolean ota; try{ ota=OfficialOtaBridge.busy(); }catch(Throwable t){ ota=false; }
        return ota||context==null||writing||(gate!=null&&gate.busy())||now<quarantine;
    }
    private static boolean named(String name){ return name!=null&&name.matches("turbo-[a-z-]+\\.[a-z]{3}"); }

    /** Send a named file (reader uses "turbo-reader.twr"). Main thread only. */
    static boolean send(String name,byte[] bytes,long request,long session,long timeout,Completion callback){
        if(Looper.myLooper()!=Looper.getMainLooper()) throw new IllegalStateException("main thread required");
        if(!named(name)||timeout<1000||timeout>60000||callback==null) throw new IllegalArgumentException();
        long now=SystemClock.elapsedRealtime();
        if(blocked(now)) return false;
        String current=connected(); if(current.isEmpty()) return false;
        if(bytes==null||bytes.length<1||bytes.length>24576) return false;
        gate=new TransferGate(); gate.begin(current,name,request,session,now,timeout);
        peer=current; task=""; filename=name; completion=callback; early.clear(); spool=null; writing=true;
        byte[] data=bytes.clone();
        TransferGate owner=gate;
        IO.execute(()->{ File file=null; try{
            File root=new File(context.getFilesDir(),"turboio-reader-spool");
            if(!root.isDirectory()&&!root.mkdirs()) throw new IOException();
            File[] retained=root.listFiles(); if(retained!=null&&retained.length>=32) throw new IOException("spool limit");
            File dir=new File(root,UUID.randomUUID().toString()); if(!dir.mkdir()) throw new IOException();
            file=new File(dir,name);
            try(FileOutputStream out=new FileOutputStream(file)){ out.write(data); out.getFD().sync(); }
            File ready=file;
            MAIN.post(()->{ if(gate!=owner) return; writing=false; spool=ready; try{
                gate.tick(connected(),SystemClock.elapsedRealtime()); if(!gate.busy()){ settle(); return; }
                Object manager=NavReflect.field(NavReflect.type(HostAbi.manager()),"h");
                Object small=NavReflect.field(NavReflect.type(HostAbi.core()),HostAbi.coreSmall());
                Object id=NavReflect.call(manager,HostAbi.file(),ready,peer,small,UUID.randomUUID().toString());
                task=id instanceof String?(String)id:""; gate.submitted(task);
                while(!early.isEmpty()) fileEvent(early.removeFirst());
                settle(); MAIN.postDelayed(tick,250);
            }catch(Exception e){ gate.failed(); settle(); } });
        }catch(Exception e){ File failed=file; MAIN.post(()->{ if(gate!=owner) return; writing=false; spool=failed; gate.failed(); settle(); }); } });
        return true;
    }

    static void ack(String d,long request,long session,int result){
        if(gate==null) return;
        gate.tick(connected(),SystemClock.elapsedRealtime());
        gate.acknowledgement(d,request,session,result); settle();
    }

    private static final Runnable tick=new Runnable(){ public void run(){
        if(gate==null||!gate.busy()) return;
        gate.tick(connected(),SystemClock.elapsedRealtime()); settle();
        if(gate.busy()) MAIN.postDelayed(this,250);
    }};

    private static void settle(){
        if(gate==null||gate.busy()) return;
        TransferGate.State state=gate.state(); Completion c=completion; if(c==null) return;
        completion=null; MAIN.removeCallbacks(tick);
        if(state!=TransferGate.State.CONFIRMED&&state!=TransferGate.State.REJECTED)
            quarantine=SystemClock.elapsedRealtime()+60000;
        if(gate.mayDeleteSpool()&&spool!=null){ File own=spool; IO.execute(()->{ if(own.delete()) own.getParentFile().delete(); }); }
        c.done(state,gate.result());
    }

    /** Called from MiniAddon.event. Routes reader replies (business 15) and file-share results. */
    public static void event(String kind,Map<?,?> data){
        if(data==null||kind==null||QUEUED.get()>=128) return;
        try{
            if(kind.equals("messageReceived")){
                Object raw=data.get("message"); if(!(raw instanceof Map)) return; Map<?,?> m=(Map<?,?>)raw;
                if(HostBusiness.id(m.get("businessId"))!=15) return;
                String d=small(m.get("deviceId"),256); Object rawBytes=m.get("payload");
                if(d.isEmpty()||!(rawBytes instanceof byte[])||((byte[])rawBytes).length>8192) return;
                byte[] b=((byte[])rawBytes).clone();
                post(()->{ for(Receiver r:new ArrayList<>(receivers)) try{ r.message(d,b); }catch(RuntimeException ignored){} });
            }else if(Arrays.asList("fileShareStart","fileShareProgress","fileShareSuccess","fileShareFailed").contains(kind)){
                Object device=data.get("device"); if(!(device instanceof Map)) return;
                String d=small(((Map<?,?>)device).get("id"),256), id=small(data.get("taskId"),256), role=small(data.get("role"),32);
                if(d.isEmpty()||id.isEmpty()) return;
                Map<String,Object> e=new HashMap<>(); e.put("kind",kind); e.put("peer",d); e.put("task",id); e.put("role",role);
                e.put("file",small(data.get("fileName"),128));
                Object progress=data.get("progress"); if(progress instanceof Number) e.put("progress",((Number)progress).intValue());
                post(()->fileEvent(e));
            }
        }catch(RuntimeException ignored){}
    }

    private static void post(Runnable r){ if(QUEUED.incrementAndGet()>128){ QUEUED.decrementAndGet(); return; } MAIN.post(()->{ try{ r.run(); }finally{ QUEUED.decrementAndGet(); } }); }
    private static String small(Object o,int max){ return o instanceof String&&((String)o).length()<=max?(String)o:""; }

    private static void fileEvent(Map<String,Object> e){
        String kind=(String)e.get("kind"), d=(String)e.get("peer"), id=(String)e.get("task");
        boolean sender="sender".equals(e.get("role"));
        if(gate!=null&&gate.busy()&&task.isEmpty()&&peer.equals(d)&&sender){ if(early.size()<8) early.add(e); else { gate.failed(); settle(); } return; }
        if(!sender) return;
        if(!peer.equals(d)||!task.equals(id)) return;
        if(gate==null||!gate.busy()) return;
        gate.tick(connected(),SystemClock.elapsedRealtime()); if(!gate.busy()){ settle(); return; }
        if(kind.equals("fileShareSuccess")){ gate.fileResult(d,id,(String)e.get("file"),true,true); settle(); }
        else if(kind.equals("fileShareFailed")){ gate.fileResult(d,id,filename,true,false); settle(); }
    }
}
