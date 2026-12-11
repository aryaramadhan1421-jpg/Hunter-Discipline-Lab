package id.aryastudio.disciplinelab;
import java.util.Set;
public class RulesTest {
    static int count=0;
    static void check(boolean x){if(!x)throw new AssertionError("Case "+(count+1));count++;}
    public static void main(String[] args){
        Set<String> selected=Set.of("social","phone"), safe=Set.of("phone");
        check(SessionRules.shouldSeal(true,true,true,"social",selected,safe));
        check(!SessionRules.shouldSeal(false,true,true,"social",selected,safe));
        check(!SessionRules.shouldSeal(true,false,true,"social",selected,safe));
        check(!SessionRules.shouldSeal(true,true,false,"social",selected,safe));
        check(!SessionRules.shouldSeal(true,true,true,"phone",selected,safe));
        check(!SessionRules.shouldSeal(true,true,true,"notes",selected,safe));
        check(!SessionRules.shouldSeal(true,true,true,null,selected,safe));
        check(SessionRules.durationMs(1)==60000);
        check(SessionRules.durationMs(5)==300000);
        check(SessionRules.durationMs(25)==1500000);
        try{SessionRules.durationMs(0);throw new AssertionError();}catch(IllegalArgumentException expected){count++;}
        check(SessionRules.remaining(100,120)==0);
        check(SessionRules.remaining(100,25)==75);
        System.out.println(count+"/"+count+" core rule tests passed");
    }
}
