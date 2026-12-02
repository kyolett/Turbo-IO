package com.turboio.addon;

import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Official Android OTA with a passive, default-locked outgoing guard (adapted from Turbo IO GUARD-07 for RayNeo AI 1.0.30).
 * No firmware sender, no retry/resume entrypoint, no remote grant endpoint.
 */
public final class OfficialOtaBridge {
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private static final Set<String> INTERACTIVE=new HashSet<>(Arrays.asList("APP_MARKET","MARS_STREAMING","MARS_PHOTO_TRANSFER","LOG_REPORT","VOICE_ASSISTANT","RECORDING_SERVICE","LAUNCHER","FILE_TRANSFER","AI_SUBTITLE","TELEPROMPTER","NOTIFICATION","SCHEDULE_TODO","PROACTIVE_AI","AI_WIDGET","NAVIGATION","FILE_TRANSFER_LAUNCHER"));
 private static Boolean mode;private static Context app;private static SharedPreferences journal;
 private static OfficialOtaFeed feed;private static OfficialOtaGate gate;
 private static volatile boolean pending,armed,foreground;private static boolean checking,initialized;
 private static String savedPeer="",lease="",lastExport="",firstReject="";
 private static volatile String note="Locked by default. Download through the official update page first, then authorize separately.";
 private static OtaRecoveryGuard recovery;private static long epoch;
 private static final int[] tx=new int[256],rx=new int[256];private static int blocked;
 private static final ArrayDeque<String> trace=new ArrayDeque<>();
 private static final OfficialOtaPreflightPoll preflightPoll=new OfficialOtaPreflightPoll();
 private static void trace(String direction,OtaFrame f,long now){
  if(f.type!=1&&f.type!=2&&f.type!=3&&f.type!=4&&f.type!=11)return;
  Map<?,?> j=f.json instanceof Map?(Map<?,?>)f.json:Collections.emptyMap();Object result=j.get("Result");
  while(trace.size()>=32)trace.removeFirst();
  trace.addLast(now+" "+direction+" type="+f.type+" result="+(result instanceof Boolean?result:"none")+" "+gate.idleEvidence(now));
 }
 public static synchronized boolean enabled(){
  if(mode!=null)return mode;
  try{Object c=Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);if(!(c instanceof Context))return true;app=((Context)c).getApplicationContext();String[] files=app.getAssets().list("turboio");mode=files!=null&&Arrays.asList(files).contains("official-ota-guarded.txt")&&HostAbi.matches();}
  catch(Exception e){return true;}return mode;
 }
 static boolean busy(){return armed||pending;}
 private static String hashPeer(String peer){return OtaPackage.hash("SHA-256",peer.getBytes(StandardCharsets.UTF_8));}
 static synchronized void init(Context c){
  if(!enabled()||initialized)return;app=c.getApplicationContext();journal=app.getSharedPreferences("turboio_official_ota_guard_v1",0);
  pending=journal.getBoolean("pending",false);savedPeer=journal.getString("peer","");gate=newGate();initialized=true;
  if(pending)note="The last update still needs confirming. No resume or re-flash; only official read-only checks are allowed.";
  try{feed=new OfficialOtaFeed(SystemClock::elapsedRealtime,()->enabled()&&!pending,true);feed.start(18794);}catch(Exception e){feed=null;note="Local update source failed to start; staying locked.";}
  ((Application)app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks(){
   private boolean host(Activity a){return a.getClass().getName().equals("com.rayneo.venus.MainActivity");}
   public void onActivityResumed(Activity a){if(host(a))foreground=true;}
   public void onActivityStopped(Activity a){if(host(a)&&!a.isChangingConfigurations()){foreground=false;cancel();}}
   public void onActivityCreated(Activity a,Bundle b){}public void onActivityStarted(Activity a){}public void onActivityPaused(Activity a){}public void onActivitySaveInstanceState(Activity a,Bundle b){}public void onActivityDestroyed(Activity a){}
  });
  MAIN.post(ticker);
 }
 private static OfficialOtaGate newGate(){return new OfficialOtaGate(peerHash->{
  if(!journal.edit().putBoolean("pending",true).putString("peer",peerHash).putString("candidate",OtaPackage.ZIP_SHA).putString("phase","START_INTENT").commit())return false;
  savedPeer=peerHash;pending=true;note="The official start command was allowed. Do not force-close, install again or power off.";return true;
 });}
 private static synchronized void bindCurrent(String peer,long now){
  if(gate==null||peer==null||peer.isEmpty())return;
  if(pending&&gate.peer().isEmpty()&&hashPeer(peer).equals(savedPeer)){gate.restore(peer,now);recovery=new OtaRecoveryGuard(peer,now,true);}
  else if(!pending&&!gate.active()&&!peer.equals(gate.peer()))gate.bind(peer);
 }
 private static void settle(){
  if(gate==null)return;armed=gate.phase()==OfficialOtaGate.Phase.ARMED;
  if(!gate.active()&&!checking){MiniTransfer.releaseMessages(lease);lease="";OtaService.finish();}
  if(pending&&(gate.phase()==OfficialOtaGate.Phase.INSTALLING||gate.phase()==OfficialOtaGate.Phase.UNKNOWN)){
   if(recovery==null)recovery=new OtaRecoveryGuard(gate.peer(),SystemClock.elapsedRealtime(),true);
   // Diagnostic failure never clears the durable START_INTENT fence.
   journal.edit().putString("phase",gate.phase().name()).apply();
  }
 }
 private static final Runnable ticker=new Runnable(){public void run(){synchronized(OfficialOtaBridge.class){
  String peer=MiniTransfer.otaConnection();long now=SystemClock.elapsedRealtime();bindCurrent(peer,now);if(gate!=null)gate.tick(peer,now);if(recovery!=null)recovery.observe(peer,now);settle();exportStatus();
  if(gate!=null){for(int type:preflightPoll.due(gate.phase()==OfficialOtaGate.Phase.ARMED&&peer.equals(gate.peer()),foreground,now,t->gate.queryPending(t,now))){
   try{sendReadOnly(peer,type);}catch(Exception e){gate.fail("armed read-only refresh failed");settle();break;}
  }}
 }MAIN.postDelayed(this,1000);}};
 /** null means this profile is not installed. Every active-profile decision is final. */
 public static synchronized Boolean allowQueue(Object message){
  if(!enabled())return null;if(!initialized||gate==null){try{Object biz0=NavReflect.field(message,"c");return !(biz0 instanceof Enum)||!"MARS_FOTA".equals(((Enum<?>)biz0).name());}catch(Exception e0){return false;}}
  try{
   Object biz=NavReflect.field(message,"c");if(!(biz instanceof Enum))return false;String name=((Enum<?>)biz).name();
   if(!"MARS_FOTA".equals(name))return !busy()||!INTERACTIVE.contains(name);
   String current=MiniTransfer.otaConnection();Object destination=NavReflect.field(message,"b"),payload=NavReflect.field(message,"e");
   if(!(destination instanceof String)||!destination.equals(current)||!(payload instanceof byte[]))throw new IllegalArgumentException();
   long now=SystemClock.elapsedRealtime();bindCurrent(current,now);
   byte[] frame=((byte[])payload).clone();OtaFrame decoded=OtaFrame.decode(frame);int type=decoded.type;tx[type]++;
   // Detach vendor-owned input array before validation and queue submission.
   java.lang.reflect.Field field=message.getClass().getDeclaredField("e");field.setAccessible(true);field.set(message,frame);
   trace("out",decoded,now);
   String before=gate.phase()+" "+gate.preflight(now)+" "+gate.idleEvidence(now)+" foreground="+foreground+" service="+OtaService.alive();
   boolean allowed=gate.outbound(current,frame,now,foreground,OtaService.alive());
   if(!allowed){blocked++;note="Send blocked by the guard: "+gate.error();if(firstReject.isEmpty()){
    Object modeValue=decoded.json instanceof Map?((Map<?,?>)decoded.json).get("Mode"):null;
    firstReject="First block: type="+type+" Mode="+(modeValue instanceof Number?modeValue:"n/a")+" fields="+(decoded.json instanceof Map?((Map<?,?>)decoded.json).size():-1)+" binary="+decoded.binary.length+" "+before+" reason="+gate.error();
   }}
   settle();return allowed;
  }catch(Exception e){blocked++;gate.fail("SDK message shape/peer invalid");settle();return false;}
 }
 public static synchronized boolean allowFile(){return !enabled()||initialized&&!busy();}
 /** Synchronous observation precedes Flutter scheduling; never swallows events. */
 public static synchronized void observe(String kind,Map<?,?> data){
  if(!enabled()||!initialized||data==null)return;
  try{
   if("messageReceived".equals(kind)){
    Object raw=data.get("message");if(!(raw instanceof Map))return;Map<?,?> m=(Map<?,?>)raw;if(HostBusiness.id(m.get("businessId"))!=9)return;
    Object p=m.get("deviceId"),b=m.get("payload");String current=MiniTransfer.otaConnection();
    if(!(p instanceof String)||!p.equals(current)||!(b instanceof byte[])||((byte[])b).length>8192)return;
    long now=SystemClock.elapsedRealtime();bindCurrent(current,now);byte[] bytes=((byte[])b).clone();OtaFrame decoded=OtaFrame.decode(bytes);rx[decoded.type]++;gate.inbound(current,bytes,now);trace("in",decoded,now);settle();
   }
  }catch(Exception e){if(gate!=null){gate.fail("invalid official incoming event");settle();}}
 }
 static synchronized void serviceLost(){if(enabled()&&gate!=null&&gate.active()){gate.fail("foreground service lost");settle();}}
 static synchronized void cancel(){epoch++;if(gate!=null&&!pending){gate.revoke();armed=false;settle();note="Unused authorization revoked. Nothing started.";}}
 private static OtaPackage freeze()throws IOException{
  File root=app.getFilesDir();File[] dirs={new File(root,"ota/"+OtaPackage.DIRECTORY),new File(root.getParentFile(),"app_flutter/ota/"+OtaPackage.DIRECTORY)};File only=null;
  for(File d:dirs)if(d.exists()){if(only!=null)throw new IOException("ambiguous directory");only=d;}
  if(only==null)throw new IOException("not prepared");return OtaPackage.freezeDirectory(only.toPath());
 }
 private static void inspect(){
  final String peer;final long generation;
  synchronized(OfficialOtaBridge.class){
   if(pending||armed||checking||!foreground){note="Read-only pre-check not possible right now; not authorized.";return;}
   peer=MiniTransfer.connected();if(peer.isEmpty()){note="Exactly one pair of glasses must be connected.";return;}
   checking=true;generation=++epoch;note="Checking the official download folder (read-only). Nothing is authorized or sent.";
  }
  new Thread(()->{boolean ok=false;try{freeze();ok=true;}catch(Exception ignored){}final boolean valid=ok;
   MAIN.post(()->{synchronized(OfficialOtaBridge.class){checking=false;
    if(generation!=epoch||pending||armed||!foreground||!peer.equals(MiniTransfer.connected())||!valid){note="Folder or connection check failed; not authorized.";settle();return;}
    try{bindCurrent(peer,SystemClock.elapsedRealtime());sendReadOnly(peer,1);sendReadOnly(peer,2);sendReadOnly(peer,11);note="Official folder "+OtaPackage.PIN_COUNT+"/"+OtaPackage.PIN_COUNT+" verified. Version/battery/idle queries sent; waiting for the glasses to answer. Authorization is still 0.";}
    catch(Exception e){note="Folder verified, but the read-only queries could not be sent; not authorized.";}settle();
   }});
  },"TurboIO-official-ota-inspect").start();
 }
 private static void authorize(String token){
  final String peer;final long generation;
  synchronized(OfficialOtaBridge.class){
   if(!OtaPackage.TOKEN.equals(token)||pending||armed||checking||!foreground){note="Authorization conditions not met (check the phrase you typed).";return;}
   if(gate==null||!gate.readyToArm(SystemClock.elapsedRealtime())){note="Run the read-only pre-check first and wait until version, battery and idle are all true.";return;}
   peer=MiniTransfer.connected();if(peer.isEmpty()){note="Exactly one pair of glasses must be connected.";return;}
   // Service startup is asynchronous; grant only after it reports ready.
   try{app.startForegroundService(new Intent(app,OtaService.class));}catch(RuntimeException e){note="The foreground service could not start; not authorized.";return;}
   checking=true;generation=++epoch;note="Re-checking the official folder and freezing all "+OtaPackage.PIN_COUNT+" files; not authorized yet.";
  }
  new Thread(()->{
   OtaPackage frozen=null;try{frozen=freeze();}catch(Exception ignored){}final OtaPackage result=frozen;
   MAIN.post(()->{synchronized(OfficialOtaBridge.class){checking=false;
    if(generation!=epoch||!foreground||pending||!peer.equals(MiniTransfer.connected())||result==null||!OtaService.alive()||!gate.readyToArm(SystemClock.elapsedRealtime())){note="Folder, connection, service or fresh pre-check failed; not authorized.";OtaService.finish();return;}
    String owner="official-ota-"+UUID.randomUUID();if(!MiniTransfer.acquireMessages(owner)){note="Another task is still running; not authorized.";OtaService.finish();return;}
    lease=owner;bindCurrent(peer,SystemClock.elapsedRealtime());gate.arm(result,peer,token,SystemClock.elapsedRealtime());armed=true;
    note="Authorization: 1. Go back to the official update page and tap install ONCE. Valid 15 minutes; leaving the app revokes it.";
   }});
  },"TurboIO-official-ota-freeze").start();
 }
 static synchronized String status(){String counts="\nGUARD-07 (1.0.30 port) · pre-check valid 2 min · "+firstReject;for(int i=1;i<tx.length;i++)if(tx[i]+rx[i]>0)counts+="\ntype"+i+" out="+tx[i]+" in="+rx[i];
  return "ANDROID 1.0.30 · OFFICIAL-OTA-GUARD\n"+note+"\nCandidate: "+OtaPackage.NAME+"\nAuthorization: "+(armed?"1":"0")+" · Result protection: "+(pending?"PENDING CHECK":"not started")+"\n"+(gate==null?"not ready":"Stage: "+gate.phase()+"\n"+gate.preflight(SystemClock.elapsedRealtime())+"\nChunks verified "+gate.chunks()+" · AP covered "+gate.covered()+" / "+OtaPackage.AP_SIZE+"\n"+gate.error())+"\nBlocked: "+blocked+counts+"\n"+(feed==null?"source not started":feed.status())+"\n"+(recovery==null?"":recovery.status(SystemClock.elapsedRealtime()));
 }
 private static void exportStatus(){try{String text=status()+"\nRead-only timeline (last 32, no device identity or firmware content)\n"+String.join("\n",trace);if(text.equals(lastExport))return;File root=app.getExternalFilesDir(null);if(root==null)return;File tmp=new File(root,"vi-installer-status.tmp"),dest=new File(root,"vi-installer-status.txt");try(FileOutputStream out=new FileOutputStream(tmp)){out.write(text.getBytes(StandardCharsets.UTF_8));out.getFD().sync();}if(tmp.renameTo(dest))lastExport=text;}catch(Exception ignored){}}
 static void show(Activity a){init(a);foreground=true;EditorialUI.Screen s=new EditorialUI.Screen(a,"Install Vietnamese interface");
  s.body.addView(EditorialUI.text(a,"Experimental firmware: Strix OS 1.0.7.15 with Vietnamese in the Polski language slot. The official app does the check, download, unpacking and transfer; this guard only lets through messages that match the reviewed package byte for byte. First install on Android app 1.0.30 is untested. Keep the glasses on English during the install, battery 50%+, phone on this screen and plugged in.",15,EditorialUI.INK));
  TextView label=EditorialUI.text(a,status(),14,EditorialUI.LIME);s.body.addView(label);
  EditorialUI.button(a,s.body,"1 · Offer the package to the official updater (15 min, download only)",false,()->{if(pending||armed||feed==null){EditorialUI.notice(a,"Finish the result protection or revoke the authorization first.");return;}DocumentPicker.pick(a,OtaPackage.ZIP_SIZE,b->{new Thread(()->{try{feed.arm(b);note="Source open. Go to the official update page and download. Do NOT install yet.";}catch(Exception e){note="That file is not the reviewed package; source stays closed.";}},"VI-official-source").start();});});
  EditorialUI.button(a,s.body,"2 · Read-only pre-check (no authorization, no flashing)",false,OfficialOtaBridge::inspect);
  EditorialUI.button(a,s.body,"3 · Verify folder and allow ONE install",false,()->{EditText input=new EditText(a);input.setSingleLine(true);input.setHint(OtaPackage.TOKEN);new AlertDialog.Builder(a).setTitle("One-time authorization (does not start anything)").setMessage("Run the pre-check first. Glasses idle, battery 50%+, glasses language English. You understand this is experimental and can damage the glasses. Type "+OtaPackage.TOKEN+", then go back to the official update page and tap install once. Keep the phone in the foreground and powered.").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Authorize",(d,w)->authorize(input.getText().toString().trim())).show();});
  EditorialUI.button(a,s.body,"Revoke unused authorization / close source",false,()->{cancel();if(feed!=null)feed.disarm();});
  EditorialUI.button(a,s.body,"Back to the official app",false,()->s.dialog.dismiss());
  s.body.addView(EditorialUI.text(a,"Verified chunks only mean outgoing data matched the package, not that the glasses received or installed it. Nothing is ever re-sent automatically after a disconnect or error. After the update, wait for the glasses to restart on their own, then check: "+OtaPackage.MARKER+".",13,EditorialUI.MUTED));
  EditorialUI.button(a,s.body,"Glasses restarted and are home: allow read-only check",false,()->EditorialUI.confirm(a,"Has the update finished and are the glasses on the home screen?","If the glasses are still updating, black, or you are unsure, do NOT confirm. Nothing is reset or re-flashed; this only queries the same glasses.",OfficialOtaBridge::readback));
  EditorialUI.button(a,s.body,"Checked the glasses: release result protection",false,()->EditorialUI.confirm(a,"Checked the same glasses ("+OtaPackage.MARKER+") and other features?","Needs a fresh read-back and idle reply first. The version number is the same before and after, so it cannot prove the install. This only releases protection; it never retries.",OfficialOtaBridge::release));
  Runnable refresh=new Runnable(){public void run(){if(!s.dialog.isShowing())return;label.setText(status());MAIN.postDelayed(this,500);}};MAIN.post(refresh);s.dialog.setOnDismissListener(d->MAIN.removeCallbacks(refresh));
 }
 private static synchronized void readback(){
  String peer=MiniTransfer.otaConnection();long now=SystemClock.elapsedRealtime();
  if(!pending||recovery==null||!recovery.confirmHome("HOME",peer,now)||!recovery.allowed(peer,now)){note="Wait for the minimum protection time and a stable connection to the same glasses; nothing queried.";return;}
  try{sendReadOnly(peer,1);sendReadOnly(peer,11);note="Read-only check sent. Still needs the glasses' reply and your own check on the lens.";}catch(Exception e){note="Read-only check could not be sent; protection stays on.";}
 }
 private static void sendReadOnly(String peer,int type)throws Exception{
  if(type!=1&&type!=2&&type!=11)throw new IllegalArgumentException("not read only");
  Object manager=NavReflect.field(NavReflect.type(HostAbi.manager()),"h"),biz=NavReflect.call(NavReflect.type(HostAbi.business()),"valueOf","MARS_FOTA"),priority=NavReflect.call(NavReflect.type(HostAbi.priority()),"valueOf","NORMAL");
  Object message=NavReflect.make(HostAbi.message(),OtaFrame.encode(type,null,null),UUID.randomUUID().toString(),peer,biz,null,priority,false,false,null,null);
  Object callback=NavReflect.proxy("kotlin.jvm.functions.Function2",(name,args)->{});NavReflect.call(manager,HostAbi.send(),message,callback);
 }
 private static synchronized void release(){
  String peer=MiniTransfer.otaConnection();long now=SystemClock.elapsedRealtime();
  if(!pending||recovery==null||!recovery.allowed(peer,now)||!gate.freshBoot(now)||!hashPeer(peer).equals(savedPeer)){note="Missing a fresh read-back from the same glasses or your confirmation; protection stays on.";return;}
  if(!journal.edit().putBoolean("pending",false).putString("phase","USER_INSPECTED_TEST").commit()){note="Could not save the record; protection stays on.";return;}
  pending=false;armed=false;recovery=null;gate=newGate();gate.bind(peer);MiniTransfer.releaseMessages(lease);lease="";OtaService.finish();note="Your check is recorded. Authorization 0; nothing will install again automatically.";
 }
}
