package com.turboio.addon;
import java.nio.file.*;import java.util.*;import java.util.concurrent.atomic.*;import java.net.*;

/** The only candidate: Strix OS 1.0.7.15 with Vietnamese in the Polski slot, over stock 1.0.7.15.
 * usage: VietnameseCandidateTest CANDIDATE.zip [ZIP-that-must-be-refused ...] (adapted from Turbo IO Tvp2CandidateTest) */
public final class VietnameseCandidateTest {
 static int n;static long now=1000;
 static void ok(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 interface Work{void run()throws Exception;}static void rejects(Work w){n++;try{w.run();throw new AssertionError("expected rejection "+n);}catch(Exception expected){}}
 static byte[] f(int t,Object j){return OtaFrame.encode(t,j,null);}
 static Object version(String os){return OtaFrame.object("OsVersion",os,"OtaValidationState","idle","OtaValidationConfirmed",true,"PackageTypes",Arrays.asList("files"));}
 static void read(OfficialOtaGate g,int type,Object req,Object reply){ok(g.outbound("peer",f(type,req),now++,true,true));g.inbound("peer",f(type,reply),now++);}
 static void preflight(OfficialOtaGate g,String os){read(g,1,null,version(os));read(g,2,null,OtaFrame.object("BatteryLevel",80));read(g,3,OtaFrame.object("OtaSize",OtaPackage.ZIP_SIZE),OtaFrame.object("Result",true));read(g,11,null,OtaFrame.object("Result",true));}
 public static void main(String[] args)throws Exception{
  ok("CROWN2VI".equals(OtaPackage.TOKEN)&&"CROWN2-VI".equals(OtaPackage.CODE)&&OtaPackage.PIN_COUNT==20&&"Strix OS 1.0.7.15".equals(OtaPackage.VERSION));
  ok("1.0.30".equals(HostAbi.VERSION)&&"com.ffalconxr.mercury.coreconnect.v0".equals(HostAbi.message())&&"v".equals(HostAbi.send())&&"i".equals(HostAbi.list()));
  byte[] zip=Files.readAllBytes(Paths.get(args[0]));
  OtaPackage pkg=OtaPackage.verify(zip);
  ok(pkg.size("nuttx_ap.bin")==OtaPackage.AP_SIZE&&OtaPackage.AP_SIZE==9206244&&pkg.size("bt_controller.bin")==613996);
  ok(BoundedJson.list(pkg.manifest()).size()==19);
  rejects(()->pkg.size("OtaFileInfo.json"));
  // Anything else (e.g. the unmodified stock 1.0.7.15 package) is refused.
  for(int i=1;i<args.length;i++){byte[] other=Files.readAllBytes(Paths.get(args[i]));rejects(()->OtaPackage.verify(other));}
  byte[] flipped=zip.clone();flipped[zip.length/2]^=1;rejects(()->OtaPackage.verify(flipped));
  byte[] shorter=Arrays.copyOf(zip,zip.length-1);rejects(()->OtaPackage.verify(shorter));

  // Preflight only from stock 1.0.7.15; any other OS version keeps the gate locked.
  for(String base:OtaPackage.BASES){OfficialOtaGate g=new OfficialOtaGate(p->true);g.bind("peer");preflight(g,base);ok(g.readyToArm(now));g.arm(pkg,"peer",OtaPackage.TOKEN,now++);ok(g.phase()==OfficialOtaGate.Phase.ARMED);}
  for(String other:new String[]{"Strix OS 1.0.6.11","Strix OS 1.0.5.5","Strix OS 1.0.7.16"}){OfficialOtaGate g=new OfficialOtaGate(p->true);g.bind("peer");preflight(g,other);ok(!g.readyToArm(now));}
  OfficialOtaGate wrong=new OfficialOtaGate(p->true);wrong.bind("peer");preflight(wrong,"Strix OS 1.0.7.15");rejects(()->wrong.arm(pkg,"peer","TVP2",now++));rejects(()->wrong.arm(pkg,"peer","vietnamese",now++));
  // Low battery keeps it locked.
  OfficialOtaGate low=new OfficialOtaGate(p->true);low.bind("peer");read(low,1,null,version("Strix OS 1.0.7.15"));read(low,2,null,OtaFrame.object("BatteryLevel",49));read(low,3,OtaFrame.object("OtaSize",OtaPackage.ZIP_SIZE),OtaFrame.object("Result",true));read(low,11,null,OtaFrame.object("Result",true));ok(!low.readyToArm(now));
  // Post-install readback: same version string, so a fresh boot is only evidence; the lens check stays manual.
  OfficialOtaGate boot=new OfficialOtaGate(p->true);boot.bind("peer");
  read(boot,1,null,version("Strix OS 1.0.6.11"));read(boot,11,null,OtaFrame.object("Result",true));ok(!boot.freshBoot(now));
  read(boot,1,null,version("Strix OS 1.0.7.15"));read(boot,11,null,OtaFrame.object("Result",true));ok(boot.freshBoot(now));

  // Feed answers only the 1.0.7.15 firmware query, with the Vietnamese archive.
  AtomicLong clock=new AtomicLong(1000);AtomicBoolean guard=new AtomicBoolean(true);
  try(OfficialOtaFeed feed=new OfficialOtaFeed(clock::get,guard::get)){
   int port=feed.start(0);feed.arm(zip);
   for(String code:new String[]{"01.00.07.0015","01.00.05.0005","01.00.07.0016"}){
    String q=OfficialOtaFeed.PATHS[0]+"?packageType=firmware&packageName=strix+OS&glassesType=S3&deviceType=android&versionCode="+code;
    OfficialOtaFeed.Reply r=feed.reply("GET "+q+" HTTP/1.1\r\nHost: 127.0.0.1:"+port+"\r\n\r\n");ok(r.code==200);
    Object data=BoundedJson.map(BoundedJson.read(r.body)).get("data");
    if(!code.equals("01.00.07.0015")){ok(data==null);continue;}
    Map<String,Object> meta=BoundedJson.map(data);
    ok(((Number)meta.get("versionCode")).intValue()==100070015&&"0100070015".equals(meta.get("versionName")));
    String path=new URI((String)meta.get("downloadUrl")).getRawPath();ok(path.endsWith("/Strix_OS_1.0.7.15.zip"));
    ok(Arrays.equals(zip,feed.reply("GET "+path+" HTTP/1.1\r\nHost: 127.0.0.1:"+port+"\r\n\r\n").body));
   }
  }
  System.out.println("Vietnamese UI candidate (host "+HostAbi.VERSION+"): "+n+" checks; package pins, base/target versions, feed. No device I/O.");
 }
}
