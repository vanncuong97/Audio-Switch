package vn.cuong.doiloa;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.util.SparseBooleanArray;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

/** Keep the existing component name so upgrades preserve the TV's accessibility setting.
 * Only remote key events are needed for shortcuts and the confirmation overlay.
 */
public final class VoiceService extends AccessibilityService {
    static volatile VoiceService active;
    static MainActivity screen;
    static OutputNotice notice;
    private Buttons buttons;
    private final SparseBooleanArray consumed = new SparseBooleanArray();

    @Override protected boolean onKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        if (consumed.get(key)) {
            if (event.getAction() == KeyEvent.ACTION_UP) {
                consumed.delete(key);
                return true;
            }
            if (event.getRepeatCount() > 0) return true;
            // A lost key-up must not block the next independent press.
            consumed.delete(key);
        }
        if (!LocalAudio.controlReady) return false;
        if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() != 0
                || buttons == null || !Buttons.canMap(key)) return false;
        if (screen != null && screen.recording()) {
            consumed.put(key, true);
            screen.acceptKey(key);
            return true;
        }
        int action = buttons.actionFor(key);
        if (action < 0) return false;
        consumed.put(key, true);
        if (screen != null) screen.change(action);
        else AudioControl.request(this, action, null);
        return true;
    }

    static boolean connected() { return active != null; }

    static void capabilityChanged() {
        if (active != null) active.configureInput();
        refresh();
    }

    private void configureInput() {
        AccessibilityServiceInfo info = getServiceInfo();
        if (info == null) return;
        info.eventTypes = 0;
        if (LocalAudio.controlReady) info.flags |= AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        else info.flags &= ~AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        setServiceInfo(info);
    }

    @Override protected void onServiceConnected() {
        if (notice != null) notice.close();
        notice = new OutputNotice(this);
        buttons = new Buttons(this);
        configureInput();
        active = this;
        NoticeReader.defaults(this);
        AudioControl.stopRecovery();
        AudioControl.recover(this);
        refresh();
    }

    private static void refresh() {
        if (screen != null) screen.refreshService();
    }

    private void disconnect() {
        consumed.clear();
        buttons = null;
        if (active == this) {
            active = null;
            AudioControl.stopRecovery();
            if (notice != null) { notice.close(); notice = null; }
        }
        refresh();
    }

    @Override public boolean onUnbind(Intent intent) {
        disconnect();
        return super.onUnbind(intent);
    }
    @Override public void onDestroy() { disconnect(); super.onDestroy(); }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() { AudioControl.hush(); }
}
