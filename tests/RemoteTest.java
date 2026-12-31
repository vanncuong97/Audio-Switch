package vn.cuong.doiloa;

import static android.view.KeyEvent.*;
import java.util.*;

public final class RemoteTest {
    static int checks;
    static void check(boolean result) {
        if (!result) throw new AssertionError("remote check " + (checks + 1));
        checks++;
    }
    static boolean down(int key) { return service.onKeyEvent(new KeyEvent(ACTION_DOWN, key, 0)); }
    static boolean up(int key) { return service.onKeyEvent(new KeyEvent(ACTION_UP, key, 0)); }
    static final VoiceService service = new VoiceService();
    public static void main(String[] args) {
        service.onServiceConnected();
        Buttons map = new Buttons(service);
        int blue = KEYCODE_PROG_BLUE, red = KEYCODE_PROG_RED;
        map.assign(Protocol.TOGGLE, blue);
        check(VoiceService.connected() && service.info.flags == 0);
        check(!down(blue) && !up(blue));
        LocalAudio.controlReady = true;
        VoiceService.capabilityChanged();
        check(service.info.eventTypes == 0 && service.info.flags == AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS);
        for (int key : new int[]{KEYCODE_SEARCH, KEYCODE_ASSIST, KEYCODE_VOICE_ASSIST,
                KEYCODE_BACK, KEYCODE_HOME, KEYCODE_POWER, KEYCODE_DPAD_CENTER, KEYCODE_VOLUME_UP}) {
            check(!Buttons.canMap(key) && !down(key) && !up(key));
        }
        check(!down(red) && !up(red));
        check(down(blue));
        for (int n = 1; n <= 15; n++) check(service.onKeyEvent(new KeyEvent(ACTION_DOWN, blue, n)));
        check(up(blue) && AudioControl.calls.equals(Arrays.asList(Protocol.TOGGLE)));
        check(down(blue) && up(blue) && AudioControl.calls.size() == 2);
        // A lost release must not disable a later, independent press.
        check(down(blue) && down(blue) && up(blue) && AudioControl.calls.size() == 4);
        map.assign(Protocol.TV, blue);
        check(map.keyFor(Protocol.TOGGLE) == KEYCODE_UNKNOWN);
        map.assign(Protocol.OPTICAL, red);
        check(down(blue) && up(blue) && down(red) && up(red));
        check(AudioControl.calls.subList(4,6).equals(Arrays.asList(Protocol.TV, Protocol.OPTICAL)));
        MainActivity screen = VoiceService.screen = new MainActivity();
        screen.learning = true;
        check(down(blue) && up(blue) && screen.accepted == blue && screen.action == -1);
        screen.learning = false;
        check(down(red) && up(red) && screen.action == Protocol.OPTICAL && AudioControl.calls.size() == 6);
        VoiceService.screen = null;
        map.assign(Protocol.TV, KEYCODE_UNKNOWN);
        check(!down(blue) && !up(blue));
        LocalAudio.controlReady = false;
        VoiceService.capabilityChanged();
        check(service.info.flags == 0 && !down(red) && !up(red));
        service.onUnbind(null);
        check(!VoiceService.connected() && VoiceService.notice == null);
        System.out.println("Remote: " + checks + " checks passed");
    }
}
class KeyEvent {
    static final int ACTION_DOWN=0, ACTION_UP=1;
    final int action,key,repeat;
    KeyEvent(int a,int k,int n){ action=a;key=k;repeat=n; }
    int getAction(){ return action; }
    int getKeyCode(){ return key; }
    int getRepeatCount(){ return repeat; }
    static int getMaxKeyCode(){ return 400; }
    static String keyCodeToString(int key){ return String.valueOf(key); }
}
class Context {
    static final int MODE_PRIVATE=0;
    final SharedPreferences prefs=new SharedPreferences();
    SharedPreferences getSharedPreferences(String name,int mode){ return prefs; }
}
class SharedPreferences {
    final Map<String,Integer> values=new HashMap<>();
    int getInt(String key,int fallback){ return values.getOrDefault(key,fallback); }
    Editor edit(){ return new Editor(); }
    class Editor {
        Editor remove(String key){ values.remove(key);return this; }
        Editor putInt(String key,int value){ values.put(key,value);return this; }
        void apply(){}
    }
}
class SparseBooleanArray {
    final Set<Integer> held=new HashSet<>();
    boolean get(int key){ return held.contains(key); }
    void put(int key,boolean value){ if(value)held.add(key);else delete(key); }
    void delete(int key){ held.remove(key); }
    void clear(){ held.clear(); }
}
class AccessibilityServiceInfo {
    static final int FLAG_REQUEST_FILTER_KEY_EVENTS=32;
    int eventTypes=-1,flags;
}
class Intent {}
class AccessibilityEvent {}
abstract class AccessibilityService extends Context {
    AccessibilityServiceInfo info=new AccessibilityServiceInfo();
    AccessibilityServiceInfo getServiceInfo(){ return info; }
    void setServiceInfo(AccessibilityServiceInfo s){ info=s; }
    protected abstract boolean onKeyEvent(KeyEvent e);
    protected abstract void onServiceConnected();
    public boolean onUnbind(Intent i){ return false; }
    public void onDestroy(){}
    public abstract void onAccessibilityEvent(AccessibilityEvent e);
    public abstract void onInterrupt();
}
class MainActivity {
    boolean learning;
    int accepted=-1,action=-1;
    boolean recording(){ return learning; }
    void acceptKey(int key){ accepted=key; }
    void change(int value){ action=value; }
    void refreshService(){}
}
class LocalAudio { static boolean controlReady; }
class AudioControl {
    static final List<Integer> calls=new ArrayList<>();
    static void request(Context c,int action,Object unused){ calls.add(action); }
    static void stopRecovery(){}
    static void recover(VoiceService service){}
    static void hush(){}
}
class NoticeReader { static void defaults(Context c){} }
class OutputNotice { OutputNotice(VoiceService s){} void close(){} }
