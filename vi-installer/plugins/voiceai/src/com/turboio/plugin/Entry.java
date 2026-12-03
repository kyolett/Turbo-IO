package com.turboio.plugin;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

import com.turboio.addon.Feature;
import com.turboio.addon.PluginApi;

/** Parallel voice assistant: Android speech recognition (default Vietnamese) -> an OpenAI-compatible
 * chat endpoint (default Google Gemini free tier) -> answer shown on the glasses subtitle overlay and
 * optionally read aloud. Does NOT touch RayNeo's built-in assistant. Tap-to-talk; phone microphone. */
public final class Entry implements Feature {
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private Context app;
    private SharedPreferences prefs;
    private TextToSpeech tts;
    private volatile boolean ttsReady;
    private boolean working;
    private String note="Idle";
    private TextView statusView;

    public String id(){ return "voiceai"; }
    public String name(){ return "Voice assistant (Claude/Gemini)"; }
    public String status(){ return note; }

    public void onCreate(Context c){
        app=c.getApplicationContext();
        prefs=app.getSharedPreferences("turboio_voiceai",0);
        if(!prefs.contains("endpoint"))
            prefs.edit()
                .putString("endpoint","https://generativelanguage.googleapis.com/v1beta/openai/chat/completions")
                .putString("model","gemini-2.5-flash")
                .putString("lang","vi-VN")
                .putBoolean("tts",true).putBoolean("glasses",true).apply();
        try{ tts=new TextToSpeech(app,s->{ if(s==TextToSpeech.SUCCESS){ try{ tts.setLanguage(new Locale("vi","VN")); }catch(Exception ignored){} ttsReady=true; } }); }catch(Exception ignored){}
    }

    private void set(String n){ note=n; MAIN.post(()->{ if(statusView!=null) statusView.setText(n); }); }

    // ---------- UI ----------
    public void openMenu(Activity a){
        LinearLayout box=new LinearLayout(a); box.setOrientation(LinearLayout.VERTICAL);
        int pad=dp(a,18); box.setPadding(pad,pad,pad,pad);
        statusView=line(a,note,0xffb1aba9);
        box.addView(line(a,"Tap, speak Vietnamese, and the answer shows on your glasses. Uses Gemini's free tier by default; change the endpoint/key/model below to use Claude or another service.",0xfff0ede5));
        box.addView(space(a,10)); box.addView(statusView); box.addView(space(a,6));

        final EditText key=field(a,"API key (AIza… for Gemini)", prefs.getString("key",""), true);
        final EditText endpoint=field(a,"Endpoint (…/chat/completions)", prefs.getString("endpoint",""), false);
        final EditText model=field(a,"Model", prefs.getString("model",""), false);
        final EditText lang=field(a,"Speech language (e.g. vi-VN)", prefs.getString("lang","vi-VN"), false);
        final CheckBox onGlasses=check(a,"Show answer on glasses", prefs.getBoolean("glasses",true));
        final CheckBox speak=check(a,"Read answer aloud (Vietnamese)", prefs.getBoolean("tts",true));

        Button ask=btn(a,"🎤  Ask (tap & speak)",true,()->{
            save(key,endpoint,model,lang,onGlasses,speak);
            listen(a);
        });
        Button save=btn(a,"Save settings",false,()->{ save(key,endpoint,model,lang,onGlasses,speak); toast(a,"Saved"); });
        Button stop=btn(a,"Stop output",false,()->{ PluginApi.stopCaption(); if(tts!=null) tts.stop(); set("Stopped"); });

        box.addView(ask); box.addView(space(a,10));
        box.addView(key); box.addView(endpoint); box.addView(model); box.addView(lang);
        box.addView(onGlasses); box.addView(speak);
        box.addView(save); box.addView(stop);

        ScrollView sv=new ScrollView(a); sv.addView(box); sv.setBackgroundColor(0xff17131b);
        AlertDialog d=new AlertDialog.Builder(a).setView(sv).setPositiveButton("Close",null).create();
        d.show();
    }

    private void save(EditText key,EditText endpoint,EditText model,EditText lang,CheckBox glasses,CheckBox speak){
        prefs.edit().putString("key",key.getText().toString().trim())
            .putString("endpoint",endpoint.getText().toString().trim())
            .putString("model",model.getText().toString().trim())
            .putString("lang",lang.getText().toString().trim().isEmpty()?"vi-VN":lang.getText().toString().trim())
            .putBoolean("glasses",glasses.isChecked()).putBoolean("tts",speak.isChecked()).apply();
    }

