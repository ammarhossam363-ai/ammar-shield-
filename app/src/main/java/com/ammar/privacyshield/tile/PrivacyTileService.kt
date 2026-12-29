package com.ammar.privacyshield.tile

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.provider.Settings
import android.net.Uri
import android.os.Build
import com.ammar.privacyshield.service.PrivacyOverlayService

class PrivacyTileService:TileService(){
 override fun onClick(){ super.onClick(); val tile=qsTile ?: return
  if(!Settings.canDrawOverlays(this)){ val i=Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivityAndCollapse(i); return }
  if(tile.state==Tile.STATE_ACTIVE){ startService(Intent(this,PrivacyOverlayService::class.java).setAction(PrivacyOverlayService.ACTION_STOP)); tile.state=Tile.STATE_INACTIVE }
  else { try { val i=Intent(this,PrivacyOverlayService::class.java); if(Build.VERSION.SDK_INT>=26) startForegroundService(i) else startService(i); tile.state=Tile.STATE_ACTIVE }catch(_:Exception){tile.state=Tile.STATE_INACTIVE} }
  tile.updateTile()
 }
 override fun onStartListening(){super.onStartListening(); qsTile?.let{it.state=if(PrivacyOverlayService.isRunning) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE;it.updateTile()} }
}
