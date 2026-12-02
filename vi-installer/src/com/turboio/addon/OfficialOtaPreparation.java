package com.turboio.addon;
import android.app.*;import android.content.*;import android.os.*;import android.widget.*;
import java.io.*;import java.util.concurrent.atomic.AtomicInteger;

/** DRY-RUN profile (adapted from Turbo IO OFFICIAL-OTA-PREPARE-01): the official app may check, download and unpack
 * the package, but every firmware send except read-only queries is blocked permanently. This build cannot flash. */
public final class OfficialOtaPreparation {
 private static Boolean mode;private static Context app;private static OfficialOtaFeed feed;
 private static volatile String note="Dry run: only checks the official update check, download and unpacking. This build cannot flash the glasses.";
 private static volatile String directoryResult="Official download folder: not checked yet";
 private static boolean reporting;
 private static final AtomicInteger blocked=new AtomicInteger(),reads=new AtomicInteger();
 private static final AtomicInteger[] types=new AtomicInteger[12];
 static{for(int i=0;i<types.length;i++)types[i]=new AtomicInteger();}
 public static synchronized boolean enabled(){
  if(mode!=null)return mode;
  // Fail closed: if the profile cannot be read, act as the dry run (blocks all firmware sends).
  try{Object c=Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);if(!(c instanceof Context))return true;app=((Context)c).getApplicationContext();
   String[] files=app.getAssets().list("turboio");mode=files!=null&&java.util.Arrays.asList(files).contains("official-ota-preparation.txt");
  }catch(Exception e){return true;}return mode;
 }
 static synchronized void init(Context c){if(!enabled()||feed!=null)return;app=c.getApplicationContext();
  if(!HostAbi.matches()){note="This app is not RayNeo AI 1.0.30; the local source stays off.";return;}
  try{OfficialOtaFeed f=new OfficialOtaFeed(SystemClock::elapsedRealtime,OfficialOtaPreparation::enabled);f.start(18794);feed=f;}
  catch(Exception e){note="Local source could not start; flashing stays blocked.";}
  if(!reporting){reporting=true;Handler h=new Handler(Looper.getMainLooper());h.post(new Runnable(){String last="";public void run(){String value=status();if(!value.equals(last)){exportStatus(value);last=value;}h.postDelayed(this,2000);}});}
 }
 /** null: not this profile. Otherwise MARS_FOTA messages pass only if they are read-only queries. */
 public static Boolean allowQueue(Object message){if(!enabled())return null;
  try{Object biz=NavReflect.field(message,"c");if(!(biz instanceof Enum)){blocked.incrementAndGet();return false;}
   if(!"MARS_FOTA".equals(((Enum<?>)biz).name()))return null;
   Object payload=NavReflect.field(message,"e");boolean ok=payload instanceof byte[]&&OtaFrame.readOnly((byte[])payload);
   if(ok)reads.incrementAndGet();else{blocked.incrementAndGet();if(payload instanceof byte[])try{int t=OtaFrame.decode((byte[])payload).type;if(t<types.length)types[t].incrementAndGet();}catch(RuntimeException ignored){}}
   return ok;
  }catch(Exception e){blocked.incrementAndGet();return false;}
 }
 static String status(){String counts="";for(int i=1;i<types.length;i++)if(types[i].get()>0)counts+=" type"+i+"="+types[i].get();return "ANDROID 1.0.30 · DRY RUN (cannot flash)\n"+note+"\n"+(feed==null?"Local source not started":feed.status())+"\nSend isolation: permanently on (this build has no authorization)\nRead-only allowed: "+reads.get()+" · blocked: "+blocked.get()+counts+"\nCandidate: "+OtaPackage.NAME+"\n"+directoryResult;}
 private static void exportStatus(String text){try{File root=app.getExternalFilesDir(null);if(root==null)return;File tmp=new File(root,"vi-dryrun-status.tmp"),dest=new File(root,"vi-dryrun-status.txt");try(FileOutputStream out=new FileOutputStream(tmp)){out.write(text.getBytes("UTF-8"));out.getFD().sync();}tmp.renameTo(dest);}catch(Exception ignored){}}
 private static void checkDirectory(){directoryResult="Official download folder: checking (read-only)";new Thread(()->{
  File root=app.getFilesDir();File[] candidates={new File(root,"ota/"+OtaPackage.DIRECTORY),new File(root.getParentFile(),"app_flutter/ota/"+OtaPackage.DIRECTORY)};int found=0,valid=0;
  for(File dir:candidates)if(dir.exists()){found++;try{OtaPackage.verifyDirectory(dir.toPath());valid++;}catch(Exception ignored){}}
  directoryResult=valid==1&&found==1?"Official download folder: all "+OtaPackage.PIN_COUNT+" files match the reviewed package (disk only; nothing was flashed)":"Official download folder: found "+found+", matching "+valid+"; not confirmed yet";
 },"VI-dryrun-folder").start();}
 static void show(Activity a){init(a);EditorialUI.Screen s=new EditorialUI.Screen(a,"Dry run · download only");
  s.body.addView(EditorialUI.text(a,"Uses the official update page, downloader, checksum and unpacking. Every firmware start/manifest/data message is blocked, so this build can never flash the glasses.",15,EditorialUI.INK));
  TextView status=EditorialUI.text(a,status(),14,EditorialUI.LIME);s.body.addView(status);
  EditorialUI.button(a,s.body,"Pick the Vietnamese ZIP and offer it for 15 min",true,()->{if(feed==null){EditorialUI.notice(a,"Local source is not ready.");return;}DocumentPicker.pick(a,OtaPackage.ZIP_SIZE,bytes->{note="Checking the file; download not offered yet";new Thread(()->{try{feed.arm(bytes);note="File verified. Go to the official app: glasses settings → software update, check and download. Do not install.";}catch(Exception e){note="That file is not the reviewed package; nothing offered.";}},"VI-dryrun-arm").start();});});
  EditorialUI.button(a,s.body,"Close the update source",false,()->{if(feed!=null)feed.disarm();note="Source closed. Send isolation remains permanently on.";});
  EditorialUI.button(a,s.body,"After downloading: check the official folder (read-only)",false,OfficialOtaPreparation::checkDirectory);
  EditorialUI.button(a,s.body,"Back to the official app",false,()->s.dialog.dismiss());
  s.body.addView(EditorialUI.text(a,"A download is not the same as unpacking, and unpacking is not flashing. The folder check confirms exactly what the official app prepared.",13,EditorialUI.MUTED));
  Handler h=new Handler(Looper.getMainLooper());Runnable tick=new Runnable(){public void run(){if(!s.dialog.isShowing())return;status.setText(status());h.postDelayed(this,500);}};h.post(tick);s.dialog.setOnDismissListener(d->h.removeCallbacks(tick));
 }
}
