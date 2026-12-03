package com.turboio.addon;
import android.content.*;
import android.os.*;
import java.util.*;

/** One page transaction, at most one queued replacement, no automatic retry after uncertainty.
 * Streams TWR1 packets to the glasses reader over the isolated ReaderTransfer lane. */
final class ReaderBridge {
 interface Source{void event(ReaderCodec.Reply r);}
 private static SharedPreferences prefs;private static Source source;private static String peer="",note="Not started";private static long sid,seq,revision,event,clock,next;
 private static boolean active,pending,opening,closing,failed;private static byte[] page,queued;private static int stage,offset,done,total;private static long rejectReason;private static final Set<Long> seen=new LinkedHashSet<>();
 static void init(Context c,Source s){source=s;if(prefs!=null)return;ReaderTransfer.init(c);prefs=c.getSharedPreferences("turboio_reader_bridge",0);ReaderTransfer.receive(ReaderBridge::receive);}
 static boolean active(){return active;}static boolean busy(){return pending||page!=null;}static String status(){return note;}
 static void open(byte[] first){if(active){publish(first);return;}if(failed){note="Last result unconfirmed — put the glasses back on home, then resume";return;}if(ReaderTransfer.busy()){note="Another transfer is still running; finish it first";return;}peer=ReaderTransfer.connected();if(peer.isEmpty()){note="Connect the glasses first";return;}sid=Math.max(System.currentTimeMillis()/1000,prefs.getLong("sid",0)+1);if(sid>0xffffffffL||!prefs.edit().putLong("sid",sid).commit()){note="Session storage failed";return;}seq=revision=event=clock=next=0;seen.clear();opening=active=true;closing=false;page=null;queued=first.clone();ReaderTransfer.MAIN.removeCallbacks(tick);tick.run();}
 static void publish(byte[] bytes){if(!active||closing)return;if(bytes==null||bytes.length<64||bytes.length>24576)throw new IllegalArgumentException();queued=bytes.clone();}
 static void close(){queued=null;closing=true;if(active)pump();}
 static void reset(){if(pending||ReaderTransfer.fileBusy())return;active=failed=opening=closing=false;page=queued=null;ReaderTransfer.MAIN.removeCallbacks(tick);note="Exit confirmed — you can send again";}
 private static void fail(String s){active=false;failed=true;page=queued=null;note=s+(s.startsWith("Glasses rejected")?" · entry reason "+rejectReason+" ("+entryReason(rejectReason)+")":"");ReaderTransfer.MAIN.removeCallbacks(tick);}
 private static final Runnable tick=new Runnable(){public void run(){pump();if(active)ReaderTransfer.MAIN.postDelayed(this,120);}};
 private static void pump(){long now=SystemClock.elapsedRealtime();if(!active||pending||now<next)return;if(!peer.equals(ReaderTransfer.connected())){fail("Connection changed — stopped; not resent");return;}
  int op,off=0;byte[] payload=null;
  if(closing)op=6;else if(opening)op=1;else{if(page==null&&queued!=null){page=queued;queued=null;revision++;stage=0;offset=done=0;total=2+(page.length+479)/480;}
   if(page!=null){if(stage==0){op=2;payload=new byte[8];ReaderCodec.put(payload,0,page.length);ReaderCodec.put(payload,4,ReaderCodec.crc(page));}else if(offset<page.length){op=3;off=offset;payload=Arrays.copyOfRange(page,offset,Math.min(page.length,offset+480));}else op=4;}
   else if(now-clock>=8000){op=7;off=(int)event;}else return;}
  if(seq==0xffffffffL){fail("Sequence exhausted");return;}long request=++seq;int operation=op,count=payload==null?0:payload.length;long rev=(op==1?0:revision);pending=true;rejectReason=0;clock=now;
  boolean sent=ReaderTransfer.send("turbo-reader.twr",ReaderCodec.command(op,sid,request,rev,off&0xffffffffL,payload),request,sid,15000,(state,result)->{pending=false;if(state!=TransferGate.State.CONFIRMED){fail(state==TransferGate.State.REJECTED?"Glasses rejected the packet ("+result+") — stopped":"Result unconfirmed — stopped, not retried");if(operation==1&&state==TransferGate.State.REJECTED){failed=false;note+="; didn't enter reading, you can tap send again when ready";}return;}if(operation==1)opening=false;else if(operation==2){stage=1;done++;}else if(operation==3){offset+=count;done++;}else if(operation==4){page=null;done++;}else if(operation==6){active=closing=false;page=queued=null;}next=SystemClock.elapsedRealtime()+120;note=operation==6?"Glasses confirmed exit":"Glasses confirmed "+done+" / "+total+" packets";});
  if(!sent){pending=false;fail("Lane unavailable — stopped");return;}else note="Sending "+Math.min(total,done+1)+" / "+total+" packets · waiting for double receipt";
 }
 private static void receive(String d,byte[] bytes){ReaderCodec.Reply r=ReaderCodec.reply(CustomEnvelope.decode(bytes,"turbo_read_v1",48));if(r==null||!d.equals(ReaderTransfer.connected()))return;
  if(r.event==0){if(pending&&d.equals(peer)&&r.sid==sid&&r.seq==seq){rejectReason=r.result==0?0:r.value;ReaderTransfer.ack(d,r.seq,r.sid,r.result);}return;}
  if(r.result!=0){if(active&&r.sid==sid&&d.equals(peer))fail("Glasses exited/rejected reading ("+r.result+" / reason "+r.value+")");return;}
  if(r.id==0||seen.contains(r.id))return;if(r.event==1&&r.sid==0){if(active)return;}else if(!active||!d.equals(peer)||r.sid!=sid)return;
  seen.add(r.id);if(seen.size()>128)seen.remove(seen.iterator().next());event=r.id;clock=0;
  if(r.event==4){active=false;page=queued=null;note="Glasses exited reading";}source.event(r);
 }
 static String entryReason(long reason){switch((int)reason){case 1:return "foreground/arms/idle conditions not met";case 2:return "pairing or connection not ready";case 3:return "old reading page still closing";case 4:return "another display page is busy";case 5:return "waiting for render idle";case 6:return "reading view creation failed";case 7:return "view event registration failed";case 8:return "display-hold request failed";case 9:return "page entry timed out";default:return "firmware gave no finer reason";}}
}
