package ru.jeronimo701.webshelf;
import android.content.Context;
import android.graphics.Typeface;
import android.text.*;
import android.view.View;
import android.widget.*;
final class ArchivePasswordUi {
 static CheckBox warning(Context c,EditText p,EditText q,Typeface font,int ink,int muted,int accent){
  CheckBox b=new CheckBox(c);b.setSaveEnabled(false);b.setTypeface(font);b.setTextSize(15);ThemeViews.check(b,ink,muted,accent);
  b.setText("Короткий пароль легко подобрать. Я понимаю риск и всё равно хочу создать копию.");
  b.setVisibility(View.GONE);
  TextWatcher w=new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int n,int a){}public void onTextChanged(CharSequence s,int st,int before,int n){b.setChecked(false);b.setVisibility(p.length()>0&&Character.codePointCount(p.getText(),0,p.length())<10?View.VISIBLE:View.GONE);}public void afterTextChanged(Editable e){}};
  p.addTextChangedListener(w);if(q!=null)q.addTextChangedListener(w);return b;
 }
}
