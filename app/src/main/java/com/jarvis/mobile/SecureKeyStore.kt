package com.jarvis.mobile
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureKeyStore(context: Context) {
 private val prefs=context.getSharedPreferences("jarvis_secure_settings",Context.MODE_PRIVATE)
 private val alias="jarvis_gemini_key_v1"
 fun saveGeminiKey(value:String) {
  if(value.isBlank()){prefs.edit().remove("gemini_key").apply();return}
  val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key())
  val encrypted=c.doFinal(value.trim().toByteArray(Charsets.UTF_8))
  prefs.edit().putString("gemini_key",Base64.encodeToString(c.iv+encrypted,Base64.NO_WRAP)).apply()
 }
 fun readGeminiKey():String? {
  val s=prefs.getString("gemini_key",null)?:return null
  return try { val b=Base64.decode(s,Base64.NO_WRAP);val c=Cipher.getInstance("AES/GCM/NoPadding")
   c.init(Cipher.DECRYPT_MODE,key(),GCMParameterSpec(128,b.copyOfRange(0,12)))
   String(c.doFinal(b.copyOfRange(12,b.size)),Charsets.UTF_8)
  } catch(_:Exception){null}
 }
 private fun key():SecretKey {
  val ks=KeyStore.getInstance("AndroidKeyStore").apply{load(null)}
  (ks.getKey(alias,null) as? SecretKey)?.let{return it}
  val g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore")
  g.init(KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
   .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
   .setRandomizedEncryptionRequired(true).build())
  return g.generateKey()
 }
}