package com.sahilos.recall.data.local.backup
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton
@Singleton class BackupFileManager @Inject constructor(){
 val json=Json{prettyPrint=true;ignoreUnknownKeys=true;encodeDefaults=true}
 fun fileName():String{return "recall-backup-"+SimpleDateFormat("yyyyMMdd-HHmm",Locale.getDefault()).format(Date())+".recallbackup"}
 fun sha256(vararg s:String):String{val md=MessageDigest.getInstance("SHA-256");s.forEach{md.update(it.toByteArray(Charsets.UTF_8))};return md.digest().joinToString(""){"%02x".format(it)}}
 fun buildZip(tasks:List<TaskBackupDto>,ideas:List<IdeaBackupDto>,prefs:PreferencesBackupDto,appVersion:String,password:String?):ByteArray{
  val enc=password!=null
  val tJson=json.encodeToString(tasks);val iJson=json.encodeToString(ideas);val pJson=json.encodeToString(prefs)
  val tOut=if(enc)BackupCryptoManager.encrypt(tJson,password!!)else tJson
  val iOut=if(enc)BackupCryptoManager.encrypt(iJson,password!!)else iJson
  val pOut=if(enc)BackupCryptoManager.encrypt(pJson,password!!)else pJson
  val sum=sha256(tOut,iOut,pOut)
  val manifest=BackupManifestDto(1,appVersion,Date().toInstant().toString(),tasks.size,ideas.size,enc,if(enc)"AES-256-GCM"else"none",sum)
  val out=ByteArrayOutputStream();ZipOutputStream(out).use{z->
   fun add(name:String,data:String){z.putNextEntry(ZipEntry(name));z.write(data.toByteArray(Charsets.UTF_8));z.closeEntry()}
   add("manifest.json",json.encodeToString(manifest));add("tasks.json",tOut);add("ideas.json",iOut);add("preferences.json",pOut);add("checksum.sha256",sum)
  };return out.toByteArray()
 }
 fun readZip(bytes:ByteArray,password:String?):Triple<List<TaskBackupDto>,List<IdeaBackupDto>,BackupManifestDto>{
  val map=mutableMapOf<String,String>();ZipInputStream(bytes.inputStream()).use{z->var e=z.nextEntry;while(e!=null){map[e.name]=z.readBytes().toString(Charsets.UTF_8);e=z.nextEntry}}
  val manifest=json.decodeFromString<BackupManifestDto>(map["manifest.json"]!!)
  val sum=map["checksum.sha256"]!!.trim();require(sum==manifest.checksum){"Checksum mismatch"}
  val tRaw=map["tasks.json"]!!;val iRaw=map["ideas.json"]!!;val pRaw=map["preferences.json"]!!
  require(sha256(tRaw,iRaw,pRaw)==sum){"Content checksum mismatch"}
  fun dec(s:String)=if(manifest.isEncrypted){require(password!=null){"Password required"};BackupCryptoManager.decrypt(s,password)}else s
  val tasks=json.decodeFromString<List<TaskBackupDto>>(dec(tRaw))
  val ideas=json.decodeFromString<List<IdeaBackupDto>>(dec(iRaw))
  return Triple(tasks,ideas,manifest)
 }
}
