package com.turboio.addon;
import android.app.*;import android.os.*;import android.text.InputType;import android.widget.*;

/** Local-file reader screen (English). Import PDF / EPUB / TXT from the phone, pick from the
 * shelf, and read on the glasses with the crown. WeRead shelf-sync is left in ReaderLibrary
 * for anyone who wants it, but this screen is purely about your own files. */
final class ReaderUI {
 static void probeButton(Activity a,LinearLayout b){EditorialUI.button(a,b,"Check glasses reader entry (read-only)",false,()->{EntryProbe.query();new Handler().postDelayed(()->{if(!a.isFinishing())EditorialUI.notice(a,EntryProbe.status());},5500);});}

 static void show(Activity a){
  EditorialUI.Screen s=new EditorialUI.Screen(a,"Reader");
  LinearLayout b=s.body;
  TextView status=EditorialUI.text(a,"",14,EditorialUI.LIME);b.addView(status);
  b.addView(EditorialUI.text(a,"Import PDF, EPUB or TXT from your phone, then open a book on the glasses.\nTurn the crown to change the page; press to toggle auto-scroll; back to exit.",14,EditorialUI.MUTED));
  probeButton(a,b);

  LinearLayout list=EditorialUI.column(a);
  Runnable render=()->{
   list.removeAllViews();
   if(ReaderLibrary.books.isEmpty())list.addView(EditorialUI.text(a,"No books yet — import a file below.",14,EditorialUI.MUTED));
   for(int i=ReaderLibrary.first;i<Math.min(ReaderLibrary.first+4,ReaderLibrary.books.size());i++){
    ReaderCodec.Book book=ReaderLibrary.books.get(i);
    EditorialUI.button(a,list,book.title+"\n"+book.author,false,()->new AlertDialog.Builder(a)
      .setTitle(book.title)
      .setItems(new String[]{"Open on glasses","Replace file","Remove from shelf"},(d,w)->{
        if(w==0)ReaderLibrary.read(book,0);
        else if(w==1)DocumentPicker.pick(a,ReaderImport.MAX_INPUT,bytes->{try{ReaderLibrary.importFile(null,bytes,book);}catch(Exception e){EditorialUI.notice(a,msg(e));}});
        else {ReaderLibrary.removeLocal(book);}
      }).show());
   }
  };

  EditorialUI.button(a,b,"Import a book (PDF / EPUB / TXT)",true,()->DocumentPicker.pick(a,ReaderImport.MAX_INPUT,bytes->{
    try{ReaderLibrary.importFile(null,bytes,null);render.run();}
    catch(Exception e){EditorialUI.notice(a,msg(e));}
  }));
  EditorialUI.button(a,b,"Send this shelf page to the glasses",true,()->EditorialUI.confirm(a,"Send the shelf?","Sends the current four books; make sure the glasses are idle.",()->ReaderLibrary.send(ReaderLibrary.first)));
  b.addView(list);
  EditorialUI.button(a,b,"Previous shelf page",false,()->{ReaderLibrary.first=Math.max(0,ReaderLibrary.first-4);render.run();});
  EditorialUI.button(a,b,"Next shelf page",false,()->{if(ReaderLibrary.first+4<ReaderLibrary.books.size())ReaderLibrary.first+=4;render.run();});

  EditorialUI.toggle(a,b,"Auto-scroll new reading windows",ReaderLibrary.automatic,(v,on)->ReaderLibrary.automatic=on);
  EditorialUI.button(a,b,"Reading speed (30–480 wpm)",false,()->{
    EditText value=new EditText(a);value.setInputType(InputType.TYPE_CLASS_NUMBER);value.setText(""+ReaderLibrary.speed);
    new AlertDialog.Builder(a).setView(value).setPositiveButton("Save",(d,w)->{try{int n=Integer.parseInt(value.getText().toString().trim());if(n<30||n>480)throw new Exception();ReaderLibrary.speed=n;a.getSharedPreferences("turboio_reader",0).edit().putInt("speed",n).apply();}catch(Exception e){EditorialUI.notice(a,"Enter a number from 30 to 480");}}).setNegativeButton("Cancel",null).show();
  });
  EditorialUI.button(a,b,"Stop reading on glasses",false,ReaderLibrary::stop);
  EditorialUI.button(a,b,"Glasses is back on home — resume",false,()->EditorialUI.confirm(a,"Confirm the lens exited?","Won't auto-resend the last command if its result was unknown.",ReaderBridge::reset));

  render.run();
  Handler h=new Handler();
  Runnable tick=new Runnable(){public void run(){if(!s.dialog.isShowing())return;status.setText(ReaderLibrary.note+"\n"+ReaderBridge.status());h.postDelayed(this,500);}};
  h.post(tick);s.dialog.setOnDismissListener(d->h.removeCallbacks(tick));
 }

 private static String msg(Exception e){return e.getMessage()==null?"Import failed":e.getMessage();}
}
