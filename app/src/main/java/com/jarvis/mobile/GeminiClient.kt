package com.jarvis.mobile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GeminiClient {
 suspend fun ask(apiKey:String,prompt:String):String=withContext(Dispatchers.IO){
  require(apiKey.isNotBlank()){"Configure sua chave Gemini nas configurações."}
  val c=URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent").openConnection() as HttpURLConnection
  c.requestMethod="POST";c.connectTimeout=20000;c.readTimeout=45000;c.doOutput=true
  c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("x-goog-api-key",apiKey)
  try {
   val body=JSONObject().put("system_instruction",JSONObject().put("parts",JSONArray().put(JSONObject().put("text","Você é JARVIS, um assistente pessoal prestativo. Responda em português brasileiro, com clareza e naturalidade."))))
    .put("contents",JSONArray().put(JSONObject().put("role","user").put("parts",JSONArray().put(JSONObject().put("text",prompt)))))
   c.outputStream.use{it.write(body.toString().toByteArray(Charsets.UTF_8))}
   val code=c.responseCode;val stream=if(code in 200..299)c.inputStream else c.errorStream
   val raw=stream.bufferedReader(Charsets.UTF_8).use{it.readText()}
   if(code !in 200..299){
    val detail=runCatching{JSONObject(raw).optJSONObject("error")?.optString("message")}.getOrNull().orEmpty()
    throw IllegalStateException(when(code){400,401,403->"Chave Gemini inválida. Confira as configurações.";429->"Limite gratuito atingido temporariamente. Tente mais tarde.";else->"Erro Gemini ($code): "+detail})
   }
   JSONObject(raw).optJSONArray("candidates")?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
    ?.optJSONObject(0)?.optString("text").orEmpty().ifBlank{"A resposta veio vazia. Tente novamente."}
  } finally {c.disconnect()}
 }
}