package com.sahilos.recall.data.local.backup
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
object BackupCryptoManager{
 fun encrypt(plain:String,password:String):String{
  val salt=ByteArray(16).also{SecureRandom().nextBytes(it)}
  val iv=ByteArray(12).also{SecureRandom().nextBytes(it)}
  val key=derive(password,salt)
  val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key,GCMParameterSpec(128,iv))
  val ct=c.doFinal(plain.toByteArray(Charsets.UTF_8))
  return Base64.encodeToString(salt,Base64.NO_WRAP)+":"+Base64.encodeToString(iv,Base64.NO_WRAP)+":"+Base64.encodeToString(ct,Base64.NO_WRAP)
 }
 fun decrypt(enc:String,password:String):String{
  val p=enc.split(":");require(p.size==3)
  val salt=Base64.decode(p[0],Base64.NO_WRAP);val iv=Base64.decode(p[1],Base64.NO_WRAP);val ct=Base64.decode(p[2],Base64.NO_WRAP)
  val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,derive(password,salt),GCMParameterSpec(128,iv))
  return String(c.doFinal(ct),Charsets.UTF_8)
 }
 private fun derive(pw:String,salt:ByteArray):javax.crypto.SecretKey{
  val spec=PBEKeySpec(pw.toCharArray(),salt,65536,256)
  val f=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
  return javax.crypto.spec.SecretKeySpec(f.generateSecret(spec).encoded,"AES")
 }
}
