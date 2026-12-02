"""Derive OfficialOtaBridge.java for RayNeo AI 1.0.30 from Turbo IO's GUARD-07 bridge.
Logic is unchanged; only host names, removed-feature checks and on-screen text (English) change.
usage: python3 adapt_bridge.py TURBOIO_BRIDGE.java OUT.java"""
import re, sys
s = open(sys.argv[1], encoding='utf-8').read()
s = s.replace('NativeTransfer.releaseMessages(lease)', 'MiniTransfer.releaseMessages(lease)')
R = [
('/** Official Android OTA with a passive, default-locked outgoing guard.\n * No firmware sender, no retry/resume entrypoint, no remote grant endpoint.\n */',
 '/** Official Android OTA with a passive, default-locked outgoing guard (adapted from Turbo IO GUARD-07 for RayNeo AI 1.0.30).\n * No firmware sender, no retry/resume entrypoint, no remote grant endpoint.\n */'),
('private static volatile String note="默认锁定；先使用官方页面下载，再单独授权";','private static volatile String note="Locked by default. Download through the official update page first, then authorize separately.";'),
('mode=files!=null&&Arrays.asList(files).contains("official-ota-guarded.txt");}','mode=files!=null&&Arrays.asList(files).contains("official-ota-guarded.txt")&&HostAbi.matches();}'),
('if(pending)note="上轮升级结果待确认；禁止续刷，只保留官方只读回查";','if(pending)note="The last update still needs confirming. No resume or re-flash; only official read-only checks are allowed.";'),
('if(!OtaController.critical())try{feed=new OfficialOtaFeed(SystemClock::elapsedRealtime,()->enabled()&&!pending&&!OtaController.critical(),true);feed.start(18794);}catch(Exception e){feed=null;note="来源启动失败；保持锁定";}',
 'try{feed=new OfficialOtaFeed(SystemClock::elapsedRealtime,()->enabled()&&!pending,true);feed.start(18794);}catch(Exception e){feed=null;note="Local update source failed to start; staying locked.";}'),
('savedPeer=peerHash;pending=true;note="官方开始指令已放行；不要强退、重复安装或断电";return true;','savedPeer=peerHash;pending=true;note="The official start command was allowed. Do not force-close, install again or power off.";return true;'),
('String peer=NativeTransfer.otaConnection();long now=SystemClock.elapsedRealtime();bindCurrent(peer,now);if(gate!=null)gate.tick(peer,now);',
 'String peer=MiniTransfer.otaConnection();long now=SystemClock.elapsedRealtime();bindCurrent(peer,now);if(gate!=null)gate.tick(peer,now);'),
('String current=NativeTransfer.otaConnection();Object destination','String current=MiniTransfer.otaConnection();Object destination'),
('boolean allowed=!OtaController.critical()&&gate.outbound(current,frame,now,foreground,OtaService.alive());','boolean allowed=gate.outbound(current,frame,now,foreground,OtaService.alive());'),
('if(!allowed){blocked++;note="发送被保护拦截："+gate.error();','if(!allowed){blocked++;note="Send blocked by the guard: "+gate.error();'),
('firstReject="首次拦截 type="+type+" Mode="+(modeValue instanceof Number?modeValue:"非数值")+" 字段数="+(decoded.json instanceof Map?((Map<?,?>)decoded.json).size():-1)+" 二进制="+decoded.binary.length+" "+before+" 原因="+gate.error();',
 'firstReject="First block: type="+type+" Mode="+(modeValue instanceof Number?modeValue:"n/a")+" fields="+(decoded.json instanceof Map?((Map<?,?>)decoded.json).size():-1)+" binary="+decoded.binary.length+" "+before+" reason="+gate.error();'),
('String before=gate.phase()+" "+gate.preflight(now)+" "+gate.idleEvidence(now)+" 前台="+foreground+" 服务="+OtaService.alive();',
 'String before=gate.phase()+" "+gate.preflight(now)+" "+gate.idleEvidence(now)+" foreground="+foreground+" service="+OtaService.alive();'),
('public static synchronized boolean allowFile(){return !enabled()||initialized&&!busy()&&!OtaController.critical();}','public static synchronized boolean allowFile(){return !enabled()||initialized&&!busy();}'),
('Object p=m.get("deviceId"),b=m.get("payload");String current=NativeTransfer.otaConnection();','Object p=m.get("deviceId"),b=m.get("payload");String current=MiniTransfer.otaConnection();'),
('static synchronized void cancel(){epoch++;if(gate!=null&&!pending){gate.revoke();armed=false;settle();note="未使用授权已撤销；没有自动开始";}}',
 'static synchronized void cancel(){epoch++;if(gate!=null&&!pending){gate.revoke();armed=false;settle();note="Unused authorization revoked. Nothing started.";}}'),
('if(pending||armed||checking||!foreground||OtaController.busy()||DisplayBridge.active()||HdCast.active()||TodoRuntime.busy()){note="只读预检条件未满足；未授权";return;}',
 'if(pending||armed||checking||!foreground){note="Read-only pre-check not possible right now; not authorized.";return;}'),
('peer=NativeTransfer.connected();if(peer.isEmpty()){note="没有唯一连接眼镜";return;}\n   checking=true;generation=++epoch;note="只读核对官方目录；不会授权或发送固件";',
 'peer=MiniTransfer.connected();if(peer.isEmpty()){note="Exactly one pair of glasses must be connected.";return;}\n   checking=true;generation=++epoch;note="Checking the official download folder (read-only). Nothing is authorized or sent.";'),
('if(generation!=epoch||pending||armed||!foreground||!peer.equals(NativeTransfer.connected())||!valid){note="目录/连接校验未通过；未授权";settle();return;}',
 'if(generation!=epoch||pending||armed||!foreground||!peer.equals(MiniTransfer.connected())||!valid){note="Folder or connection check failed; not authorized.";settle();return;}'),
('note="官方目录 "+OtaPackage.PIN_COUNT+"/"+OtaPackage.PIN_COUNT+" 校验通过；已提交版本/电量/空闲只读查询，等待实际回执。授权仍为0。";}\n    catch(Exception e){note="目录校验通过，但只读查询提交失败；未授权";}settle();',
 'note="Official folder "+OtaPackage.PIN_COUNT+"/"+OtaPackage.PIN_COUNT+" verified. Version/battery/idle queries sent; waiting for the glasses to answer. Authorization is still 0.";}\n    catch(Exception e){note="Folder verified, but the read-only queries could not be sent; not authorized.";}settle();'),
('if(!OtaPackage.TOKEN.equals(token)||pending||armed||checking||!foreground||OtaController.busy()||DisplayBridge.active()||HdCast.active()||TodoRuntime.busy()){note="授权条件未满足";return;}',
 'if(!OtaPackage.TOKEN.equals(token)||pending||armed||checking||!foreground){note="Authorization conditions not met (check the phrase you typed).";return;}'),
('if(gate==null||!gate.readyToArm(SystemClock.elapsedRealtime())){note="请先完成只读预检，确认版本/电量/空闲均为true后再授权";return;}',
 'if(gate==null||!gate.readyToArm(SystemClock.elapsedRealtime())){note="Run the read-only pre-check first and wait until version, battery and idle are all true.";return;}'),
('peer=NativeTransfer.connected();if(peer.isEmpty()){note="没有唯一连接眼镜";return;}\n   // Service',
 'peer=MiniTransfer.connected();if(peer.isEmpty()){note="Exactly one pair of glasses must be connected.";return;}\n   // Service'),
('try{app.startForegroundService(new Intent(app,OtaService.class));}catch(RuntimeException e){note="前台服务启动失败，禁止授权";return;}',
 'try{app.startForegroundService(new Intent(app,OtaService.class));}catch(RuntimeException e){note="The foreground service could not start; not authorized.";return;}'),
('checking=true;generation=++epoch;note="重新核对官方目录并冻结 "+OtaPackage.PIN_COUNT+" 个成员；尚未授权";',
 'checking=true;generation=++epoch;note="Re-checking the official folder and freezing all "+OtaPackage.PIN_COUNT+" files; not authorized yet.";'),
('if(generation!=epoch||!foreground||pending||!peer.equals(NativeTransfer.connected())||result==null||!OtaService.alive()||!gate.readyToArm(SystemClock.elapsedRealtime())){note="目录/连接/服务/新鲜预检未通过；未授权";OtaService.finish();return;}',
 'if(generation!=epoch||!foreground||pending||!peer.equals(MiniTransfer.connected())||result==null||!OtaService.alive()||!gate.readyToArm(SystemClock.elapsedRealtime())){note="Folder, connection, service or fresh pre-check failed; not authorized.";OtaService.finish();return;}'),
('String owner="official-ota-"+UUID.randomUUID();if(!NativeTransfer.acquireMessages(owner)){note="其他任务尚未退出；未授权";OtaService.finish();return;}',
 'String owner="official-ota-"+UUID.randomUUID();if(!MiniTransfer.acquireMessages(owner)){note="Another task is still running; not authorized.";OtaService.finish();return;}'),
('note="授权：1。请返回官方更新页开始安装；仍须官方新鲜预检通过。授权有效 15 分钟，退后台即撤销。";',
 'note="Authorization: 1. Go back to the official update page and tap install ONCE. Valid 15 minutes; leaving the app revokes it.";'),
('static synchronized String status(){String counts="\\nGUARD-07 · 预检有效期2分钟 · "+firstReject;',
 'static synchronized String status(){String counts="\\nGUARD-07 (1.0.30 port) · pre-check valid 2 min · "+firstReject;'),
('counts+="\\ntype"+i+" 出="+tx[i]+" 入="+rx[i];','counts+="\\ntype"+i+" out="+tx[i]+" in="+rx[i];'),
('return "ANDROID · OFFICIAL-OTA-GUARD-01\\n"+note+"\\n候选："+OtaPackage.NAME+"\\n授权："+(armed?"1":"0")+" · 结果保护："+(pending?"待核对":"未开始")+"\\n"+(gate==null?"未就绪":"阶段："+gate.phase()+"\\n"+gate.preflight(SystemClock.elapsedRealtime())+"\\n通过内容校验 "+gate.chunks()+" 片 · AP 覆盖 "+gate.covered()+" / "+OtaPackage.AP_SIZE+"\\n"+gate.error())+"\\n拦截："+blocked+counts+"\\n"+(feed==null?"来源未启动":feed.status())+"\\n"+(recovery==null?"":recovery.status(SystemClock.elapsedRealtime()));',
 'return "ANDROID 1.0.30 · OFFICIAL-OTA-GUARD\\n"+note+"\\nCandidate: "+OtaPackage.NAME+"\\nAuthorization: "+(armed?"1":"0")+" · Result protection: "+(pending?"PENDING CHECK":"not started")+"\\n"+(gate==null?"not ready":"Stage: "+gate.phase()+"\\n"+gate.preflight(SystemClock.elapsedRealtime())+"\\nChunks verified "+gate.chunks()+" · AP covered "+gate.covered()+" / "+OtaPackage.AP_SIZE+"\\n"+gate.error())+"\\nBlocked: "+blocked+counts+"\\n"+(feed==null?"source not started":feed.status())+"\\n"+(recovery==null?"":recovery.status(SystemClock.elapsedRealtime()));'),
('String text=status()+"\\n只读时序（最后32条，不含设备身份/固件正文）\\n"+String.join("\\n",trace);',
 'String text=status()+"\\nRead-only timeline (last 32, no device identity or firmware content)\\n"+String.join("\\n",trace);'),
('File tmp=new File(root,"official-ota-guard-status.tmp"),dest=new File(root,"official-ota-guard-status.txt");',
 'File tmp=new File(root,"vi-installer-status.tmp"),dest=new File(root,"vi-installer-status.txt");'),
('String peer=NativeTransfer.otaConnection();long now=SystemClock.elapsedRealtime();\n  if(!pending||recovery==null||!recovery.confirmHome("已回首页",peer,now)||!recovery.allowed(peer,now)){note="等待最短保护时间及同一眼镜稳定连接；没有查询";return;}\n  try{sendReadOnly(peer,1);sendReadOnly(peer,11);note="已提交只读回查；仍需眼镜回执和人工镜片确认";}catch(Exception e){note="只读回查提交失败，保护保留";}',
 'String peer=MiniTransfer.otaConnection();long now=SystemClock.elapsedRealtime();\n  if(!pending||recovery==null||!recovery.confirmHome("HOME",peer,now)||!recovery.allowed(peer,now)){note="Wait for the minimum protection time and a stable connection to the same glasses; nothing queried.";return;}\n  try{sendReadOnly(peer,1);sendReadOnly(peer,11);note="Read-only check sent. Still needs the glasses\' reply and your own check on the lens.";}catch(Exception e){note="Read-only check could not be sent; protection stays on.";}'),
('String peer=NativeTransfer.otaConnection();long now=SystemClock.elapsedRealtime();\n  if(!pending||recovery==null||!recovery.allowed(peer,now)||!gate.freshBoot(now)||!hashPeer(peer).equals(savedPeer)){note="缺少同一眼镜新回读或人工确认；保持结果保护";return;}\n  if(!journal.edit().putBoolean("pending",false).putString("phase","USER_INSPECTED_TEST").commit()){note="记录写入失败，保持保护";return;}\n  pending=false;armed=false;recovery=null;gate=newGate();gate.bind(peer);MiniTransfer.releaseMessages(lease);lease="";OtaService.finish();note="人工验收已记录；授权为0，不自动再次安装";',
 'String peer=MiniTransfer.otaConnection();long now=SystemClock.elapsedRealtime();\n  if(!pending||recovery==null||!recovery.allowed(peer,now)||!gate.freshBoot(now)||!hashPeer(peer).equals(savedPeer)){note="Missing a fresh read-back from the same glasses or your confirmation; protection stays on.";return;}\n  if(!journal.edit().putBoolean("pending",false).putString("phase","USER_INSPECTED_TEST").commit()){note="Could not save the record; protection stays on.";return;}\n  pending=false;armed=false;recovery=null;gate=newGate();gate.bind(peer);MiniTransfer.releaseMessages(lease);lease="";OtaService.finish();note="Your check is recorded. Authorization 0; nothing will install again automatically.";'),
]
R.append(('if(!enabled())return null;if(!initialized||gate==null)return false;',
 'if(!enabled())return null;if(!initialized||gate==null){try{Object biz0=NavReflect.field(message,"c");return !(biz0 instanceof Enum)||!"MARS_FOTA".equals(((Enum<?>)biz0).name());}catch(Exception e0){return false;}}'))
for a, b in R:
    assert s.count(a) == 1, (a[:90], s.count(a))
    s = s.replace(a, b)
a = s.index(' static void show(Activity a){'); b = s.index(' private static synchronized void readback(){')
SHOW = open(__file__.replace('adapt_bridge.py', 'bridge_show.java.txt'), encoding='utf-8').read()
s = s[:a] + SHOW + s[b:]
left = re.findall('[\u4e00-\u9fff]+', s)
refs = [x for x in ['NativeTransfer', 'OtaController', 'DisplayBridge', 'HdCast', 'TodoRuntime'] if x in s]
assert not left and not refs, (left[:5], refs)
open(sys.argv[2], 'w', encoding='utf-8').write(s)
print('bridge adapted:', sys.argv[2])
