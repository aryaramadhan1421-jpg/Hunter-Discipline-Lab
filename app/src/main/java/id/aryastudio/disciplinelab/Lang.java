package id.aryastudio.disciplinelab;
import android.content.Context;
final class Lang {
    static String code(Context c){return c.getSharedPreferences("lab",0).getString("language","en");}
    static String t(Context c,String en,String id,String ja){switch(code(c)){case "id":return id;case "ja":return ja;default:return en;}}
}
