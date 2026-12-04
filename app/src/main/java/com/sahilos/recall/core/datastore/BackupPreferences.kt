package com.sahilos.recall.core.datastore
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
private val Context.backupDataStore:DataStore<Preferences> by preferencesDataStore(name="backup_preferences")
@Singleton class BackupPreferences @Inject constructor(@ApplicationContext private val context:Context){
 private val dataStore=context.backupDataStore
 companion object{
  val BACKUP_ENABLED=booleanPreferencesKey("backup_enabled")
  val BACKUP_DESTINATION=stringPreferencesKey("backup_destination")
  val BACKUP_AUTO_ENABLED=booleanPreferencesKey("backup_auto_enabled")
  val BACKUP_AUTO_INTERVAL=stringPreferencesKey("backup_auto_interval")
  val BACKUP_LAST_SUCCESS_AT=longPreferencesKey("backup_last_success_at")
  val BACKUP_LAST_FILE_NAME=stringPreferencesKey("backup_last_file_name")
  val BACKUP_LAST_FILE_URI=stringPreferencesKey("backup_last_file_uri")
  val BACKUP_REMINDER_ENABLED=booleanPreferencesKey("backup_reminder_enabled")
  val BACKUP_REMINDER_INTERVAL_DAYS=intPreferencesKey("backup_reminder_interval_days")
  val BACKUP_REMINDER_COUNTDOWN_SEC=intPreferencesKey("backup_reminder_countdown_sec")
  val BACKUP_ENCRYPTION_ENABLED=booleanPreferencesKey("backup_encryption_enabled")
  val BACKUP_ENCRYPTION_HINT=stringPreferencesKey("backup_encryption_hint")
  val BACKUP_KEEP_COUNT=intPreferencesKey("backup_keep_count")
 }
 data class BackupSettings(val enabled:Boolean=false,val destination:String="LOCAL",val autoEnabled:Boolean=false,val autoInterval:String="DAILY",val lastSuccessAt:Long=0L,val lastFileName:String="",val lastFileUri:String="",val reminderEnabled:Boolean=false,val reminderIntervalDays:Int=7,val reminderCountdownSec:Int=10,val encryptionEnabled:Boolean=false,val encryptionHint:String="",val keepCount:Int=5)
 val settings:Flow<BackupSettings>=dataStore.data.map{p->BackupSettings(p[BACKUP_ENABLED]?:false,p[BACKUP_DESTINATION]?:"LOCAL",p[BACKUP_AUTO_ENABLED]?:false,p[BACKUP_AUTO_INTERVAL]?:"DAILY",p[BACKUP_LAST_SUCCESS_AT]?:0L,p[BACKUP_LAST_FILE_NAME]?:"",p[BACKUP_LAST_FILE_URI]?:"",p[BACKUP_REMINDER_ENABLED]?:false,p[BACKUP_REMINDER_INTERVAL_DAYS]?:7,p[BACKUP_REMINDER_COUNTDOWN_SEC]?:10,p[BACKUP_ENCRYPTION_ENABLED]?:false,p[BACKUP_ENCRYPTION_HINT]?:"",p[BACKUP_KEEP_COUNT]?:5)}
 suspend fun updateLastSuccess(fileName:String,uri:String,time:Long){dataStore.edit{it[BACKUP_LAST_SUCCESS_AT]=time;it[BACKUP_LAST_FILE_NAME]=fileName;it[BACKUP_LAST_FILE_URI]=uri}}
}
