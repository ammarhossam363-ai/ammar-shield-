package com.ammar.privacyshield.service

import android.app.*
import android.content.*
import android.graphics.PixelFormat
import android.os.*
import android.view.*
import android.widget.FrameLayout
import android.graphics.Color
import android.provider.Settings
import com.ammar.privacyshield.MainActivity
import com.ammar.privacyshield.data.SettingsStore
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class PrivacyOverlayService : Service() {
    private val scope = CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
    private var overlay: View? = null
    private var windowManager: WindowManager? = null
    private var usageHandler: Handler? = null
    private var lastPackage = ""
    override fun onBind(intent: Intent?) = null
    override fun onCreate() { super.onCreate(); windowManager=getSystemService(WINDOW_SERVICE) as WindowManager }
    override fun onStartCommand(intent:Intent?, flags:Int, startId:Int):Int {
        when(intent?.action){ ACTION_STOP -> { stopOverlay(); stopSelf(); return START_NOT_STICKY }; ACTION_UPDATE -> scope.launch { render((SettingsStore(this@PrivacyOverlayService).settings.first()).dim) }; else -> Unit }
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        try { startForeground(NOTIFICATION_ID, notification()) } catch (_:Exception) { stopSelf(); return START_NOT_STICKY }
        scope.launch {
            val s = SettingsStore(this@PrivacyOverlayService).settings.first()
            render(s.dim)
            if (s.autoPackages.isNotEmpty() && hasUsageAccess()) startUsageWatcher(s.autoPackages)
        }
        return START_NOT_STICKY
    }
    private fun notification():Notification {
        val channel="privacy_shield"
        if(Build.VERSION.SDK_INT>=26){ val nm=getSystemService(NotificationManager::class.java); nm.createNotificationChannel(NotificationChannel(channel,"Privacy Shield",NotificationManager.IMPORTANCE_LOW)) }
        val stop=PendingIntent.getService(this,1,Intent(this,PrivacyOverlayService::class.java).setAction(ACTION_STOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val open=PendingIntent.getActivity(this,2,Intent(this,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this,channel).setSmallIcon(android.R.drawable.ic_lock_lock).setContentTitle("Privacy Shield is active").setContentText("Tap Stop to restore the original screen").setContentIntent(open).addAction(Notification.Action.Builder(null,"STOP",stop).build()).setOngoing(true).build()
    }
    private fun render(dim:Int){
        if(overlay!=null){
            overlay?.let { v ->
                val p=v.layoutParams as WindowManager.LayoutParams
                p.alpha=dim.coerceIn(5,65)/100f
                try { windowManager?.updateViewLayout(v,p) } catch (_:Exception) { stopOverlayOnly() }
            }
            isRunning = overlay != null
            return
        }
        val v=FrameLayout(this).apply { setBackgroundColor(Color.BLACK); isClickable=false; isFocusable=false }
        val type=if(Build.VERSION.SDK_INT>=26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        val lp=WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT,WindowManager.LayoutParams.MATCH_PARENT,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,PixelFormat.TRANSLUCENT)
        lp.alpha=dim.coerceIn(5,65)/100f
        try {
            windowManager?.addView(v,lp)
            overlay=v
            isRunning = true
        } catch (_:Exception) {
            isRunning = false
            stopSelf()
        }
    }
    private fun hasUsageAccess(): Boolean {
        return try {
            val appOps = getSystemService(APP_OPS_SERVICE) as android.app.AppOpsManager
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(android.app.AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), packageName) == android.app.AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) { false }
    }
    private fun startUsageWatcher(selected:Set<String>){
        val usm=getSystemService(USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
        usageHandler=Handler(Looper.getMainLooper())
        val task=object:Runnable{ override fun run(){ try {
            val now=System.currentTimeMillis(); val events=usm.queryEvents(now-15_000,now); val e=android.app.usage.UsageEvents.Event(); var top=""
            while(events.hasNextEvent()){ events.getNextEvent(e); if(e.eventType==android.app.usage.UsageEvents.Event.MOVE_TO_FOREGROUND || e.eventType==android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED) top=e.packageName }
            if(top.isNotBlank() && top!=lastPackage){ lastPackage=top; if(top in selected) scope.launch { render(SettingsStore(this@PrivacyOverlayService).settings.first().dim) } else stopOverlayOnly() }
        }catch(_:Exception){}; usageHandler?.postDelayed(this,2500) } }
        usageHandler?.post(task)
    }
    private fun stopOverlayOnly(){ try{ overlay?.let{windowManager?.removeView(it)} }catch(_:Exception){}; overlay=null; isRunning=false }
    private fun stopOverlay(){ usageHandler?.removeCallbacksAndMessages(null); stopOverlayOnly(); isRunning=false; stopForeground(STOP_FOREGROUND_REMOVE) }
    override fun onDestroy(){ stopOverlay(); scope.cancel(); super.onDestroy() }
    companion object { @Volatile var isRunning:Boolean = false; const val ACTION_STOP="com.ammar.privacyshield.STOP"; const val ACTION_UPDATE="com.ammar.privacyshield.UPDATE"; const val NOTIFICATION_ID=4102 }
}
