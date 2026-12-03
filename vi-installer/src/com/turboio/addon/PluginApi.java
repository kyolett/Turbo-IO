package com.turboio.addon;

import java.util.Map;

/** Public surface plugins may call. Keeps host internals package-private while giving plugins the
 * glasses capabilities: the subtitle-overlay line and the dashboard card. Main-thread only. */
public final class PluginApi {
    private PluginApi(){}

    /** Connected glasses device id, or "" if none. */
    public static String connectedDevice(){ try{ return MiniTransfer.connected(); }catch(Throwable t){ return ""; } }

    // --- Subtitle overlay (one text line / block, up to ~5 lines) ---
    public static boolean showCaption(String text){ return GlassCaption.show(text); }
    public static void offerCaption(String text){ GlassCaption.offer(text); }
    public static void stopCaption(){ GlassCaption.stop(); }
    public static boolean captionActive(){ return GlassCaption.active(); }
    public static String captionStatus(){ return GlassCaption.status(); }

    // --- Dashboard card (TCE1 doc built via helpers below) ---
    public static void publishCard(Map<String,Object> doc, boolean pinTop){ CardTransport.publish(doc, pinTop); }
    public static void removeCard(String id){ CardTransport.remove(id); }
    public static String cardStatus(){ return CardTransport.status(); }
    public static boolean cardBusy(){ return CardTransport.busy(); }

    /** Build a card component map (keys/values alternating), e.g. for text/image/progress tiles. */
    public static Map<String,Object> cardObject(Object... pairs){ return CardCodec.object(pairs); }
}
