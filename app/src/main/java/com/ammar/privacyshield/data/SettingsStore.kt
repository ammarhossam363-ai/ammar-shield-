package com.ammar.privacyshield.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore("privacy_shield")
data class ShieldSettings(val enabled:Boolean=false, val dim:Int=28, val profile:String="Balanced", val autoPackages:Set<String> = emptySet(), val floating:Boolean=true)
class SettingsStore(private val context:Context) {
    private object K { val dim=intPreferencesKey("dim"); val profile=stringPreferencesKey("profile"); val apps=stringSetPreferencesKey("apps"); val floating=booleanPreferencesKey("floating") }
    val settings = context.store.data.map { p -> ShieldSettings(false,p[K.dim]?:28,p[K.profile]?:"Balanced",p[K.apps]?: emptySet(),p[K.floating]?:true) }
    suspend fun updateDim(v:Int){ context.store.edit { it[K.dim]=v.coerceIn(5,65) } }
    suspend fun updateProfile(v:String){ context.store.edit { it[K.profile]=v } }
    suspend fun updateApps(v:Set<String>){ context.store.edit { it[K.apps]=v } }
    suspend fun updateFloating(v:Boolean){ context.store.edit { it[K.floating]=v } }
}
