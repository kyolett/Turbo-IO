package com.turboio.addon;

/** Passive evidence only. A reconnect is NOT proof of a successful firmware boot. */
final class OtaRecoveryGuard {
 static final long INSTALL_QUIET_MS=60000, MANUAL_QUIET_MS=120000;
 static final long DOWN_MS=1000, STABLE_MS=2000, MANUAL_VALID_MS=120000;
 private final String peer;
 private final long since;
 private final boolean manualRequired;
 private long downSince=-1,connectedSince=-1,manualUntil=-1,last=-1;
 private boolean downObserved,reconnected;
 OtaRecoveryGuard(String peer,long now,boolean manualRequired){this.peer=peer;since=now;this.manualRequired=manualRequired;}
 void observe(String current,long now){
  if(now<since||last>now){downSince=-1;connectedSince=-1;downObserved=false;reconnected=false;manualUntil=-1;return;}
  last=now;
  if(peer.equals(current)){
   if(connectedSince<0)connectedSince=now;
   if(downObserved)reconnected=true;
   downSince=-1;
  }else{
   connectedSince=-1;reconnected=false;manualUntil=-1;
   // null means SDK read failed / multiple devices, NOT a confirmed disconnect.
   if("".equals(current)){
    if(downSince<0)downSince=now;
    if(now-downSince>=DOWN_MS)downObserved=true;
   }else{downSince=-1;downObserved=false;}
  }
 }
 boolean allowed(String current,long now){observe(current,now);return peer.equals(current)&&connectedSince>=0&&now-connectedSince>=STABLE_MS&&now-since>=INSTALL_QUIET_MS&&((!manualRequired&&reconnected)||(manualUntil>=now));}
 boolean confirmHome(String token,String current,long now){observe(current,now);if(!"HOME".equals(token)||!peer.equals(current)||connectedSince<0||now-connectedSince<STABLE_MS||now-since<MANUAL_QUIET_MS)return false;manualUntil=now+MANUAL_VALID_MS;return true;}
 String status(long now){
  long remaining=Math.max(0,INSTALL_QUIET_MS-(now-since));
  if(remaining>0)return "Install protection: wait at least "+((remaining+999)/1000)+" more seconds. Nothing unlocks or sends automatically.";
  if(manualUntil>=now)return "You confirmed the glasses are back home. A fresh read-back and your final check are still needed; protection is still on.";
  if(!manualRequired&&reconnected)return "A disconnect/reconnect was seen. You may request a read-back; this does not prove the install succeeded.";
  return (manualRequired?"Connection history incomplete; staying locked":"No post-install disconnect/reconnect seen yet")+". If the glasses restarted on their own and are back home, you can confirm manually in "+Math.max(0,(MANUAL_QUIET_MS-(now-since)+999)/1000)+" s at the earliest.";
 }
}