    // ---------- Speech -> answer ----------
    private void listen(Activity a){
        if(working){ return; }
        if(a.checkSelfPermission("android.permission.RECORD_AUDIO")!=PackageManager.PERMISSION_GRANTED){
            a.requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},9100);
            set("Grant microphone access, then tap Ask again"); return;
        }
        if(!SpeechRecognizer.isRecognitionAvailable(app)){ set("Speech recognition unavailable on this phone"); return; }
        working=true; set("Listening… speak now");
        String lang=prefs.getString("lang","vi-VN");
        SpeechRecognizer r=SpeechRecognizer.createSpeechRecognizer(app);
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE,lang)
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true)
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);
        r.setRecognitionListener(new RecognitionListener(){
            public void onReadyForSpeech(Bundle b){}
            public void onBeginningOfSpeech(){ set("Listening… (heard you)"); }
            public void onRmsChanged(float v){} public void onBufferReceived(byte[] b){}
            public void onEndOfSpeech(){ set("Thinking…"); }
            public void onPartialResults(Bundle b){ String t=first(b); if(t!=null) set("“"+t+"”"); }
            public void onEvent(int e,Bundle b){}
            public void onError(int e){ working=false; r.destroy(); set("Didn't catch that ("+e+"). Tap Ask to retry."); }
            public void onResults(Bundle b){ String t=first(b); r.destroy(); working=false;
                if(t==null||t.trim().isEmpty()){ set("Nothing recognized. Tap Ask to retry."); return; }
                set("You: "+t); ask(t.trim()); }
        });
        try{ r.startListening(i); }catch(Exception e){ working=false; r.destroy(); set("Could not start listening"); }
    }
    private static String first(Bundle b){ ArrayList<String> l=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION); return l!=null&&!l.isEmpty()?l.get(0):null; }

    private void ask(String question){
        final String endpoint=prefs.getString("endpoint",""), model=prefs.getString("model",""), key=prefs.getString("key","");
        if(key.isEmpty()||endpoint.isEmpty()||model.isEmpty()){ set("Set the API key, endpoint and model first"); return; }
        working=true; set("Asking the AI…");
        new Thread(()->{
            String answer; try{ answer=call(endpoint,key,model,question); }
            catch(Exception e){ MAIN.post(()->{ working=false; set("AI error: "+short(e.getMessage())); }); return; }
            final String out=answer;
            MAIN.post(()->{ working=false; deliver(out); });
        },"voiceai-ask").start();
    }

    private String call(String endpoint,String key,String model,String question) throws Exception {
        JSONObject body=new JSONObject()
            .put("model",model).put("max_tokens",400).put("temperature",0.4)
            .put("messages",new JSONArray()
                .put(new JSONObject().put("role","system").put("content",
                    "Bạn là trợ lý trên kính thông minh. Trả lời bằng tiếng Việt, ngắn gọn, tối đa 2–3 câu, "+
                    "dễ đọc trên màn hình nhỏ. Không dùng markdown."))
                .put(new JSONObject().put("role","user").put("content",question)));
        HttpURLConnection c=(HttpURLConnection)new URL(endpoint).openConnection();
        c.setInstanceFollowRedirects(false); c.setConnectTimeout(15000); c.setReadTimeout(45000);
        c.setRequestMethod("POST"); c.setRequestProperty("Authorization","Bearer "+key);
        c.setRequestProperty("Content-Type","application/json"); c.setDoOutput(true);
        try{
            byte[] data=body.toString().getBytes(StandardCharsets.UTF_8);
            c.setFixedLengthStreamingMode(data.length);
            try(OutputStream o=c.getOutputStream()){ o.write(data); }
            int code=c.getResponseCode();
            InputStream is=code==200?c.getInputStream():c.getErrorStream();
            String resp=read(is);
            if(code!=200) throw new IOException("HTTP "+code+(resp.isEmpty()?"":": "+short(resp)));
            JSONObject msg=new JSONObject(resp).getJSONArray("choices").getJSONObject(0).getJSONObject("message");
            String content=msg.optString("content","").trim();
            if(content.isEmpty()) throw new IOException("empty answer");
            return content;
        } finally { c.disconnect(); }
    }

    private void deliver(String answer){
        set("AI: "+answer);
        if(prefs.getBoolean("glasses",true)){
            if(PluginApi.connectedDevice().isEmpty()) set("AI (glasses not connected): "+answer);
            else PluginApi.showCaption(answer);
        }
        if(prefs.getBoolean("tts",true)&&ttsReady&&tts!=null)
            tts.speak(answer,TextToSpeech.QUEUE_FLUSH,null,"voiceai");
    }

    // ---------- small view helpers (raw Android, no host UI) ----------
    private static int dp(Context c,int v){ return Math.round(v*c.getResources().getDisplayMetrics().density); }
    private TextView line(Context c,String s,int color){ TextView t=new TextView(c); t.setText(s); t.setTextColor(color); t.setTextSize(14); return t; }
    private View space(Context c,int h){ View v=new View(c); v.setMinimumHeight(dp(c,h)); return v; }
    private EditText field(Context c,String hint,String value,boolean secret){
        EditText e=new EditText(c); e.setHint(hint); e.setText(value); e.setTextColor(0xfff0ede5); e.setHintTextColor(0xff777777);
        if(secret) e.setInputType(0x81); // text|password
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(c,6); e.setLayoutParams(p); return e;
    }
    private CheckBox check(Context c,String label,boolean on){ CheckBox b=new CheckBox(c); b.setText(label); b.setTextColor(0xfff0ede5); b.setChecked(on); return b; }
    private Button btn(Context c,String label,boolean primary,Runnable action){
        Button b=new Button(c); b.setText(label); b.setAllCaps(false);
        b.setTextColor(primary?0xff17131b:0xfff0ede5); b.setBackgroundColor(primary?0xffdbf67a:0xff221d25);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(c,10); b.setLayoutParams(p);
        b.setOnClickListener(v->action.run()); return b;
    }
    private static void toast(Activity a,String s){ Toast.makeText(a,s,Toast.LENGTH_SHORT).show(); }

    private static String read(InputStream in) throws IOException {
        if(in==null) return ""; ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] b=new byte[4096]; int n;
        while((n=in.read(b))!=-1){ if(o.size()+n>262144) break; o.write(b,0,n); } return o.toString("UTF-8");
    }
    private static String short(String s){ if(s==null) return ""; s=s.replaceAll("\\s+"," ").trim(); return s.length()>140?s.substring(0,140)+"…":s; }
}
