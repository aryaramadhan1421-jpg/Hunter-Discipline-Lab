package id.aryastudio.disciplinelab;
import java.time.*;
public class RulesTest {
 static int n;static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}static ZonedDateTime at(String date){return LocalDateTime.parse(date).atZone(ZoneId.of("Asia/Jakarta"));}
 public static void main(String[] args){
 check(RuleMath.scheduled(1,1260,360,at("2026-12-07T21:00")));check(RuleMath.scheduled(1,1260,360,at("2026-12-08T05:59")));check(!RuleMath.scheduled(1,1260,360,at("2026-12-08T06:00")));check(!RuleMath.scheduled(1,1260,360,at("2026-12-08T21:00")));check(!RuleMath.scheduled(1,1260,360,at("2026-12-07T05:00")));check(RuleMath.scheduled(64,1260,360,at("2026-12-07T03:00")));check(!RuleMath.scheduled(0,1260,360,at("2026-12-07T22:00")));check(!RuleMath.scheduled(127,360,360,at("2026-12-07T06:00")));check(RuleMath.scheduled(1,540,600,at("2026-12-07T09:00")));check(!RuleMath.scheduled(1,540,600,at("2026-12-07T10:00")));check(!RuleMath.scheduled(1,540,600,at("2026-12-08T09:30")));
 check(RuleMath.limit(1800000,30));check(!RuleMath.limit(1799999,30));check(!RuleMath.limit(0,0));check(RuleMath.limit(900000+900000,30));check(!RuleMath.limit(900000,30));check(RuleMath.instant(100,99));check(!RuleMath.instant(100,100));check(!RuleMath.instant(100,101));check(RuleMath.canEnd(0,null,null));check(RuleMath.canEnd(1,"test","test"));check(!RuleMath.canEnd(1,"wrong","test"));check(RuleMath.canEnd(2,"test","test"));check(!RuleMath.canEnd(2,null,"test"));check(!RuleMath.canEnd(2,"TEST","test"));System.out.println(n+"/"+n+" rule tests passed");}
}
