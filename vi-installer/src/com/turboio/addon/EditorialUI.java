package com.turboio.addon;
import android.app.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

/** Android-native rendering of the approved plugin design, never changes vendor tabs. */
final class EditorialUI {
    static final int BG=0xff17131b,SURFACE=0xff221d25,INK=0xfff0ede5,MUTED=0xffb1aba9,LIME=0xffdbf67a;
    static int dp(Activity a,int n){return (int)(a.getResources().getDisplayMetrics().density*n+.5f);}
    static LinearLayout column(Activity a){LinearLayout l=new LinearLayout(a);l.setOrientation(1);return l;}
    static GradientDrawable shape(Activity a,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(a,radius));d.setStroke(dp(a,1),0x25ffffff);return d;}
    static TextView text(Activity a,String s,int size,int color){TextView t=new TextView(a);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setLineSpacing(dp(a,3),1);return t;}
    static void gap(Activity a,LinearLayout l,int n){l.addView(new View(a),new LinearLayout.LayoutParams(1,dp(a,n)));}
    static TextView button(Activity a,LinearLayout l,String label,boolean primary,Runnable action){TextView b=text(a,label,16,primary?BG:INK);b.setGravity(Gravity.CENTER);b.setTypeface(null,Typeface.BOLD);b.setBackground(shape(a,primary?LIME:SURFACE,24));b.setPadding(dp(a,14),dp(a,12),dp(a,14),dp(a,12));b.setMinHeight(dp(a,50));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(a,10);l.addView(b,p);b.setOnClickListener(v->action.run());b.setFocusable(true);return b;}
    static LinearLayout card(Activity a,LinearLayout parent){LinearLayout c=column(a);c.setPadding(dp(a,16),dp(a,16),dp(a,16),dp(a,16));c.setBackground(shape(a,SURFACE,24));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(a,12);parent.addView(c,p);return c;}
    static Switch toggle(Activity a,LinearLayout parent,String label,boolean on,android.widget.CompoundButton.OnCheckedChangeListener listener){
        LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(a,8),dp(a,8),dp(a,8),dp(a,8));TextView title=text(a,label,15,INK);row.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        Switch s=new Switch(new ContextThemeWrapper(a,android.R.style.Theme_Material));s.setContentDescription(label);s.setShowText(false);s.setSwitchMinWidth(dp(a,52));
        GradientDrawable thumb=shape(a,INK,20);thumb.setSize(dp(a,24),dp(a,24));s.setThumbDrawable(thumb);
        StateListDrawable tracks=new StateListDrawable();GradientDrawable yes=shape(a,0xff82953b,20),no=shape(a,0xff625a65,20);yes.setSize(dp(a,52),dp(a,28));no.setSize(dp(a,52),dp(a,28));tracks.addState(new int[]{android.R.attr.state_checked},yes);tracks.addState(new int[]{},no);s.setTrackDrawable(tracks);s.setChecked(on);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(a,60),dp(a,48));p.leftMargin=dp(a,16);row.addView(s,p);parent.addView(row,new LinearLayout.LayoutParams(-1,-2));s.setOnCheckedChangeListener(listener);row.setOnClickListener(v->s.setChecked(!s.isChecked()));return s;
    }
    static final class Screen {
        final Dialog dialog;final LinearLayout body,root;final Activity activity;
        Screen(Activity a,String title){
            activity=a;dialog=new Dialog(a,android.R.style.Theme_Material_NoActionBar);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            root=column(a);root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff31221e,BG,0xff211e18}));
            int side=dp(a,20);root.setPadding(side,0,side,0);
            LinearLayout header=new LinearLayout(a);header.setGravity(Gravity.CENTER_VERTICAL);
            TextView back=text(a,"‹",34,INK);back.setContentDescription("Back");back.setGravity(Gravity.CENTER);
            header.addView(back,new LinearLayout.LayoutParams(dp(a,48),dp(a,56)));
            TextView label=text(a,title,22,INK);label.setTypeface(null,Typeface.BOLD);label.setMaxLines(1);label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            header.addView(label,new LinearLayout.LayoutParams(0,-2,1));root.addView(header);
            body=column(a);body.setPadding(0,dp(a,8),0,dp(a,28));ScrollView scroll=new ScrollView(a);scroll.setFillViewport(true);scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
            dialog.setContentView(root);back.setOnClickListener(v->dialog.dismiss());dialog.show();Window w=dialog.getWindow();w.setLayout(-1,-1);
            w.setStatusBarColor(BG);w.setNavigationBarColor(BG);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);w.getDecorView().setSystemUiVisibility(0);
            if(android.os.Build.VERSION.SDK_INT>=30){
                w.setDecorFitsSystemWindows(false);
                root.setOnApplyWindowInsetsListener((v,insets)->{
                    android.graphics.Insets safe=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                    int keyboard=insets.getInsets(WindowInsets.Type.ime()).bottom;
                    v.setPadding(side+safe.left,safe.top,side+safe.right,Math.max(safe.bottom,keyboard));
                    return WindowInsets.CONSUMED;
                });root.requestApplyInsets();
            }
        }
    }
    static void notice(Activity a,String message){new AlertDialog.Builder(a).setTitle("Vietnamese UI installer").setMessage(message).setPositiveButton("OK",null).show();}
    static void confirm(Activity a,String title,String message,Runnable action){new AlertDialog.Builder(a).setTitle(title).setMessage(message).setNegativeButton("Cancel",null).setPositiveButton("Confirm",(d,w)->action.run()).show();}
}
