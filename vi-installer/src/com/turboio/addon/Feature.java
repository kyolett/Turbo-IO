package com.turboio.addon;

import android.app.Activity;
import android.content.Context;
import java.util.Map;

/** A loadable feature. Plugins ship as a .dex whose class com.turboio.plugin.Entry implements this.
 * The host calls these; plugins may use the host's helper classes (GlassCaption, NavReflect,
 * CardTransport, EditorialUI, …) directly, since the plugin's classloader parents to the host. */
public interface Feature {
    /** Stable id, [a-z0-9_]{1,32}; also the stored dex name. A newer dex with the same id replaces it. */
    String id();
    String name();
    default void onCreate(Context app){}
    default void onResume(Activity a){}
    default void onEvent(String kind, Map<?,?> data){}
    /** Opened when the user taps this feature in the Glasses-extras menu. */
    default void openMenu(Activity a){}
    default String status(){return "";}
}
