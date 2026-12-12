package id.aryastudio.disciplinelab;
import java.time.*;
public final class RuleMath {
 private RuleMath(){}
 public static boolean scheduled(int mask,int from,int to,ZonedDateTime now){int m=now.getHour()*60+now.getMinute(),d=now.getDayOfWeek().getValue()-1; if(from==to)return false; if(from<to)return (mask&(1<<d))!=0&&m>=from&&m<to;return m>=from?(mask&(1<<d))!=0:m<to&&(mask&(1<<((d+6)%7)))!=0;}
 public static boolean limit(long used,int minutes){return minutes>0&&used>=minutes*60000L;}
 public static boolean canEnd(int level,String phrase,String expected){return level==0||(expected!=null&&expected.equals(phrase));}
 public static boolean instant(long end,long now){return end>now;}
}
