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
    static final String REQUEST="request_exit", CONFIRM="confirm_exit", CANCEL="cancel_exit", BREAK="break", RESUME="resume";
    static volatile boolean active=false;
    static volatile long deadline=0;
    static volatile int encounters=0;
    static volatile SessionRules.Mode mode=SessionRules.Mode.NORMAL;
    static volatile long exitRequested=-1, temporaryUntil=0;
    static volatile boolean breakUsed=false;
    static volatile int interval=400;
    static volatile String diagnostic="Ready for a local test";
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Set<String> selected=new HashSet<>(), protectedApps=new HashSet<>();
    private WindowManager windows;
    private UsageStatsManager usage;
    private PowerManager power;
    private KeyguardManager keyguard;
    private View cover;
    private TextView clock;
    private String foreground, foregroundClass, coveredPackage, lastReportedPackage, lastReportedLabel;
    private long cursor=0, lastWall=0;
    private final Runnable poll=new Runnable(){public void run(){if(!active)return;try{tick();}catch(RuntimeException e){end("Stopped safely: "+e.getClass().getSimpleName());}if(active)handler.postDelayed(this,power.isInteractive()&&!keyguard.isKeyguardLocked()?interval:1200);}};
    static String timeLabel(){long seconds=(SessionRules.remaining(deadline,SystemClock.elapsedRealtime())+999)/1000;return String.format(Locale.US,"%02d:%02d",seconds/60,seconds%60);}
    @Override public IBinder onBind(Intent i){return null;}
    @Override public void onCreate(){super.onCreate();windows=getSystemService(WindowManager.class);usage=getSystemService(UsageStatsManager.class);power=getSystemService(PowerManager.class);keyguard=getSystemService(KeyguardManager.class);getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,"Distraction Seal",NotificationManager.IMPORTANCE_LOW));}
    @Override public int onStartCommand(Intent i,int flags,int startId){
        if(i==null || STOP.equals(i.getAction())){end("Stopped by user");return START_NOT_STICKY;}
        if(active){
            String action=i.getAction();long now=SystemClock.elapsedRealtime();
            if(REQUEST.equals(action)&&exitRequested<0)exitRequested=now;
            else if(CANCEL.equals(action))exitRequested=-1;
            else if(CONFIRM.equals(action)&&SessionRules.canExit(mode,exitRequested,now,i.getStringExtra("phrase")))end("Session ended by user");
            else if(BREAK.equals(action)){long until=SessionRules.breakUntil(mode,breakUsed,now,deadline);if(until>0){temporaryUntil=until;breakUsed=true;removeCover();}}
            else if(RESUME.equals(action))temporaryUntil=0;
            return START_NOT_STICKY;
        }
        if(i.getAction()!=null){stopSelf();return START_NOT_STICKY;}
        try{
            int minutes=i.getIntExtra("minutes",1);long length=SessionRules.durationMs(minutes);
            ArrayList<String> requested=i.getStringArrayListExtra("apps");selected.clear();if(requested!=null)selected.addAll(requested);
            selected.retainAll(DeviceAccess.candidates(this).keySet());protectedApps=DeviceAccess.protectedApps(this);selected.removeAll(protectedApps);
            if(selected.isEmpty() || !DeviceAccess.usage(this)||!DeviceAccess.overlay(this)||!getSystemService(NotificationManager.class).areNotificationsEnabled()){end("Required permissions or apps missing");return START_NOT_STICKY;}
            mode=SessionRules.Mode.parse(i.getStringExtra("mode"));interval=i.getIntExtra("interval",400)==250?250:400;exitRequested=-1;temporaryUntil=0;breakUsed=false;
            Notification notice=notification();if(Build.VERSION.SDK_INT>=34)startForeground(11,notice,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(11,notice);
            encounters=0;deadline=SystemClock.elapsedRealtime()+length;active=true;diagnostic="Monitoring selected apps locally";foreground=null;foregroundClass=null;cursor=System.currentTimeMillis()-10_000;lastWall=System.currentTimeMillis();handler.post(poll);
        }catch(RuntimeException e){end("Start failed: "+e.getClass().getSimpleName());}
        return START_NOT_STICKY;
    }
    private Notification notification(){
        PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,SealService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent open=PendingIntent.getActivity(this,2,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_lock_lock).setContentTitle(tr("Distraction Seal active","Segel distraksi aktif","集中シール作動中")).setContentText(mode.name()+" • "+tr("Open session controls","Buka kontrol sesi","セッション操作を開く")).setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,tr("Controls","Kontrol","操作"),open).build()).addAction(new Notification.Action.Builder(null,tr("Emergency unlock","Buka darurat","緊急解除"),stop).build()).build();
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
        boolean seal=SystemClock.elapsedRealtime()>=temporaryUntil && SessionRules.shouldSeal(active,true,true,foreground,selected,protectedApps);
        if(seal){if(!Objects.equals(coveredPackage,foreground)||cover==null)showCover(foreground);if(clock!=null)clock.setText(timeLabel());}
        else removeCover();
        if(!Objects.equals(foreground,lastReportedPackage)){lastReportedPackage=foreground;lastReportedLabel=foreground==null?null:DeviceAccess.label(this,foreground);}
        diagnostic=foreground==null?tr("Waiting for app activity","Menunggu aktivitas aplikasi","アプリの操作を待機中"):tr("Detected: ","Terdeteksi: ","検出：")+lastReportedLabel+(seal?tr(" • sealed"," • disegel"," • 制限中"):tr(" • allowed"," • diizinkan"," • 許可"));
    }
    private void showCover(String pkg){
        removeCover();LinearLayout outer=Ui.column(this);outer.setBackgroundColor(Ui.BG);outer.setGravity(Gravity.CENTER);int padding=Ui.dp(this,24);outer.setPadding(padding,padding,padding,padding);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);LinearLayout panel=Ui.panel(this);panel.setGravity(Gravity.CENTER_HORIZONTAL);scroll.addView(panel);outer.addView(scroll,new LinearLayout.LayoutParams(-1,-2));
        TextView tag=Ui.text(this,"HUNTER DISCIPLINE / "+mode.name(),13,Ui.CYAN,true);tag.setGravity(Gravity.CENTER);Ui.add(panel,tag,4);
        ImageView appIcon=new ImageView(this);try{appIcon.setImageDrawable(getPackageManager().getApplicationIcon(pkg));}catch(android.content.pm.PackageManager.NameNotFoundException ignored){}LinearLayout.LayoutParams iconParams=new LinearLayout.LayoutParams(Ui.dp(this,64),Ui.dp(this,64));iconParams.topMargin=Ui.dp(this,18);panel.addView(appIcon,iconParams);
        TextView title=Ui.text(this,tr("DISTRACTION SEALED","DISTRAKSI DISEGEL","アプリを制限中"),25,Ui.TEXT,true);title.setGravity(Gravity.CENTER);Ui.add(panel,title,20);
        TextView label=Ui.text(this,DeviceAccess.label(this,pkg),18,Ui.MUTED,false);label.setGravity(Gravity.CENTER);Ui.add(panel,label,8);
        clock=Ui.text(this,timeLabel(),42,Ui.CYAN,true);clock.setGravity(Gravity.CENTER);Ui.add(panel,clock,12);
        TextView help=Ui.text(this,tr("Return Home or open session controls. The seal releases when the timer ends.","Kembali ke Home atau buka kontrol sesi. Segel berakhir saat waktu habis.","ホームに戻るか操作画面を開いてください。時間終了で解除されます。"),15,Ui.MUTED,false);help.setGravity(Gravity.CENTER);Ui.add(panel,help,12);
        Button controls=Ui.button(this,tr("Session controls","Kontrol sesi","セッション操作"),Ui.CYAN,Ui.BG);Ui.add(panel,controls,20);controls.setOnClickListener(v->{try{startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP));}catch(RuntimeException e){Toast.makeText(this,tr("Open controls from the notification","Buka kontrol dari notifikasi","通知から操作画面を開いてください"),Toast.LENGTH_LONG).show();}});
        Button emergency=Ui.button(this,tr("Emergency unlock","Buka darurat","緊急解除"),Ui.BG,Ui.RED);Ui.add(panel,emergency,10);emergency.setOnClickListener(v->end("Emergency unlock — stopped by user"));
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.OPAQUE);lp.gravity=Gravity.CENTER;
        windows.addView(outer,lp);cover=outer;coveredPackage=pkg;encounters++;
    }
    private String tr(String en,String id,String ja){return Lang.t(this,en,id,ja);}
    private void removeCover(){if(cover!=null){try{windows.removeViewImmediate(cover);}catch(RuntimeException ignored){}cover=null;}clock=null;coveredPackage=null;}
    private void end(String reason){active=false;deadline=0;diagnostic=reason;handler.removeCallbacks(poll);removeCover();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
    @Override public void onDestroy(){if(active){active=false;deadline=0;diagnostic="Service stopped — apps released";}handler.removeCallbacks(poll);removeCover();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
