package com.ammar.privacyshield

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ammar.privacyshield.data.SettingsStore
import com.ammar.privacyshield.service.PrivacyOverlayService
import kotlinx.coroutines.launch

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState); setContent { ShieldApp() }}
}

@Composable fun ShieldApp(){
 val ctx= LocalContext.current; val store= remember { SettingsStore(ctx) }; val scope= rememberCoroutineScope()
 val lifecycleOwner = LocalLifecycleOwner.current
 val settings by store.settings.collectAsState(initial=com.ammar.privacyshield.data.ShieldSettings())
 var active by remember { mutableStateOf(PrivacyOverlayService.isRunning) }
 DisposableEffect(lifecycleOwner) {
  val observer = LifecycleEventObserver { _, event ->
   if (event == Lifecycle.Event.ON_RESUME) active = PrivacyOverlayService.isRunning
  }
  lifecycleOwner.lifecycle.addObserver(observer)
  onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
 }
 val bg=Color(0xFF0D0F18); val card=Color(0xFF191C29); val accent=Color(0xFF9A8CFF)
 MaterialTheme(colorScheme=darkColorScheme(primary=accent,background=bg,surface=card)) {
  Surface(Modifier.fillMaxSize(),color=bg){ Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
   Row(verticalAlignment=Alignment.CenterVertically){ Column(Modifier.weight(1f)){ Text("PRIVACY SHIELD",color=Color.White,fontWeight=FontWeight.Bold,letterSpacing=2.sp); Text("HONOR 400 Lite edition",color=Color.LightGray,fontSize=12.sp) }; Icon(Icons.Rounded.Shield,color=accent,contentDescription=null,modifier=Modifier.size(34.dp)) }
   Card(colors=CardDefaults.cardColors(containerColor=card),shape=RoundedCornerShape(28.dp)) { Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
    Box(Modifier.size(112.dp).background(if(active) accent.copy(alpha=.18f) else Color(0xFF25283A),RoundedCornerShape(56.dp)),contentAlignment=Alignment.Center){ Icon(Icons.Rounded.VisibilityOff,null,tint=if(active) accent else Color.Gray,modifier=Modifier.size(48.dp)) }
    Text(if(active) "Privacy protection is ON" else "Your screen is clear",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.SemiBold)
    Text(if(active) "Software dimming layer active" else "Tap to enable visual dimming",color=Color.LightGray,fontSize=13.sp)
    Button(onClick={ if(!active){ if(!Settings.canDrawOverlays(ctx)){ctx.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}")))} else { active=startShield(ctx) } } else { stopShield(ctx); active=false } },modifier=Modifier.fillMaxWidth().height(54.dp),shape=RoundedCornerShape(18.dp)) { Text(if(active) "TURN PRIVACY OFF" else "TURN PRIVACY ON",fontWeight=FontWeight.Bold) }
    Text("Protection: ${settings.profile}",color=accent,fontSize=13.sp)
   } }
   Text("QUICK CONTROLS",color=Color.LightGray,fontSize=12.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
   Card(colors=CardDefaults.cardColors(containerColor=card),shape=RoundedCornerShape(22.dp)){ Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
    Text("Screen dimming",color=Color.White,fontWeight=FontWeight.SemiBold)
    Row(verticalAlignment=Alignment.CenterVertically){ Slider(value=settings.dim.toFloat(),onValueChange={scope.launch{store.updateDim(it.toInt())}; if(active) ctx.startService(Intent(ctx,PrivacyOverlayService::class.java).setAction(PrivacyOverlayService.ACTION_UPDATE))},valueRange=5f..65f,modifier=Modifier.weight(1f)); Text("${settings.dim}%",color=accent,modifier=Modifier.width(48.dp)) }
    Text("Choose a preset",color=Color.LightGray,fontSize=13.sp)
    Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){ listOf("Light","Balanced","Strong","Maximum").forEach { name -> FilterChip(selected=settings.profile==name,onClick={scope.launch{store.updateProfile(name);store.updateDim(when(name){"Light"->12;"Balanced"->28;"Strong"->42;else->58})}},label={Text(name,fontSize=11.sp)}) } }
   } }
   Card(colors=CardDefaults.cardColors(containerColor=card),shape=RoundedCornerShape(22.dp)){ Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
    Row(verticalAlignment=Alignment.CenterVertically){ Icon(Icons.Rounded.Apps,null,tint=accent); Spacer(Modifier.width(8.dp)); Text("Automatic protection",color=Color.White,fontWeight=FontWeight.SemiBold) }
    Text("Select apps to activate the dimming layer when they come to the foreground.",color=Color.LightGray,fontSize=12.sp)
    val apps=listOf("WhatsApp" to "com.whatsapp","Instagram" to "com.instagram.android","Messenger" to "com.facebook.orca","Facebook" to "com.facebook.katana","Gallery" to "com.hihonor.photos","Photos" to "com.google.android.apps.photos")
    apps.forEach { (label,pkg)-> Row(verticalAlignment=Alignment.CenterVertically){ Checkbox(checked=pkg in settings.autoPackages,onCheckedChange={v->scope.launch{store.updateApps(if(v) settings.autoPackages+pkg else settings.autoPackages-pkg)}}); Text(label,color=Color.White) } }
    OutlinedButton(onClick={ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))},modifier=Modifier.fillMaxWidth()){ Text("Grant Usage Access") }
   } }
   Card(colors=CardDefaults.cardColors(containerColor=card),shape=RoundedCornerShape(22.dp)){ Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
    Text("HONOR device setup",color=Color.White,fontWeight=FontWeight.SemiBold)
    Text("Overlay permission: ${if(Settings.canDrawOverlays(ctx)) "Granted" else "Required"}",color=if(Settings.canDrawOverlays(ctx)) Color(0xFF7ED9A5) else Color(0xFFFFB86B))
    Button(onClick={ctx.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:${ctx.packageName}")))},modifier=Modifier.fillMaxWidth()){Text("Allow display over other apps")}
    OutlinedButton(onClick={ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))},modifier=Modifier.fillMaxWidth()){Text("Battery optimization settings")}
    OutlinedButton(onClick={ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:${ctx.packageName}")))},modifier=Modifier.fillMaxWidth()){Text("Open app settings")}
   } }
   Text("Safety: overlay is non-touchable. Stop it from the persistent notification if anything looks wrong.",color=Color.Gray,fontSize=11.sp)
   Text("Privacy Shield • v1.0.0",color=Color.Gray,fontSize=11.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
  } }
 }
}
private fun startShield(ctx:Context):Boolean { val i=Intent(ctx,PrivacyOverlayService::class.java); return try{ if(android.os.Build.VERSION.SDK_INT>=26) ctx.startForegroundService(i) else ctx.startService(i); true }catch(_:Exception){ false } }
private fun stopShield(ctx:Context){ ctx.startService(Intent(ctx,PrivacyOverlayService::class.java).setAction(PrivacyOverlayService.ACTION_STOP)) }
