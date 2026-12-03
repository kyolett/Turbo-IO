package com.turboio.addon;

/** Host names for RayNeo AI Android 1.0.30 (523) only. Every reflective use fails closed on other builds. */
final class HostAbi {
    private static final String PKG="com.ffalconxr.mercury.coreconnect";
    static final String VERSION="1.0.30";
    static String manager(){return PKG+".w";}          // sender: static volatile h, static i()List
    static String message(){return PKG+".v0";}         // message: fields b deviceId, c business, e payload, k callback
    static String priority(){return PKG+".b";}         // enum with NORMAL
    static String business(){return "lc.h";}          // enum with MARS_FOTA
    static String error(){return "lc.a0";}             // enum with MESSAGE_SEND_FAILED
    static String sendFailed(){return "MESSAGE_SEND_FAILED";}
    static String send(){return "v";}                  // w.v(v0, Function2)
    static String list(){return "i";}                  // static w.i(): connected-device records (f0: a id, b() connected)
    // File transfer (reader book streaming), RayNeo AI 1.0.30:
    static String file(){return "w";}                  // w.w(File, deviceId, mc.q core, taskId) -> String taskId
    static String core(){return "mc.q";}               // enum; SmallCore / LargeCore
    static String coreSmall(){return "SmallCore";}     // mc.q.SmallCore enum constant
    /** True only when the running app has the exact 1.0.30 shape this build was made for. */
    static boolean matches(){
        try{
            Class<?> m=Class.forName(manager());
            return m.getField("h").getType()==m && Class.forName(business()).isEnum() && Class.forName(error()).isEnum()
                && Class.forName(priority()).isEnum() && m.getMethod(list())!=null;
        }catch(Throwable e){return false;}
    }
}
