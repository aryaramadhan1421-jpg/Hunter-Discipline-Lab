package id.aryastudio.disciplinelab;
import java.util.Set;
final class SessionRules {
    enum Mode { NORMAL, FLEX, STRICT;
        static Mode parse(String s){try{return valueOf(s);}catch(RuntimeException e){return NORMAL;}}
    }
    static final String PHRASE="I choose to end my focus session.";
    static long durationMs(int minutes){if(minutes<1||minutes>180)throw new IllegalArgumentException("Duration must be 1–180 minutes");return minutes*60_000L;}
    static long exitDelay(Mode m){return m==Mode.STRICT?60_000:m==Mode.FLEX?10_000:0;}
    static boolean canExit(Mode m,long requested,long now,String phrase){return requested>=0&&now>=requested&&now-requested>=exitDelay(m)&&(m!=Mode.STRICT||PHRASE.equals(phrase));}
    static long breakUntil(Mode m,boolean used,long now,long deadline){return m==Mode.FLEX&&!used&&deadline>now?Math.min(deadline,now+300_000):0;}
    static boolean shouldSeal(boolean active,boolean unlocked,boolean authorized,String foreground,Set<String> selected,Set<String> protectedApps){return active&&unlocked&&authorized&&foreground!=null&&selected.contains(foreground)&&!protectedApps.contains(foreground);}
    static long remaining(long deadline,long now){return Math.max(0,deadline-now);}
}
