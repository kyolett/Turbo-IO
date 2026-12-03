package com.turboio.addon;

import android.app.Activity;
import android.content.Context;
import dalvik.system.DexClassLoader;
import java.io.*;
import java.util.*;

/** Loads feature plugins from the app's private plugin dir and from a user-picked .dex, so new features
 * ship as small files without rebuilding the app. Each plugin gets its own DexClassLoader parented to the
 * host, so it can call host helpers. One bad plugin never takes down the others or the host. */
public final class PluginHost {
    private static final String ENTRY="com.turboio.plugin.Entry";
    private static final int MAX_DEX=6*1024*1024;
    private static Context app;
    private static File dir;
    private static final LinkedHashMap<String,Feature> features=new LinkedHashMap<>();
    private static final Map<String,ClassLoader> loaders=new HashMap<>();
    private static String note="No plugins loaded";

    private PluginHost(){}

    static synchronized void load(Context c){
        if(app!=null)return;
        app=c.getApplicationContext();
        dir=app.getDir("plugins",Context.MODE_PRIVATE);
        // newest dex per id: files are "<id>.<timestamp>.dex"
        Map<String,File> newest=new HashMap<>(); Map<String,Long> when=new HashMap<>();
        File[] all=dir.listFiles(); if(all!=null)for(File f:all){
            String n=f.getName(); if(!n.endsWith(".dex"))continue;
            int dot=n.indexOf('.'); if(dot<=0)continue; String id=n.substring(0,dot);
            long ts=0; try{ts=Long.parseLong(n.substring(dot+1,n.length()-4));}catch(Exception ignored){}
            if(!when.containsKey(id)||ts>when.get(id)){when.put(id,ts);newest.put(id,f);}
        }
        int ok=0;
        for(Map.Entry<String,File> e:newest.entrySet()){ if(loadFrom(e.getValue())!=null)ok++; }
        note=ok==0?"No plugins loaded":ok+" plugin"+(ok==1?"":"s")+" loaded";
    }

    static synchronized List<Feature> list(){ return new ArrayList<>(features.values()); }
    static String status(){ return note; }

    private static Feature loadFrom(File dex){
        try{
            if(!dex.isFile()||dex.length()<=0||dex.length()>MAX_DEX)return null;
            DexClassLoader cl=new DexClassLoader(dex.getAbsolutePath(),
                    app.getCodeCacheDir().getAbsolutePath(), null, PluginHost.class.getClassLoader());
            Feature f=(Feature)cl.loadClass(ENTRY).getDeclaredConstructor().newInstance();
            String id=f.id();
            if(id==null||!id.matches("[a-z0-9_]{1,32}"))return null;
            features.put(id,f); loaders.put(id,cl);
            try{f.onCreate(app);}catch(Throwable t){/* a plugin's own init failure doesn't unload it */}
            return f;
        }catch(Throwable t){ return null; }
    }

    /** Import (or update) a plugin from a picked .dex: validate, store as the newest for its id, register. */
    static synchronized void install(byte[] bytes, java.util.function.Consumer<String> done){
        if(app==null||bytes==null||bytes.length==0||bytes.length>MAX_DEX){done.accept(null);return;}
        File tmp=new File(dir,"incoming-"+System.nanoTime()+".dex");
        try(FileOutputStream o=new FileOutputStream(tmp)){o.write(bytes);}catch(IOException e){done.accept(null);return;}
        Feature f=loadFrom(tmp);
        if(f==null){ tmp.delete(); done.accept(null); return; }
        String id=f.id();
        File dest=new File(dir,id+"."+System.currentTimeMillis()+".dex");
        if(!tmp.renameTo(dest)){ tmp.delete(); done.accept(null); return; }
        // prune older dex files for this id
        File[] all=dir.listFiles();
        if(all!=null)for(File o:all){ String n=o.getName();
            if(n.endsWith(".dex")&&n.startsWith(id+".")&&!o.equals(dest))o.delete(); }
        note=features.size()+" plugin"+(features.size()==1?"":"s")+" loaded";
        done.accept(f.name());
    }

    static void importViaPicker(Activity a){
        DocumentPicker.pick(a, MAX_DEX, bytes->install(bytes, name->{
            if(name==null)EditorialUI.notice(a,"Could not load that plugin file");
            else EditorialUI.notice(a,"Loaded plugin: "+name);
            try{GlassExtrasUI.show(a);}catch(Throwable ignored){}
        }));
    }

    static synchronized void onResume(Activity a){ for(Feature f:features.values()) try{f.onResume(a);}catch(Throwable ignored){} }
    static synchronized void onEvent(String kind, Map<?,?> data){ for(Feature f:features.values()) try{f.onEvent(kind,data);}catch(Throwable ignored){} }
}
