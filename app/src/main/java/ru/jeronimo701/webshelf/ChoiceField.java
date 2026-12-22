package ru.jeronimo701.webshelf;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** One accessible selector. The setting name, selected value and arrow have separate layouts. */
final class ChoiceField extends LinearLayout {
 private final String title;
 private final TextView value;
 ChoiceField(Context context,String title,String selected,int ink,int muted,Drawable background,Typeface regular,Typeface medium){
  super(context);this.title=title;
  setOrientation(HORIZONTAL);setGravity(Gravity.CENTER_VERTICAL);setPadding(dp(12),dp(8),dp(12),dp(8));setMinimumHeight(dp(56));setBackground(background);setFocusable(true);setClickable(true);setAccessibilityDelegate(new View.AccessibilityDelegate(){@Override public void onInitializeAccessibilityNodeInfo(View host,android.view.accessibility.AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(host,info);info.setClassName("android.widget.Button");}});
  LinearLayout labels=new LinearLayout(context);labels.setOrientation(VERTICAL);labels.setGravity(Gravity.START);
  TextView name=new TextView(context);name.setText(title);name.setTextColor(muted);name.setTextSize(13);name.setGravity(Gravity.START);if(regular!=null)name.setTypeface(regular);
  value=new TextView(context);value.setTextColor(ink);value.setTextSize(16);value.setGravity(Gravity.START);if(medium!=null)value.setTypeface(medium);
  labels.addView(name,new LayoutParams(-1,-2));LayoutParams vp=new LayoutParams(-1,-2);vp.topMargin=dp(2);labels.addView(value,vp);
  labels.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);addView(labels,new LayoutParams(0,-2,1));
  TextView arrow=new TextView(context);arrow.setText("▾");arrow.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,18);arrow.setGravity(Gravity.CENTER);arrow.setTextColor(ink);arrow.setIncludeFontPadding(false);arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  LayoutParams ap=new LayoutParams(dp(28),-2);ap.leftMargin=dp(8);addView(arrow,ap);setSelectedValue(selected);
 }
 void setSelectedValue(String selected){String s=selected==null?"":selected;value.setText(s);setContentDescription(title+". "+s+". Выбрать.");}
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
}
