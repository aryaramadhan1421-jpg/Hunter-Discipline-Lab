package id.aryastudio.disciplinelab;

import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public final class SealService extends Service {
    private static final String CHANNEL="seal_lab", STOP="id.aryastudio.disciplinelab.STOP";
    static volatile boolean active=false;
    static volatile long deadline=0;
    static volatile int encounters=0;
    static volatile String diagnostic="Ready for a local test";
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Set<String> selected=new HashSet<>(), protectedApps=new HashSet<>();
    private WindowManager windows;
    private UsageStatsManager usage;
    private PowerManager power;
    private KeyguardManager keyguard;
    private View cover;
    private TextView clock;
    private String foreground, foregroundClass, coveredPackage;
    private long cursor=0, lastWall=0;
    private final Runnable poll=new Runnable(){public void run(){if(!active)return;try{tick();}catch(RuntimeException e){end("Stopped safely: "+e.getClass().getSimpleName());}if(active)handler.postDelayed(this,900);}};
    static String timeLabel(){long seconds=(SessionRules.remaining(deadline,SystemClock.elapsedRealtime())+999)/1000;return String.format(Locale.US,"%02d:%02d",seconds/60,seconds%60);}
    @Override public IBinder onBind(Intent i){return null;}
    @Override public void onCreate(){super.onCreate();windows=getSystemService(WindowManager.class);usage=getSystemService(UsageStatsManager.class);power=getSystemService(PowerManager.class);keyguard=getSystemService(KeyguardManager.class);getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,"Distraction Seal",NotificationManager.IMPORTANCE_LOW));}
    @Override public int onStartCommand(Intent i,int flags,int startId){
        if(i==null || STOP.equals(i.getAction())){end("Stopped by user");return START_NOT_STICKY;}
        if(active)return START_NOT_STICKY;
        try{
            int minutes=i.getIntExtra("minutes",1);long length=SessionRules.durationMs(minutes);
            ArrayList<String> requested=i.getStringArrayListExtra("apps");selected.clear();if(requested!=null)selected.addAll(requested);
            selected.retainAll(DeviceAccess.candidates(this).keySet());protectedApps=DeviceAccess.protectedApps(this);selected.removeAll(protectedApps);
            if(selected.isEmpty() || !DeviceAccess.usage(this)||!DeviceAccess.overlay(this)||!getSystemService(NotificationManager.class).areNotificationsEnabled()){end("Required permissions or apps missing");return START_NOT_STICKY;}
            Notification notice=notification();if(Build.VERSION.SDK_INT>=34)startForeground(11,notice,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(11,notice);
            encounters=0;deadline=SystemClock.elapsedRealtime()+length;active=true;diagnostic="Monitoring selected apps locally";foreground=null;foregroundClass=null;cursor=System.currentTimeMillis()-10_000;lastWall=System.currentTimeMillis();handler.post(poll);
        }catch(RuntimeException e){end("Start failed: "+e.getClass().getSimpleName());}
        return START_NOT_STICKY;
    }
    private Notification notification(){
        PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,SealService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent open=PendingIntent.getActivity(this,2,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_lock_lock).setContentTitle("Distraction Seal active").setContentText("Tap Stop to unlock immediately").setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Stop seal",stop).build()).build();
    }
    private void tick(){
        if(SessionRules.remaining(deadline,SystemClock.elapsedRealtime())==0){end("Test complete — all apps released");return;}
        if(!DeviceAccess.usage(this)||!DeviceAccess.overlay(this)||!getSystemService(NotificationManager.class).areNotificationsEnabled()){end("Permission revoked — released");return;}
        if(!power.isInteractive()||keyguard.isKeyguardLocked()){removeCover();foreground=null;foregroundClass=null;cursor=System.currentTimeMillis()-1500;return;}
        long now=System.currentTimeMillis();if(now<lastWall || now-lastWall>30_000){foreground=null;foregroundClass=null;cursor=now-1500;removeCover();}lastWall=now;
        UsageEvents events=usage.queryEvents(Math.max(0,cursor),now+1);if(events==null){end("Usage events unavailable — released");return;}
        UsageEvents.Event event=new UsageEvents.Event();long latest=cursor;
        while(events.hasNextEvent()){
            events.getNextEvent(event);latest=Math.max(latest,event.getTimeStamp());int type=event.getEventType();String pkg=event.getPackageName();String cls=event.getClassName();
            if(type==1){foreground=pkg;foregroundClass=cls;} // MOVE_TO_FOREGROUND / ACTIVITY_RESUMED
            else if((type==2 || type==23) && Objects.equals(pkg,foreground) && Objects.equals(cls,foregroundClass)){foreground=null;foregroundClass=null;} // PAUSED / STOPPED
            else if(type==16 || type==17 || type==26){foreground=null;foregroundClass=null;} // screen off, keyguard shown, shutdown
        }
        cursor=latest; // replay same-millisecond events in original order; retain last observed activity
        boolean seal=SessionRules.shouldSeal(active,true,true,foreground,selected,protectedApps);
        if(seal){if(!Objects.equals(coveredPackage,foreground)||cover==null)showCover(foreground);if(clock!=null)clock.setText(timeLabel());}
        else removeCover();
        diagnostic=foreground==null?"Waiting for app activity":"Detected: "+DeviceAccess.label(this,foreground)+(seal?" • sealed":" • allowed");
    }
    private void showCover(String pkg){
        removeCover();LinearLayout outer=Ui.column(this);outer.setBackgroundColor(Ui.BG);outer.setGravity(Gravity.CENTER);int padding=Ui.dp(this,24);outer.setPadding(padding,padding,padding,padding);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);LinearLayout panel=Ui.panel(this);panel.setGravity(Gravity.CENTER_HORIZONTAL);scroll.addView(panel);outer.addView(scroll,new LinearLayout.LayoutParams(-1,-2));
        TextView tag=Ui.text(this,"SYSTEM / DISTRACTION SEAL",14,Ui.CYAN,true);tag.setGravity(Gravity.CENTER);Ui.add(panel,tag,4);
        TextView title=Ui.text(this,"App sealed",27,Ui.TEXT,true);title.setGravity(Gravity.CENTER);Ui.add(panel,title,20);
        TextView label=Ui.text(this,DeviceAccess.label(this,pkg),18,Ui.MUTED,false);label.setGravity(Gravity.CENTER);Ui.add(panel,label,8);
        clock=Ui.text(this,timeLabel(),42,Ui.CYAN,true);clock.setGravity(Gravity.CENTER);Ui.add(panel,clock,12);
        TextView help=Ui.text(this,"Return to Home using your system navigation. This seal releases automatically when the timer ends.",15,Ui.MUTED,false);help.setGravity(Gravity.CENTER);Ui.add(panel,help,12);
        Button emergency=Ui.button(this,"Stop test / unlock now",Ui.BG,Ui.RED);Ui.add(panel,emergency,20);emergency.setOnClickListener(v->end("Emergency unlock — stopped by user"));
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.OPAQUE);lp.gravity=Gravity.CENTER;
        windows.addView(outer,lp);cover=outer;coveredPackage=pkg;encounters++;
    }
    private void removeCover(){if(cover!=null){try{windows.removeViewImmediate(cover);}catch(RuntimeException ignored){}cover=null;}clock=null;coveredPackage=null;}
    private void end(String reason){active=false;deadline=0;diagnostic=reason;handler.removeCallbacks(poll);removeCover();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
    @Override public void onDestroy(){if(active){active=false;deadline=0;diagnostic="Service stopped — apps released";}handler.removeCallbacks(poll);removeCover();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
