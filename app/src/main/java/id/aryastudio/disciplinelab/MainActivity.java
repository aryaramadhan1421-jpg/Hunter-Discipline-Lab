package id.aryastudio.disciplinelab;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import java.util.*;

public final class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Set<String> selected = new HashSet<>();
    private SharedPreferences prefs;
    private Button usage, overlay, notifications, start, stop, choose;
    private TextView status, selection;
    private RadioGroup duration;
    private int minutes=1;
    private final Runnable refresh = new Runnable() { public void run(){ update(); handler.postDelayed(this,500); } };
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); prefs=getSharedPreferences("lab",MODE_PRIVATE); selected.addAll(prefs.getStringSet("selected",Collections.emptySet()));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(Ui.BG);
        LinearLayout root=Ui.column(this); int p=Ui.dp(this,20);root.setPadding(p,p,p,p+Ui.dp(this,20));scroll.addView(root);setContentView(scroll);
        if(Build.VERSION.SDK_INT>=35) root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets bars=i.getInsets(android.view.WindowInsets.Type.systemBars());v.setPadding(p,p+bars.top,p,p+bars.bottom);return i;});
        Ui.add(root,Ui.text(this,"ARYA STUDIO / EXPERIMENT 02",12,Ui.CYAN,true),0);
        Ui.add(root,Ui.text(this,"Hunter Discipline Lab",27,Ui.TEXT,true),8);
        Ui.add(root,Ui.text(this,"Distraction Seal • Native Android experiment\nStandalone • Local only • No Accessibility Service",14,Ui.MUTED,false),6);
        LinearLayout perm=Ui.panel(this);Ui.add(root,perm,20);
        Ui.add(perm,Ui.text(this,"01  Permissions",19,Ui.TEXT,true),0);
        Ui.add(perm,Ui.text(this,"Grant access yourself. Usage access detects the active app; overlay shows the seal; notifications expose the stop action.",14,Ui.MUTED,false),8);
        usage=Ui.button(this,"Usage access",Ui.BG,Ui.CYAN);Ui.add(perm,usage,12);usage.setOnClickListener(v->openSettings(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        overlay=Ui.button(this,"Display over other apps",Ui.BG,Ui.CYAN);Ui.add(perm,overlay,8);overlay.setOnClickListener(v->openSettings(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
        notifications=Ui.button(this,"Notifications",Ui.BG,Ui.CYAN);Ui.add(perm,notifications,8);notifications.setOnClickListener(v->{if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},9);else openSettings(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));});
        LinearLayout apps=Ui.panel(this);Ui.add(root,apps,14);Ui.add(apps,Ui.text(this,"02  Select distractions",19,Ui.TEXT,true),0);selection=Ui.text(this,"",14,Ui.MUTED,false);Ui.add(apps,selection,8);
        choose=Ui.button(this,"Choose installed apps",Ui.BG,Ui.CYAN);Ui.add(apps,choose,10);choose.setOnClickListener(v->pick());
        Ui.add(apps,Ui.text(this,"Only user-installed launcher apps are listed. System apps, phone, home and this lab are protected.",13,Ui.MUTED,false),8);
        LinearLayout session=Ui.panel(this);Ui.add(root,session,14);Ui.add(session,Ui.text(this,"03  Run a seal test",19,Ui.TEXT,true),0);
        duration=new RadioGroup(this);duration.setOrientation(RadioGroup.HORIZONTAL);
        for(int m:new int[]{1,5,25}){RadioButton b1=new RadioButton(this);b1.setId(View.generateViewId());b1.setText(m+" min");b1.setTextColor(Ui.TEXT);b1.setTextSize(15);duration.addView(b1,new RadioGroup.LayoutParams(0,-2,1));if(m==1)b1.setChecked(true);b1.setOnClickListener(v->minutes=m);}
        Ui.add(session,duration,8);start=Ui.button(this,"Start seal test",Ui.CYAN,Ui.BG);Ui.add(session,start,10);start.setOnClickListener(v->startTest());
        stop=Ui.button(this,"Stop / emergency unlock",Ui.BG,Ui.RED);Ui.add(session,stop,8);stop.setOnClickListener(v->{stopService(new Intent(this,SealService.class));update();});
        status=Ui.text(this,"",14,Ui.TEXT,false);Ui.add(session,status,12);
        Ui.add(root,Ui.text(this,"After starting, go home and open a selected app. Keep Play Protect enabled. Stop is always available from the notification or overlay. No reboot persistence.",14,Ui.MUTED,false),14);
        update();
    }
    private void openSettings(Intent i){try{startActivity(i);}catch(RuntimeException e){Toast.makeText(this,"Settings unavailable on this phone",Toast.LENGTH_LONG).show();}}
    private boolean hasNotifications(){return (Build.VERSION.SDK_INT<33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED) && getSystemService(android.app.NotificationManager.class).areNotificationsEnabled();}
    private void pick(){
        SortedMap<String,String> map=DeviceAccess.candidates(this);if(map.isEmpty()){Toast.makeText(this,"No eligible user-installed apps",Toast.LENGTH_LONG).show();return;}
        List<String> keys=new ArrayList<>(map.keySet());keys.sort(Comparator.comparing(map::get,String.CASE_INSENSITIVE_ORDER));
        String[] labels=new String[keys.size()];boolean[] checks=new boolean[keys.size()];Set<String> draft=new HashSet<>(selected);
        for(int i=0;i<keys.size();i++){labels[i]=map.get(keys.get(i))+"\n"+keys.get(i);checks[i]=draft.contains(keys.get(i));}
        new android.app.AlertDialog.Builder(this).setTitle("Seal these apps").setMultiChoiceItems(labels,checks,(d,i,on)->{if(on)draft.add(keys.get(i));else draft.remove(keys.get(i));}).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{selected.clear();selected.addAll(draft);selected.retainAll(map.keySet());prefs.edit().putStringSet("selected",new HashSet<>(selected)).apply();update();}).show();
    }
    private void startTest(){
        if(SealService.active || !DeviceAccess.usage(this)||!DeviceAccess.overlay(this)||!hasNotifications())return;
        selected.retainAll(DeviceAccess.candidates(this).keySet());if(selected.isEmpty()){update();return;}
        Intent i=new Intent(this,SealService.class).putExtra("minutes",minutes).putStringArrayListExtra("apps",new ArrayList<>(selected));
        try{startForegroundService(i);status.setText("Starting…");}catch(RuntimeException e){status.setText("Start failed: "+e.getClass().getSimpleName());}
    }
    private void update(){if(status==null)return;boolean u=DeviceAccess.usage(this),o=DeviceAccess.overlay(this),n=hasNotifications(),a=SealService.active;
        usage.setText("Usage access  •  "+(u?"Allowed":"Grant"));overlay.setText("Display over apps  •  "+(o?"Allowed":"Grant"));notifications.setText("Notifications  •  "+(n?"Allowed":"Grant"));
        ArrayList<String> names=new ArrayList<>();for(String s:selected)names.add(DeviceAccess.label(this,s));Collections.sort(names);selection.setText(names.isEmpty()?"No applications selected":String.join(", ",names));
        start.setEnabled(!a&&u&&o&&n&&!selected.isEmpty());choose.setEnabled(!a);stop.setEnabled(a);for(int j=0;j<duration.getChildCount();j++)duration.getChildAt(j).setEnabled(!a);
        start.setAlpha(start.isEnabled()?1f:.45f);stop.setAlpha(a?1f:.55f);
        status.setText((a?"ACTIVE  •  "+SealService.timeLabel()+" remaining":"IDLE")+"\n"+SealService.diagnostic+"\nBlocked encounters: "+SealService.encounters);
    }
    @Override protected void onResume(){super.onResume();handler.removeCallbacks(refresh);handler.post(refresh);}
    @Override protected void onPause(){handler.removeCallbacks(refresh);super.onPause();}
}
