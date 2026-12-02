package com.turboio.addon;

import java.util.*;

/** Connection lookup and a single message lease. Replaces Turbo IO's NativeTransfer for the install-only build. */
final class MiniTransfer {
    private static String owner="";
    private MiniTransfer(){}

    /** The one connected glasses ID, or "" when none/several are connected or the SDK cannot be read. */
    static String connected(){String c=otaConnection();return c==null?"":c;}

    /** OTA evidence distinguishes "no glasses connected" ("") from an SDK read failure (null). */
    static String otaConnection(){
        try{
            Object list=NavReflect.call(NavReflect.type(HostAbi.manager()),HostAbi.list());
            if(!(list instanceof List))return null;
            String found="";
            for(Object d:(List<?>)list){
                Object on=NavReflect.call(d,"b");
                if(!(on instanceof Boolean))return null;
                if(Boolean.TRUE.equals(on)){
                    if(!found.isEmpty())return null;
                    Object id=NavReflect.field(d,"a");
                    if(!(id instanceof String)||((String)id).isEmpty())return null;
                    found=(String)id;
                }
            }
            return found;
        }catch(Exception e){return null;}
    }

    static synchronized boolean acquireMessages(String who){
        if(who==null||who.isEmpty()||!owner.isEmpty()||connected().isEmpty())return false;
        owner=who;return true;
    }
    static synchronized void releaseMessages(String who){if(owner.equals(who))owner="";}
}
