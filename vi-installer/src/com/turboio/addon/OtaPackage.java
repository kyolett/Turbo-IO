package com.turboio.addon;

import java.io.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;

/** The one reviewed candidate: Strix OS 1.0.7.15 with the Vietnamese interface in the Polski slot
 * (built by vietnamese-ui/build_vi.py), for RayNeo AI Android 1.0.30. Not an arbitrary firmware loader.
 * Values between the GENERATED markers come from vi-installer/tools/pins.py; do not edit by hand. */
final class OtaPackage {
 static final String VERSION="Strix OS 1.0.7.15", NAME="CROWN2-VI · Vietnamese UI + Now Playing card";
 /** One-time authorization phrase typed by the user; also the feed/gate candidate token. */
 static final String TOKEN="CROWN2VI", CODE="CROWN2-VI";
 /** Glasses versions this candidate may be offered over (same version: data-only change). */
 static final List<String> BASES=Arrays.asList("Strix OS 1.0.7.15");
 static final List<String> BASE_CODES=Arrays.asList("01.00.07.0015");
 static final String FEED_VERSION="0100070015", DIRECTORY="Strix_OS_1.0.7.15";
 /** What the user checks on the lens before releasing the result guard. */
 static final String MARKER="Vietnamese text when the glasses language is Polski, and a Now Playing card on the dashboard";
 static final int FEED_CODE=100070015;
 /** Unpacked members of the 1.0.7.15 package total about 20.4 MB (TVP2 used a 19 MB cap). */
 static final int EXPANDED_LIMIT=24000000;
 // GENERATED-BEGIN
 static final int ZIP_SIZE=10637612, AP_SIZE=9411272;
 static final String ZIP_SHA="ffcb6178e2806897e2aec9844c258cdac102327b2c3e96bf3cb823dec98a1454";
 static final String AP_SHA="eb83ebdb432e39333b5e30e7585c38b820ee290efe24e1c73a1aa63f57b75967";
 // Restoring the AP row to the stock values must reproduce the stock 1.0.7.15 manifest exactly.
 private static final int STOCK_AP_SIZE=9193116;
 private static final String STOCK_AP_MD5="4208a2a46238747541c565f06e75179c";
 private static final String STOCK_MANIFEST="6f384f752410c7c3df633b955c23873a558ab924e0bc02fc3825421cc9d253ff";
 // Every member except nuttx_ap.bin and OtaFileInfo.json is byte-identical to stock 1.0.7.15.
 private static final String[] PINS={
  "OtaFileInfo.json 2754 ffddf18ccc53284bc1a6601f95abf300ddcda6dab6c4430e6bfe997f5a1be831",
  "amap_rtos_sdk 775548 a14c47776864b5786bf61e4c37e159259c8d7c9b94ad6664e4526eadc445574a",
  "bt_controller.bin 613996 180613fd6999479576e11fe30fba8e40b753c07fe14e641b7b643223cfadcf8b",
  "cb_fw_venus.bin 114592 8799f12071bdac082218e3601c24ab0989275fc2f7db74e37b8314a225c2cf7d",
  "com.rayneo.gold_miner.rnp 261696 a3d9eaad28b2685f2b8a5a1e61eb815ac51e322fcd8692ef08df30ebf75087c7",
  "com.rayneo.mini_block.rnp 175680 90ac95306e95fad36a7e102db5c34203f1dc871689db24bf546ba8a3f5f269a2",
  "com.rayneo.virtual_pet.rnp 284224 e882ff9ae73380f92723cc918a1af0ed3e398e0332b7c0ece612f8be63567e8b",
  "fac_test_img.bin 1821552 18eb0901c3e0daeae48dd5f015252b6931ea7368f0160c2c985c4e74296d17eb",
  "images.bin 450307 7dbcdb1ea6d299e22d162b83090425490cdbf5539334faefbbc3055bbd0cf820",
  "lotties.bin 757200 1a8df3b76a77d306f77e323b539f8531d99a52173634bacedca5c0e497b6b537",
  "nuttx_ap.bin 9411272 eb83ebdb432e39333b5e30e7585c38b820ee290efe24e1c73a1aa63f57b75967",
  "nuttx_apc1.bin 1443144 9ab171cfffeaaa1a3f2bbad1e754cfaf62b78778e3ae94283426e1b7a80d7184",
  "nuttx_audio.bin 1461920 549a72c032595e3829da7d63b7e1fd13cceda1a55dfefa7a7cad02db5a9b42ab",
  "nuttx_bth.bin 1279220 854278b7808d7b3f76147ea29e23b0d92186fb81e427590a916ca312f63c697b",
  "nuttx_ota.bin 537364 51c0b72e186474a629dc4279a3a92d28f3fd574818cd6abea6a753f684d1e4e2",
  "ota_installer_progress.bin 5616 6fd65d296a667e1a7d94ec129adfd26458a4008ef403b331f855192c36eb3e3f",
  "pil_algo_up_demo_nand.dll 504388 e266726fe055ac6ec6f785a9440e8da7421402f2b4d3d7889039ad9b94e119c2",
  "pil_algo_vad_demo.dll 433452 73aefde9d0b7ef83453ba3c6b8491cc6df2393399fdd901ecd6ff5ff85012f61",
  "pil_algo_wakeup_dll_nand.dll 287560 d1594cb8658b228e52c2606d02f1eab696d35a11ed42ddcb725e76a745f5550f",
  "smf.json 23556 43998e7acf06c8f9bc39635655d79120b7061a46f7b23f791f8699536f81836d"};
 // GENERATED-END
 static final int PIN_COUNT=PINS.length;
 private final Map<String,byte[]> members;
 private OtaPackage(Map<String,byte[]> members){this.members=members;}
 static String hash(String algorithm,byte[] bytes){try{byte[] h=MessageDigest.getInstance(algorithm).digest(bytes);StringBuilder out=new StringBuilder();for(byte v:h)out.append(String.format(Locale.ROOT,"%02x",v&255));return out.toString();}catch(Exception e){throw new IllegalStateException("digest unavailable");}}
 static OtaPackage verify(byte[] zip)throws IOException{
  if(zip==null||zip.length!=ZIP_SIZE||!ZIP_SHA.equals(hash("SHA-256",zip)))throw new IOException("Only the reviewed "+CODE+" ZIP is accepted; size or SHA-256 differs");
  Map<String,String[]> pins=new HashMap<>();for(String line:PINS){String[] p=line.split(" ");pins.put(p[0],p);}
  Map<String,byte[]> files=new HashMap<>();int total=0;
  try(ZipInputStream in=new ZipInputStream(new ByteArrayInputStream(zip))){ZipEntry e;while((e=in.getNextEntry())!=null){String[] p=pins.get(e.getName());if(p==null||e.isDirectory()||files.containsKey(e.getName()))throw new IOException("ZIP member");int size=Integer.parseInt(p[1]);byte[] data=new byte[size];int at=0,n;while(at<size&&(n=in.read(data,at,size-at))!=-1)at+=n;if(at!=size||in.read()!=-1||!p[2].equals(hash("SHA-256",data)))throw new IOException("member size/hash");total+=size;if(total>EXPANDED_LIMIT)throw new IOException("expanded budget");files.put(e.getName(),data);in.closeEntry();}}
  if(files.size()!=PINS.length)throw new IOException("missing member");
  try{List<Object> rows=BoundedJson.list(BoundedJson.read(files.get("OtaFileInfo.json")));if(rows.size()!=PINS.length-1)throw new IllegalArgumentException();Set<String> found=new HashSet<>();
   for(Object value:rows){Map<String,Object> row=BoundedJson.map(value);BoundedJson.keys(row,"Name","Size","Md5","BurnMode","BurnAddr","BurnPath");String name=BoundedJson.text(row.get("Name"),64);byte[] bytes=files.get(name);if(bytes==null||name.equals("OtaFileInfo.json")||!found.add(name)||BoundedJson.number(row.get("Size"),1,AP_SIZE)!=bytes.length||!hash("MD5",bytes).equals(row.get("Md5")))throw new IllegalArgumentException();if(name.equals("nuttx_ap.bin")){row.put("Size",STOCK_AP_SIZE);row.put("Md5",STOCK_AP_MD5);}}
   // Restoring just AP size/MD5 must reproduce the original manifest exactly,
   // including all original row order, burn paths, addresses and burn modes.
   if(!STOCK_MANIFEST.equals(hash("SHA-256",BoundedJson.canonical(rows))))throw new IllegalArgumentException();
  }catch(RuntimeException e){throw new IOException("manifest/AP-only mismatch");}
  return new OtaPackage(files);
 }
 Object manifest(){return BoundedJson.read(members.get("OtaFileInfo.json"));}
 // Read-only preparation evidence, NOT a transfer-session or installation claim.
 static void verifyDirectory(java.nio.file.Path directory)throws IOException{
  freezeDirectory(directory);
 }
 // Snapshot checked bytes into private memory; outgoing official slices must
 // equal this snapshot even if the vendor's directory is replaced afterward.
 static OtaPackage freezeDirectory(java.nio.file.Path directory)throws IOException{
  if(java.nio.file.Files.isSymbolicLink(directory)||!java.nio.file.Files.isDirectory(directory,java.nio.file.LinkOption.NOFOLLOW_LINKS))throw new IOException("directory unavailable");
  Set<String> expected=new HashSet<>();for(String line:PINS)expected.add(line.split(" ")[0]);
  try(java.nio.file.DirectoryStream<java.nio.file.Path> list=java.nio.file.Files.newDirectoryStream(directory)){
   for(java.nio.file.Path p:list)if(!expected.remove(p.getFileName().toString()))throw new IOException("unexpected member");
  }if(!expected.isEmpty())throw new IOException("missing member");
  Map<String,byte[]> frozen=new HashMap<>();
  for(String line:PINS){String[] pin=line.split(" ");java.nio.file.Path p=directory.resolve(pin[0]);
   java.nio.file.attribute.BasicFileAttributes before=java.nio.file.Files.readAttributes(p,java.nio.file.attribute.BasicFileAttributes.class,java.nio.file.LinkOption.NOFOLLOW_LINKS);
   int size=Integer.parseInt(pin[1]);if(!before.isRegularFile()||before.size()!=size)throw new IOException("member type/size");
   byte[] bytes=new byte[size];java.nio.ByteBuffer target=java.nio.ByteBuffer.wrap(bytes);
   Set<java.nio.file.OpenOption> options=new HashSet<>();options.add(java.nio.file.StandardOpenOption.READ);options.add(java.nio.file.LinkOption.NOFOLLOW_LINKS);
   try(java.nio.channels.SeekableByteChannel in=java.nio.file.Files.newByteChannel(p,options)){
    while(target.hasRemaining())if(in.read(target)<0)throw new IOException("short file");
    if(in.read(java.nio.ByteBuffer.allocate(1))!=-1)throw new IOException("file grew");
   }
   java.nio.file.attribute.BasicFileAttributes after=java.nio.file.Files.readAttributes(p,java.nio.file.attribute.BasicFileAttributes.class,java.nio.file.LinkOption.NOFOLLOW_LINKS);
   if(!java.util.Objects.equals(before.fileKey(),after.fileKey())||!before.lastModifiedTime().equals(after.lastModifiedTime())||after.size()!=size||!pin[2].equals(hash("SHA-256",bytes)))throw new IOException("member changed/hash");
   frozen.put(pin[0],bytes);
  }
  return new OtaPackage(frozen);
 }
 int size(String name){byte[] b=members.get(name);if(b==null||name.equals("OtaFileInfo.json"))throw new IllegalArgumentException("payload not allowed");return b.length;}
 byte[] slice(String name,int start,int size){int length=size(name);if(start<0||size<1||size>51200||start>length-size)throw new IllegalArgumentException("slice bounds");return Arrays.copyOfRange(members.get(name),start,start+size);}
}
