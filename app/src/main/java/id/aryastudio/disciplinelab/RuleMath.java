package id.aryastudio.disciplinelab;
import java.time.*;
public final class RuleMath {
 private RuleMath(){}
 public static boolean scheduled(int mask,int from,int to,ZonedDateTime now){int m=now.getHour()*60+now.getMinute(),d=now.getDayOfWeek().getValue()-1; if(from==to)return false; if(from<to)return (mask&(1<<d))!=0&&m>=from&&m<to;return m>=from?(mask&(1<<d))!=0:m<to&&(mask&(1<<((d+6)%7)))!=0;}
 public static boolean limit(long used,int minutes){return minutes>0&&used>=minutes*60000L;}
 public static boolean canEnd(int level,String phrase,String expected){return level==0||(expected!=null&&near(normalize(phrase),normalize(expected)));}
 static String normalize(String s){return s==null?"":java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFKC).toLowerCase(java.util.Locale.ROOT).replaceAll("[\\p{P}\\p{Z}\\s]+", "");}
 static boolean near(String a,String b){if(a.isEmpty()||b.isEmpty()||Math.abs(a.length()-b.length())>1)return false;int i=0,j=0,e=0;while(i<a.length()&&j<b.length()){if(a.charAt(i)==b.charAt(j)){i++;j++;}else{if(++e>1)return false;if(a.length()>=b.length())i++;if(b.length()>=a.length())j++;}}return e+a.length()-i+b.length()-j<=1;}
 public static String cycle(int type,int from,int to,ZonedDateTime z){return (type==1&&from>to&&z.getHour()*60+z.getMinute()<to?z.toLocalDate().minusDays(1):z.toLocalDate()).toString();}
 public static boolean instant(long end,long now){return end>now;}
}
