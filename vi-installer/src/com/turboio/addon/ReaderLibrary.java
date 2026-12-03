package com.turboio.addon;
import android.content.*;import org.json.*;import java.io.*;import java.nio.charset.*;import java.util.*;import java.util.concurrent.*;

/** Local-file book library: import PDF/EPUB/TXT, keep a shelf, stream to the glasses reader.
 * No network, no account — purely the user's own files. */
final class ReaderLibrary {
 static Context app;static final List<ReaderCodec.Book> books=new ArrayList<>();static String note="Import a PDF, EPUB or TXT file";static int first,speed=240;static boolean automatic,loading;static ReaderCodec.Book selected;static List<String> lines=Collections.emptyList();
 private static final ExecutorService IO=Executors.newSingleThreadExecutor();private static long generation;

 static void init(Context c){if(app!=null)return;app=c.getApplicationContext();speed=app.getSharedPreferences("turboio_reader",0).getInt("speed",240);ReaderBridge.init(app,ReaderLibrary::event);try{File f=new File(app.getFilesDir(),"reader-shelf.json");if(f.isFile())try(InputStream in=new FileInputStream(f)){parse(new JSONArray(ReaderCodec.utf8(readAll(in,2*1024*1024))));}}catch(Exception ignored){}}

 private static byte[] readAll(InputStream in,int cap)throws IOException{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(o.size()+n>cap)throw new IOException("too large");o.write(buf,0,n);}return o.toByteArray();}

 private static void parse(JSONArray rows)throws Exception{if(rows==null||rows.length()>1000)throw new IOException("shelf over 1000");List<ReaderCodec.Book> temp=new ArrayList<>();Set<String> ids=new HashSet<>();for(int i=0;i<Math.min(rows.length(),1000);i++){JSONObject j=rows.optJSONObject(i);if(j==null)continue;String id=j.optString("id","");if(id.isEmpty()||id.length()>160||!ids.add(id))continue;temp.add(new ReaderCodec.Book(id,j.optString("title","Untitled"),j.optString("author","Imported file"),temp.size()+1));}books.clear();books.addAll(temp);}

 static void save()throws Exception{JSONArray j=new JSONArray();for(ReaderCodec.Book b:books)j.put(new JSONObject().put("id",b.id).put("title",b.title).put("author",b.author));byte[] bytes=j.toString().getBytes(StandardCharsets.UTF_8);if(bytes.length>2*1024*1024)throw new IOException("shelf too large");atomic(new File(app.getFilesDir(),"reader-shelf.json"),bytes);}

 static void atomic(File f,byte[] b)throws IOException{android.util.AtomicFile a=new android.util.AtomicFile(f);FileOutputStream out=null;try{out=a.startWrite();out.write(b);a.finishWrite(out);}catch(IOException e){if(out!=null)a.failWrite(out);throw e;}}

 /** Import a PDF, EPUB or TXT file: extract text, validate pagination, store, add to the shelf. */
 static void importFile(String name,byte[] data,ReaderCodec.Book book)throws Exception{
  if(loading||ReaderBridge.active())throw new IOException("Finish the current reading first");
  byte[] text=ReaderImport.extract(name,data);
  String s=ReaderCodec.utf8(text);ReaderCodec.wrap(s);
  ReaderCodec.Book b=book;
  if(b==null){if(books.size()>=1000)throw new IOException("Library full (max 1000)");
   String title=(name==null||name.isBlank())?firstLine(s):ReaderImport.titleOf(name);
   b=new ReaderCodec.Book("local-"+UUID.randomUUID(),title,"Imported file",books.size()+1);books.add(b);}
  atomic(contentFile(b),text);save();if(selected!=null&&selected.id.equals(b.id))lines=Collections.emptyList();note="Saved “"+b.title+"”. Select it to send to the glasses.";
 }

 static void removeLocal(ReaderCodec.Book book){
  if(loading||ReaderBridge.active()||book==null||!book.id.startsWith("local-")){note="Can't remove now — stop reading first";return;}
  try{books.remove(book);int n=1;for(ReaderCodec.Book x:books)x.token=n++;contentFile(book).delete();save();if(first>=books.size())first=Math.max(0,(books.size()-1)/4*4);if(selected!=null&&selected.id.equals(book.id)){selected=null;lines=Collections.emptyList();}note="Removed “"+book.title+"”";}
  catch(Exception e){note="Remove failed; shelf unchanged";}
 }

 /** Build the current four-book shelf (placeholder covers, no network) and send it to the glasses. */
 static void send(int page){if(loading)return;if(page<0||page>books.size()||page%4!=0)return;cancelWeb();first=page;int n=1;for(ReaderCodec.Book x:books)x.token=n++;
  List<ReaderCodec.Book> all=new ArrayList<>();for(ReaderCodec.Book o:books){ReaderCodec.Book c=new ReaderCodec.Book(o.id,o.title,o.author,o.token);c.cover=placeholder();all.add(c);}
  try{byte[] payload=ReaderCodec.shelf(all,page);note="Sending shelf; waiting for the glasses";ReaderBridge.open(payload);}catch(Exception e){note="Shelf build failed";}
 }

 static void read(ReaderCodec.Book b,int row){
  if(loading)return;
  try{File file=contentFile(b);if(!file.isFile()){note="Content missing — re-import this book";return;}
   if(selected==null||!selected.id.equals(b.id))lines=Collections.emptyList();
   selected=b;
   if(lines.isEmpty())try(InputStream in=new FileInputStream(file)){lines=ReaderCodec.wrap(ReaderCodec.utf8(readAll(in,2*1024*1024)));}
   ReaderBridge.open(ReaderCodec.window(b,lines,Math.min(row,lines.size()-1),speed,automatic));
   note="Sending reading window";
  }catch(Exception e){note="Could not open this book";}
 }

 static void cancelWeb(){generation++;}
 static void stop(){cancelWeb();loading=false;ReaderBridge.close();}
 private static byte[] placeholder(){byte[] p=new byte[5632];for(int y=6;y<82;y++)for(int x=6;x<58;x++)if(x<9||x>54||y<9||y>78)p[y*64+x]=(byte)180;return p;}
 private static File contentFile(ReaderCodec.Book b){return new File(app.getFilesDir(),"reader-"+UUID.nameUUIDFromBytes(b.id.getBytes(StandardCharsets.UTF_8))+".txt");}
 private static String firstLine(String s){for(String ln:s.split("\n",64)){String t=ln.strip();if(!t.isEmpty())return t.length()>80?t.substring(0,80):t;}return "Imported book";}

 private static void event(ReaderCodec.Reply r){if(r.event==1){cancelWeb();if(r.sid==0){note="Glasses requested the shelf; tap Send to confirm";return;}send((int)r.value);}else if(r.event==2){for(ReaderCodec.Book b:books)if(b.token==r.value){lines=Collections.emptyList();read(b,0);break;}}else if(r.event==3&&selected!=null&&r.token==selected.token){automatic=r.automatic;speed=r.speed>=30&&r.speed<=480?r.speed:speed;read(selected,(int)r.value);}else if(r.event==4)cancelWeb();}
}
