package vn.cuong.doiloa;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parse exactly one final Android TV recognizer event. Keep only a command, PID and time. */
final class FinalQuery {
    static final int NONE=VoiceCommands.NONE;
    static final long LOOKBACK=650, MAX_AGE=800, MAX_PENDING=3800, MAX_RECHECK=350;
    private static final Pattern ENTRY=Pattern.compile(
        "^ *([0-9]{10})\\.([0-9]{3}) +([1-9][0-9]{0,7}) +[1-9][0-9]{0,7} +I +"+
        "katniss_interactor_StreamingTextView: setFinalRecognizedText\\(([^\\r\\n()]{1,56})\\)$");
    final int action,pid;
    final long at;
    private FinalQuery(int code,int process,long when){action=code;pid=process;at=when;}
    static boolean command(int code){
        return code==Protocol.TV || code==Protocol.OPTICAL || code==Protocol.TOGGLE;
    }
    // Only integers from Android PackageManager and the local clock enter this request.
    static String request(int uid,long since){
        if(uid<10000 || uid>=100000 || since<1000000000000L || since>=10000000000000L)
            throw new IllegalArgumentException();
        // One bounded, non-interactive exec stream. Prepare the process check while
        // speech is still underway. Only a numeric, one-time acknowledgement from
        // the verified app path can release the fixed action. No eval, no shell input.
        return "p=$(pidof com.google.android.katniss:interactor); "+
            "case \"$p\" in ''|*[!0-9]*) exit 1;; esac; "+
            "timeout 4 logcat -b main --uid="+uid+" -v epoch -T '"+
            String.format(Locale.ROOT,"%d.%03d",since/1000,since%1000)+
            "' -e '^setFinalRecognizedText' -m 1 -s katniss_interactor_StreamingTextView:I && "+
            "echo DOILOA_WAIT && IFS= read -r -t 1 ack && [ \"$ack\" = \"OK_$p\" ] && "+
            "IFS= read -r -d '' app < \"/proc/$p/cmdline\" && "+
            "[ \"$app\" = 'com.google.android.katniss:interactor' ] && "+
            "cmd activity stop-app --user current com.google.android.katniss && echo DOILOA_STOP_OK";
    }
    static FinalQuery read(String response,long since,long now){
        if(response==null || response.length()>2048 || since>now)return null;
        FinalQuery found=null;
        for(String line:response.split("[\\r\\n]+")){
            if(line.isEmpty() || line.equals("--------- beginning of main"))continue;
            if(found!=null)return null;
            Matcher m=ENTRY.matcher(line);
            if(!m.matches())return null;
            long stamp=Long.parseLong(m.group(1))*1000+Integer.parseInt(m.group(2));
            if(stamp<since || now<stamp || now-stamp>MAX_AGE)return null;
            String words=m.group(4);
            int action=VoiceCommands.parse(words);
            if(!command(action) || VoiceCommands.unfinished(words))return null;
            found=new FinalQuery(action,Integer.parseInt(m.group(3)),stamp);
        }
        return found;
    }
    boolean valid(long wall,long elapsed){
        return command(action) && wall>=at && wall-at<=MAX_AGE && elapsed>=0 && elapsed<=MAX_PENDING;
    }
    boolean matches(int pending,int reread,int window,int current,boolean focusedSystem,
            long check,long wall,long elapsed){
        return valid(wall,elapsed) && action==pending && action==reread && window>=0 &&
                current==window && focusedSystem && check>=0 && check<=MAX_RECHECK;
    }
    // The foreground view and the independent final record must agree.
    // A stale / incomplete candidate falls back to a fresh full field lookup.
    boolean recent(int code,int id,int current,boolean focused,long seen,long now,long wall,long elapsed){
        return seen>=0 && now>=seen && now-seen<=650 && wall>=at && wall-at<=110 &&
                matches(code,code,id,current,focused,0,wall,elapsed);
    }
    // A bounded, recently completed foreground recheck overlaps recognition.
    // Only numeric state survives it. Fail closed when the recheck is stale.
    static final class Focus {
        final int window,action;
        final long started,finished;
        Focus(int id,int target,long start,long end){
            window=id;action=target;started=start;finished=end;
        }
        // Schedule from the START of the previous check. Waiting for another
        // full period after e.g. 90 ms of work would leave a gap each cycle.
        static long nextDelay(long work){
            if(work<0 || work>MAX_RECHECK)return -1;
            return Math.max(8,72-work);
        }
        boolean accepts(FinalQuery answer,int id,int candidate,long now,long wall,long elapsed){
            return answer!=null && started>=0 && finished>=started && now>=finished &&
                    now-finished<=110 && now-started<=225 && id==window &&
                    answer.matches(candidate,action,id,window,true,finished-started,wall,elapsed)
                    && wall-answer.at<=90;
        }
    }
    // Diagnostic samples contain durations only. Never write the search text,
    // target, user, PID, wall clock or a session identifier to these counters.
    static final class Timings {
        private final String[] recent=new String[8];
        private int next,count;
        void add(boolean ahead,boolean recentField,long read,long queued,long checked,long ack){
            recent[next]=(ahead ? "A" : recentField ? "Q" : "F")+read+"/"+queued+"/"+checked+"/"+ack;
            next=(next+1)%recent.length;
            if(count<recent.length)count++;
        }
        String summary(){
            StringBuilder out=new StringBuilder();
            for(int i=0;i<count;i++){
                if(i>0)out.append(',');
                out.append(recent[(next+recent.length-count+i)%recent.length]);
            }
            return out.toString();
        }
    }
    String confirmation(){
        if(pid<1 || !command(action))throw new IllegalStateException();
        return "OK_"+pid+"\n";
    }
}
