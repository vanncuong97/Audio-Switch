package vn.cuong.doiloa;

public class FinalTest {
    static int count;
    static void check(boolean ok){if(!ok)throw new AssertionError("case "+count);count++;}
    static final long time=1797246850179L;
    static String line(String words){return "         1797246850.179  1537  1537 I katniss_interactor_StreamingTextView: setFinalRecognizedText("+words+")\r\n";}
    static FinalQuery parse(String words){return FinalQuery.read(line(words),time-50,time+50);}
    static void reject(String text){check(FinalQuery.read(text,time-50,time+50)==null);}
    public static void main(String[] args){
        check(parse("Loa TV").action==Protocol.TV);
        check(parse("Chuyển ra loa ngoài").action==Protocol.OPTICAL);
        check(parse("đổi loa").action==Protocol.TOGGLE);
        check(parse("Đổi qua loa ti vi.").action==Protocol.TV);
        check(FinalQuery.read("--------- beginning of main\r\n"+line("Loa ngoài"),time,time).pid==1537);
        for(String x:new String[]{"","mở YouTube","tìm loa TV","thời tiết hôm nay","mở VTV1",
                "loa ngoài…","loa ngoài...","loa TV và loa ngoài","Đổi loa xong mở phim",
                "tăng âm lượng","loa ngoài ở đâu","loa ngoài nào hay","loa TV Xiaomi",
                "tìm loa TV trên YouTube","đổi loa ngoài cho tivi","loa TV review",
                "chuyển loa ngoài bằng cách nào","loa ngoài nhạc trữ tình","video loa ngoài","loa TV; echo test","loa TV\n","loa TV)","(loa TV"}){
            check(parse(x)==null);
        }
        reject(line("loa TV")+line("loa TV"));
        reject(line("loa TV").replace("setFinal","setPartial"));
        reject(line("loa TV").replace("katniss","app"));
        reject(line("loa TV").replace("1537","0"));
        reject(line("loa TV").replace(" I "," D "));
        reject("error\n"+line("loa TV"));
        reject(line("loa TV")+"not valid");
        reject("--------- beginning of main\n");
        reject(null);
        check(FinalQuery.read(line("loa TV"),time+1,time+3)==null);
        check(FinalQuery.read(line("loa TV"),time-10,time-1)==null);
        check(FinalQuery.read(line("loa TV"),time-400,time+801)==null);
        FinalQuery q=parse("Loa TV");
        check(q.matches(0,0,1,1,true,45,time+128,250));
        check(!q.matches(0,1,1,1,true,45,time+128,250));
        check(!q.matches(1,0,1,1,true,45,time+128,250));
        check(!q.matches(0,0,1,2,true,45,time+128,250));
        check(!q.matches(0,0,1,1,false,45,time+128,250));
        check(!q.matches(0,0,1,1,true,351,time+128,250));
        check(!q.matches(0,0,1,1,true,100,time+820,250));
        check(!q.matches(0,0,1,1,true,100,time+128,4000));
        String read=FinalQuery.request(10073,time);
        check(read.contains("--uid=10073") && read.contains("1797246850.179") && read.contains("-m 1"));
        check(!read.contains(" -c ") && !read.contains("force-stop"));
        for(int uid:new int[]{-1,0,1000,9999,100000}){
            try{FinalQuery.request(uid,time);throw new AssertionError();}catch(IllegalArgumentException ok){check(true);}
        }
        check(q.confirmation().equals("OK_1537\n"));
        check(q.confirmation().equals(parse("loa ngoài").confirmation()));
        check(read.contains("pidof com.google.android.katniss:interactor"));
        check(read.contains("stop-app --user current com.google.android.katniss"));
        check(!read.contains("force-stop") && !read.contains("settings") && !read.contains("youtube"));
        check(read.contains("read -r -t 1 ack") && read.contains("OK_$p") && read.contains("/proc/$p/cmdline"));
        check(read.indexOf("read -r -t 1 ack")<read.indexOf("cmd activity stop-app"));
        check(q.recent(0,1,1,true,100,325,time+15,325));
        check(!q.recent(1,1,1,true,100,325,time+15,325));
        check(!q.recent(0,1,2,true,100,325,time+15,325));
        check(!q.recent(0,1,1,false,100,325,time+15,325));
        check(!q.recent(0,1,1,true,-1,325,time+15,325));
        check(!q.recent(0,1,1,true,100,751,time+15,751));
        check(!q.recent(0,1,1,true,100,325,time+111,325));
        check(!q.recent(0,1,1,true,326,325,time+15,325));
        FinalQuery.Focus focus=new FinalQuery.Focus(1,0,220,300);
        check(focus.accepts(q,1,0,330,time+13,330));
        check(!focus.accepts(q,1,1,330,time+13,330));
        check(!focus.accepts(q,2,0,330,time+13,330));
        check(!focus.accepts(q,1,0,299,time+13,299));
        check(!focus.accepts(q,1,0,411,time+13,411));
        check(!focus.accepts(q,1,0,330,time+91,330));
        check(!focus.accepts(parse("loa ngoài"),1,0,330,time+13,330));
        check(!focus.accepts(parse("Loa TV hay nhất"),1,0,330,time+13,330));
        check(!new FinalQuery.Focus(1,0,100,300).accepts(q,1,0,330,time+13,330));
        check(!new FinalQuery.Focus(1,0,301,300).accepts(q,1,0,330,time+13,330));
        // Regression: a check finishing in 85 ms used to wait another 65 ms.
        // There must be no expiry gap under steady load at this rate.
        for(int work:new int[]{5,20,40,65,80,85,90,95,100}){
            long step=work+FinalQuery.Focus.nextDelay(work);
            check(step>=72 && step<=110 && step>work);
            FinalQuery.Focus ready=new FinalQuery.Focus(1,0,0,work);
            for(int t=work;t<work+step;t++)check(ready.accepts(q,1,0,t,time+6,t));
        }
        check(FinalQuery.Focus.nextDelay(351)==-1);
        check(FinalQuery.Focus.nextDelay(-1)==-1);
        FinalQuery.Timings stats=new FinalQuery.Timings();
        check(stats.summary().isEmpty());
        for(int i=0;i<11;i++)stats.add(i%3==0,i%3==1,i,2,3,4);
        check(stats.summary().split(",").length==8);
        check(stats.summary().startsWith("A3/2/3/4,Q4/2/3/4,F5/2/3/4,"));
        check(stats.summary().endsWith("Q10/2/3/4"));
        VoiceGate g=new VoiceGate();
        g.earlyClose(true);
        g.start(0,1,false);g.sample(100,1,1,false);
        check(g.takeVerified(150,2,1)==-1);
        check(g.takeVerified(150,1,0)==-1);
        check(g.takeVerified(150,1,1)==1);
        check(g.takeVerified(151,1,1)==-1);
        check(g.committed(1,150));
        check(!g.committed(1,149) && !g.committed(2,150));
        g.start(200,1,false);g.sample(220,1,1,false);
        check(!g.committed(1,150));
        check(g.takeVerified(450,1,1)==-1);
        g.reset();check(g.takeVerified(3200,1,1)==-1);
        // While duplicate content callbacks are coalesced, the final text and
        // the active field must both be exact and match the original target.
        g.start(3500,4,false);
        g.sample(3530,4,Protocol.OPTICAL,false);
        FinalQuery outside=parse("Loa ngoài");
        check(!outside.matches(g.pending(),VoiceCommands.parse("Loa ngoài nào hay"),4,4,true,50,time+110,580));
        check(!outside.matches(g.pending(),Protocol.TV,4,4,true,50,time+110,580));
        check(outside.matches(g.pending(),Protocol.OPTICAL,4,4,true,50,time+110,580));
        check(g.takeVerified(3910,4,Protocol.OPTICAL)==Protocol.OPTICAL);
        g.reset();
        check(!g.committed(4,3910));
        System.out.println("Final recognition gates: "+count+" checks passed");
    }
}
