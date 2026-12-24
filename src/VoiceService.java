package vn.cuong.doiloa;

import android.accessibilityservice.AccessibilityService;
import android.util.SparseBooleanArray;
import android.view.KeyEvent;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.content.Context;
import android.view.accessibility.AccessibilityWindowInfo;
import android.os.Handler;
import android.text.Spanned;
import android.os.Looper;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;

/**
 * One service handles remote keys, notices and optional Google TV voice shortcuts. No microphone. A confirmed shortcut uses local ADB only.
 * Only the non-editable user_query field is eligible, never suggestion/response text.
 */
public final class VoiceService extends AccessibilityService {
    static MainActivity screen;
    static OutputNotice notice;
    private Buttons buttons;
    private final SparseBooleanArray consumed = new SparseBooleanArray();

    @Override protected boolean onKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        if (key==KeyEvent.KEYCODE_ASSIST || key==KeyEvent.KEYCODE_VOICE_ASSIST
                || key==KeyEvent.KEYCODE_SEARCH) {
            if(event.getAction()==KeyEvent.ACTION_DOWN && event.getRepeatCount()==0) VoiceService.micDown();
            return false;
        }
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
        VoiceService.manualOverride();
        if (screen != null) screen.change(action);
        else AudioControl.request(this, action, null);
        return true;
    }

    static boolean connected(){return active!=null;}
    private boolean listening;
    // Older systems do not offer the complete query confirmation / dismissal flow.
    // Keep the remote and the offline announcements independent of Assistant events.
    static boolean supportsVoice(){return android.os.Build.VERSION.SDK_INT>=33;}
    static boolean enabled(Context c){
        return supportsVoice() && c.getSharedPreferences("voice",MODE_PRIVATE).getBoolean("listen",true);
    }
    static void enable(Context c,boolean on){
        c.getSharedPreferences("voice",MODE_PRIVATE).edit().putBoolean("listen",on).apply();
        capabilityChanged();
    }
    static void capabilityChanged(){
        if(active!=null){
            active.cancel();
            active.micPending=false;
            active.window=-1;
            active.configureInput();
        }
        refresh();
    }
    static final String GOOGLE="com.google.android.katniss";
    private static final String ID=GOOGLE+":id/";
    private static final String QUERY=ID+"user_query";
    private static final int NONE=VoiceCommands.NONE;
    static volatile VoiceService active;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final VoiceGate gate=new VoiceGate();
    private int window=-1;
    private long lastMic=-60000, lastStart=-60000, lastSeen=-60000;
    private boolean micPending, wasEmpty=true;
    // Anonymous counters, memory only. No event, node, recognized text or audio is retained.
    private int events, fields, commands, requests, noSource, windows, speech, mic, misses;
    private int checks, rejected, closed, revived, errors, emptyCount, textEvents, ok, lastResult=-1;
    private int notVisible, remaining;
    private String plateState="none";
    private long closeDelay, eventLag, firstScan;
    private boolean newQuery;
    int deferred, dropped;
    static String state(){
        VoiceService s=active;
        if(s==null || !s.listening)return "off";
        return "on events="+s.events+" fields="+s.fields+" matched="+s.commands+
                " sent="+s.requests+" windows="+s.windows+" speech="+s.speech+" mic="+s.mic+
                " noSource="+s.noSource+" misses="+s.misses+" rechecks="+s.checks+
                " revised="+s.rejected+" closed="+s.closed+" fresh="+s.revived+" errors="+s.errors+
                " empty="+s.emptyCount+" text="+s.textEvents+" changed="+s.ok+" last="+s.lastResult+
                " plate="+s.plateState+" ms="+s.closeDelay+" gone="+s.notVisible+" remaining="+s.remaining+
                " waitAudio="+s.deferred+" dropAudio="+s.dropped+
                " lag="+s.eventLag+" scan="+s.firstScan+
                " selective=true watch="+s.watches+" verified="+s.confirmed+
                " missed="+s.missed+" invalid="+s.invalid+" stops="+s.stopped+
                " stopFault="+s.stopFault+" stopLag="+s.stopLag+
                " readMs="+s.readMs+" queueMs="+s.queueMs+" checkMs="+s.checkMs+
                " ackMs="+s.ackMs+" merged="+s.merged+" quick="+s.quick+" warm="+s.warmed+" overlap="+s.overlapped+
                " timing="+s.times.summary();
    }
    static void micDown(){
        VoiceService s=active;
        if(s!=null && s.listening){
            s.cancel();
            AudioControl.hush();
            s.mic++;
            s.lastMic=SystemClock.uptimeMillis();
            s.micPending=true;
        }
    }
    static void manualOverride(){
        VoiceService s=active;
        if(s!=null) {s.cancel();s.micPending=false;s.wasEmpty=false;s.lastSeen=SystemClock.uptimeMillis();}
    }
    private void configureInput(){
        listening=LocalAudio.controlReady && enabled(this);
        AccessibilityServiceInfo info=getServiceInfo();
        info.packageNames=new String[]{GOOGLE};
        info.eventTypes=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                | AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
                | AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED;
        if(supportsVoice())info.eventTypes|=AccessibilityEvent.TYPE_SPEECH_STATE_CHANGE;
        // Only request the window of Google's own user_query node. Never enumerate other apps.
        if(LocalAudio.controlReady)info.flags |= AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        else info.flags &= ~AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        if(listening)info.flags |= AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
                | AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
        else{
            info.eventTypes=0;
            info.flags &= ~(AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS |
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS);
        }
        setServiceInfo(info);
    }
    @Override protected void onServiceConnected(){
        if(notice!=null)notice.close();
        notice=new OutputNotice(this);
        buttons=new Buttons(this);
        configureInput();
        gate.earlyClose(true);
        try{
            android.content.pm.ApplicationInfo google=getPackageManager().getApplicationInfo(GOOGLE,0);
            if((google.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM)!=0)googleUid=google.uid;
        }catch(Exception ignored){googleUid=-1;}
        active=this;
        NoticeReader.defaults(this);
        AudioControl.stopRecovery();
        AudioControl.recover(this);
        refresh();
    }
    private static void refresh(){
        if(screen!=null)screen.refreshService();
    }
    // Only while a matching Katniss voice field is visible. No background log listener.
    private static final java.util.concurrent.ExecutorService QUERY_IO=
        java.util.concurrent.Executors.newSingleThreadExecutor();
    private LocalAudio.VoiceLink pending, warm;
    private final java.util.concurrent.ExecutorService viewChecks=
            java.util.concurrent.Executors.newSingleThreadExecutor();
    private static final class Watch {
        volatile boolean cancelled;
        volatile FinalQuery.Focus focus;
    }
    private Watch watch;
    private int warmed, overlapped;
    private final FinalQuery.Timings times=new FinalQuery.Timings();
    private void cancelWatch(){
        if(watch!=null){watch.cancelled=true;watch=null;}
    }
    private void warmLink(){
        if(warm!=null || pending!=null || attempted || active!=this || !listening
                || !LocalAudio.controlReady || AudioControl.pairing || googleUid<10000 || googleUid>=100000)return;
        LocalAudio.VoiceLink link=new LocalAudio.VoiceLink();
        warm=link;
        QUERY_IO.execute(()->{
            try{if(!link.prepare())link.close();}
            catch(Exception unavailable){link.close();}
        });
        main.postDelayed(()->{if(warm==link){warm=null;link.close();}},3500);
    }
    private static boolean foreground(AccessibilityWindowInfo w,int id){
        return w!=null && w.getId()==id && w.isActive() && w.isFocused()
                && w.getType()==AccessibilityWindowInfo.TYPE_SYSTEM;
    }
    // Recheck only while an exact command is pending. A snapshot contains no
    // node or transcript. Never make the final callback wait for this worker.
    private void checkAhead(int id,Watch token){
        viewChecks.execute(()->{
            try{
                long previous=SystemClock.uptimeMillis(),until=previous+1650;
                for(int i=0;i<18 && !token.cancelled;i++){
                    long pause=i==0 ? 42 : FinalQuery.Focus.nextDelay(SystemClock.uptimeMillis()-previous);
                    if(pause<0)return;
                    Thread.sleep(pause);
                    if(token.cancelled || active!=this || !LocalAudio.controlReady || AudioControl.pairing)return;
                    long start=SystemClock.uptimeMillis();
                    if(start>until)return;
                    previous=start;
                    AccessibilityNodeInfo root=activeRoot();
                    if(token.cancelled)return;
                    if(!google(root,id) || named(root,"keyboard_input")!=null){token.focus=null;return;}
                    if(token.cancelled)return;
                    AccessibilityNodeInfo n=named(root,"user_query");
                    if(token.cancelled)return;
                    if(!eligible(n,id)){token.focus=null;return;}
                    CharSequence t=currentText(n);
                    int action=VoiceCommands.parse(t);
                    if(action==NONE || composing(t) || VoiceCommands.unfinished(t)){
                        token.focus=null;
                        if(action==NONE)return;
                        continue;
                    }
                    if(!foreground(n.getWindow(),id)){token.focus=null;return;}
                    if(token.cancelled)return;
                    token.focus=new FinalQuery.Focus(id,action,start,SystemClock.uptimeMillis());
                }
            }catch(InterruptedException interrupted){Thread.currentThread().interrupt();}
            catch(RuntimeException stale){token.focus=null;}
        });
    }
    private boolean attempted;
    private int googleUid=-1, watches, confirmed, missed, invalid, stopped, stopFault;
    private long stopLag, readMs, queueMs, checkMs, ackMs;
    private int merged, quick;
    private long candidateAt=-1;
    private void cancelLink(){
        candidateAt=-1;
        cancelWatch();
        if(warm!=null){warm.close();warm=null;}
        LocalAudio.VoiceLink old=pending;
        pending=null;
        if(old!=null)old.close();
    }
    private void waitForFinal(long now){
        if(gate.pending()==NONE || gate.done() || attempted || pending!=null)return;
        if(active!=this || !gate.live(now,window) || AudioControl.pairing)return;
        attempted=true;
        if(googleUid<10000 || googleUid>=100000){
            missed++;plateState="uid";return;
        }
        long since=System.currentTimeMillis()-FinalQuery.LOOKBACK;
        int uid=googleUid,id=window;
        boolean reuse=warm!=null && !warm.closed();
        LocalAudio.VoiceLink link=reuse ? warm : new LocalAudio.VoiceLink();
        if(reuse)warmed++;
        warm=null;
        pending=link;
        watches++;plateState="waiting";
        QUERY_IO.execute(()->{
            try{
                FinalQuery answer=link.readFinal(uid,since);
                long received=SystemClock.uptimeMillis();
                long lag=answer==null ? 0 : System.currentTimeMillis()-answer.at;
                Runnable finish=()->decide(link,answer,id,false,received,lag);
                // One final result, ahead of any remaining animation callbacks.
                if(answer!=null)main.postAtFrontOfQueue(finish);
                else main.post(finish);
            }catch(Exception unavailable){
                link.close();
                main.post(()->decide(link,null,id,true,0,0));
            }
        });
    }
    private void decide(LocalAudio.VoiceLink link,FinalQuery answer,int id,boolean ioError,long received,long lag){
        if(pending!=link){link.close();return;}
        pending=null;
        FinalQuery.Focus checkedAhead=watch==null ? null : watch.focus;
        cancelWatch();
        boolean sent=false;
        try{
            if(answer==null){
                if(ioError)AudioControl.recover(this);
                missed++;plateState=ioError?"unavailable":"notFinal";return;
            }
            long start=SystemClock.uptimeMillis();
            readMs=lag;
            queueMs=start-received;
            if(active!=this || !listening || !LocalAudio.controlReady || window!=id || !gate.live(start,id)
                || gate.done() || gate.pending()==NONE || AudioControl.pairing
                || (screen!=null && screen.recording())
                || !answer.valid(System.currentTimeMillis(),link.elapsed())){
                invalid++;plateState="late";return;
            }
            checks++;
            int reread=gate.pending();
            boolean ahead=checkedAhead!=null && checkedAhead.accepts(answer,id,reread,start,
                    System.currentTimeMillis(),link.elapsed());
            boolean usedRecent=false;
            if(ahead){
                overlapped++;
            }else{
                AccessibilityNodeInfo root=activeRoot();
                if(!google(root,id)){invalid++;plateState="notVoice";return;}
                if(!foreground(root.getWindow(),id)){invalid++;plateState="notFocused";return;}
                boolean fresh=answer.recent(reread,id,id,true,candidateAt,
                        SystemClock.uptimeMillis(),System.currentTimeMillis(),link.elapsed());
                if(fresh){quick++;usedRecent=true;}
                else{
                    if(named(root,"keyboard_input")!=null){invalid++;plateState="notVoice";return;}
                    AccessibilityNodeInfo field=named(root,"user_query");
                    if(field==null || (field==root && !field.refresh()) || !eligible(field,id)){
                        invalid++;plateState="changed";return;
                    }
                    CharSequence visible=currentText(field);
                    if(composing(visible) || VoiceCommands.unfinished(visible)){
                        invalid++;plateState="partial";return;
                    }
                    reread=VoiceCommands.parse(visible);
                }
            }
            long now=SystemClock.uptimeMillis();
            checkMs=now-start;
            if(gate.pending()==Protocol.TOGGLE && answer.action==reread && reread!=Protocol.TOGGLE)
                gate.sample(now,id,reread,false);
            if(!answer.matches(gate.pending(),reread,id,id,true,checkMs,
                    System.currentTimeMillis(),link.elapsed())){
                invalid++;plateState="mismatch";return;
            }
            if(!LocalAudio.controlReady){cancel();return;}
            int action=gate.takeVerified(now,id,reread);
            if(action==NONE){invalid++;plateState="duplicate";return;}
            confirmed++;
            requests++;
            closeDelay=gate.stableFor(now);
            long checked=SystemClock.elapsedRealtime();
            stopLag=System.currentTimeMillis()-answer.at;
            plateState="stopping";
            sent=true;
            final boolean recentField=usedRecent;
            final long spentQueued=queueMs, spentChecking=checkMs;
            // Give the verified dismissal first use of the local shell. Hand off
            // audio on completion or after 125 ms, once only, never after a new
            // microphone session, manual override or service teardown.
            Runnable audio=new Runnable(){
                private boolean fired;
                public void run(){
                    if(fired)return;
                    fired=true;
                    if(active==VoiceService.this && listening && gate.committed(id,now)
                            && LocalAudio.controlReady && !AudioControl.pairing
                            && (screen==null || !screen.recording()))route(action);
                    else dropped++;
                }
            };
            QUERY_IO.execute(()->{
                boolean ok=false;
                try{ok=link.stopOnce(answer,checked);}catch(Exception ignored){}
                finally{link.close();}
                boolean accepted=ok;
                long completed=System.currentTimeMillis()-answer.at;
                main.post(()->{
                    main.removeCallbacks(audio);
                    audio.run();
                    ackMs=completed;
                    times.add(ahead,recentField,lag,spentQueued,spentChecking,accepted ? completed : -1);
                    if(accepted)stopped++;else stopFault++;
                    if(id==window && gate.done())plateState=accepted?"stopAccepted":"stopSkipped";
                });
            });
            main.postDelayed(audio,125);
            observeClose(id);
        }catch(RuntimeException stale){
            errors++;plateState="lost";
        }finally{
            if(!sent){link.close();gate.reset();candidateAt=-1;}
        }
    }
    private void cancel(){
        cancelLink();
        gate.reset();
    }
    private void stopListening(){
        cancel();micPending=false;
        listening=false;
        consumed.clear();
        buttons=null;
        if(active==this){
            active=null;
            AudioControl.stopRecovery();
            if(notice!=null){notice.close();notice=null;}
        }
        refresh();
    }
    @Override public boolean onUnbind(Intent intent) {
        stopListening();return super.onUnbind(intent);
    }
    @Override public void onDestroy(){stopListening();viewChecks.shutdownNow();super.onDestroy();}
    @Override public void onInterrupt(){cancel();}
    private static boolean google(AccessibilityNodeInfo n,int id) {
        return n!=null && id>=0 && n.getWindowId()==id && GOOGLE.contentEquals(
            n.getPackageName()==null?"":n.getPackageName());
    }
    private static AccessibilityNodeInfo named(AccessibilityNodeInfo root,String key) {
        if(root==null)return null;
        String full=ID+key;
        if(full.equals(root.getViewIdResourceName()) && root.isVisibleToUser())return root;
        List<AccessibilityNodeInfo> found=root.findAccessibilityNodeInfosByViewId(full);
        for(AccessibilityNodeInfo n:found) {
            if(google(n,root.getWindowId()) && full.equals(n.getViewIdResourceName())
                    && n.isVisibleToUser())return n;
        }
        return null;
    }
    private static boolean resultVisible(AccessibilityNodeInfo root) {
        return named(root,"response")!=null || named(root,"compact_results_container")!=null
                || named(root,"fullscreen_results_container")!=null;
    }
    private AccessibilityNodeInfo activeRoot(){
        return android.os.Build.VERSION.SDK_INT>=33?getRootInActiveWindow(0):getRootInActiveWindow();
    }
    private static boolean eligible(AccessibilityNodeInfo n,int id) {
        return google(n,id) && QUERY.equals(n.getViewIdResourceName()) && n.isVisibleToUser()
                && !n.isEditable() && !n.isPassword() && (android.os.Build.VERSION.SDK_INT<34 || !n.isAccessibilityDataSensitive());
    }
    private void begin(long now,int id,boolean speech) {
        window=id;lastStart=now;micPending=false;
        cancelLink();attempted=false;
        gate.start(now,id,speech);
        warmLink();
        newQuery=true;
        if(speech)AudioControl.hush();
    }
    private static CharSequence currentText(AccessibilityNodeInfo n){
        CharSequence t=n.getText();
        return t!=null && t.length()>0 ? t : n.getContentDescription();
    }
    private static boolean composing(CharSequence text){
        if(!(text instanceof Spanned))return false;
        Spanned s=(Spanned)text;
        for(Object mark:s.getSpans(0,s.length(),Object.class)){
            if((s.getSpanFlags(mark)&Spanned.SPAN_COMPOSING)!=0)return true;
        }
        return false;
    }
    boolean assistantBusy(){
        if(!listening)return false;
        // Only queried after a voice command, never for media playback or a remote shortcut.
        if(VoiceAudio.recognition(this)==1 || VoiceAudio.assistantSpeaking(this))return true;
        try{
            AccessibilityNodeInfo root=activeRoot();
            return google(root,window) && (named(root,"user_query")!=null || resultVisible(root));
        }catch(RuntimeException ignored){return false;}
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if(active!=this || !listening || event==null || event.getPackageName()==null
                || !GOOGLE.contentEquals(event.getPackageName()) || event.isPassword())return;
        try { inspect(event); } catch (RuntimeException gone) { errors++;cancel(); }
    }
    private void inspect(AccessibilityEvent event) {
        long now=SystemClock.uptimeMillis();
        int eventId=event.getWindowId(),kind=event.getEventType();
        if(now-event.getEventTime()>2000 || AudioControl.pairing ||
                (screen!=null && screen.recording())) {cancel();return;}
        events++;
        if(supportsVoice() && kind==AccessibilityEvent.TYPE_SPEECH_STATE_CHANGE){
            speech++;
            int flags=event.getSpeechStateChangeTypes();
            if((flags&AccessibilityEvent.SPEECH_STATE_LISTENING_START)!=0) {
                if(eventId>=0)begin(now,eventId,true);
                else micDown();
                wasEmpty=true;
            }
            if((flags&AccessibilityEvent.SPEECH_STATE_LISTENING_END)!=0 &&
                    (eventId<0 || eventId==window)) {gate.endSpeech();waitForFinal(now);}
            return;
        }
        if(eventId<0)return;
        if(kind==AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED || kind==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                || eventId!=window){
            candidateAt=-1;
            cancelWatch();
        }
        // A pending final read already has an eligible candidate. Avoid blocking
        // the main thread with repeated tree scans during Google's animation.
        // decide() checks the live window and requires an independent final
        // command. Stale, ambiguous or revised candidates need the full scan.
        if(kind==AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED && pending!=null
                && !micPending && gate.live(now,eventId) && window==eventId){
            merged++;
            return;
        }
        boolean changed=false;
        if(kind==AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED){
            AccessibilityNodeInfo source=event.getSource();
            if(!google(source,eventId))noSource++;
            else if(QUERY.equals(source.getViewIdResourceName())){changed=true;textEvents++;}
        }
        AccessibilityNodeInfo root=activeRoot();
        if(!google(root,eventId)){misses++;return;}
        windows++;
        boolean fresh=(micPending && now-lastMic<VoiceGate.MAX_TIME);
        if(fresh || window!=eventId) {
            begin(now,eventId,false);
            wasEmpty=true;
        }
        // Most events are from the opening animation, with no query yet.
        AccessibilityNodeInfo n=named(root,"user_query");
        if(n==null){
            wasEmpty=true;
            if(gate.pending()!=NONE){
                if(named(root,"keyboard_input")!=null)cancel();
                else {closed++;cancel();}
            }
            return;
        }
        if(!eligible(n,eventId) || named(root,"keyboard_input")!=null){
            wasEmpty=true;cancel();return;
        }
        fields++;
        CharSequence text=currentText(n);
        boolean empty=text==null || text.length()==0;
        if(empty)emptyCount++;
        int action=empty?NONE:VoiceCommands.parse(text);
        if((gate.done() || !gate.live(now,eventId)) &&
                ((wasEmpty && now-lastStart>1500) || (changed && now-lastSeen>2000))) {
            revived++;
            begin(now,eventId,false);
        }
        if(newQuery){newQuery=false;AudioControl.hush();}
        wasEmpty=empty;
        lastSeen=now;
        if(gate.done() || !gate.live(now,eventId))return;
        if(action!=NONE && gate.pending()!=action){
            commands++;
            eventLag=now-event.getEventTime();
            firstScan=SystemClock.uptimeMillis()-now;
        }
        if(gate.pending()!=NONE && action!=gate.pending()){
            rejected++;
            if(action==NONE){cancel();return;}
        }
        candidateAt=action!=NONE && !composing(text) && !VoiceCommands.unfinished(text)
                ? SystemClock.uptimeMillis() : -1;
        gate.sample(now,eventId,action,false);
        waitForFinal(now);
        // Reuse the first verified foreground check during the gap before the
        // worker's first scan. The same short lifetime and final checks apply.
        if(action!=NONE && pending!=null && watch==null){
            Watch token=new Watch();
            watch=token;
            if(candidateAt>=0 && foreground(n.getWindow(),eventId))
                token.focus=new FinalQuery.Focus(eventId,action,now,SystemClock.uptimeMillis());
            checkAhead(eventId,token);
        }
    }
    private void observeClose(int id){
        // Diagnostic only. No delayed key, attempt, or second dismiss.
        main.postDelayed(()->{
            if(active!=this || window!=id || !gate.done())return;
            try{
                AccessibilityNodeInfo current=activeRoot();
                if(google(current,id) && named(current,"user_query")!=null)remaining++;
                else notVisible++;
            }catch(RuntimeException ignored){}
        },380);
    }
    private void route(int action){
        AudioControl.requestVoice(this,action,result->{
            lastResult=result;
            if(result==Protocol.CHANGED || result==Protocol.CHANGED+1)ok++;
            if(active==this && screen!=null)screen.voiceResult(result);
        });
    }
}
