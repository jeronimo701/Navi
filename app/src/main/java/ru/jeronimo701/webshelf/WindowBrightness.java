package ru.jeronimo701.webshelf;
import android.view.Window;
import android.view.WindowManager;
/** Window-only brightness. No settings permission or persistent storage. */
final class WindowBrightness {
 static final class State{boolean active;float previous;float enable(float baseline){if(!active){previous=baseline;active=true;}return 1f;}float disable(float current){if(!active)return current;active=false;return previous;}}
 private final State state=new State();
 boolean on(){return state.active;}
 void enable(Window w){WindowManager.LayoutParams p=w.getAttributes();p.screenBrightness=state.enable(p.screenBrightness);w.setAttributes(p);}
 void restore(Window w){if(!state.active)return;WindowManager.LayoutParams p=w.getAttributes();p.screenBrightness=state.disable(p.screenBrightness);w.setAttributes(p);}
 void toggle(Window w){if(on())restore(w);else enable(w);}
}
