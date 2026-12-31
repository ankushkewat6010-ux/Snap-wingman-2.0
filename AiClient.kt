package com.example.snapwingman

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object AiClient {
    fun generate(context: Context, mode: String, visibleText: String, callback: (List<String>?, String?) -> Unit) {
        val prefs = context.getSharedPreferences("wingman", Context.MODE_PRIVATE)
        val endpoint = prefs.getString("endpoint", "").orEmpty()
        val model = prefs.getString("model", "").orEmpty()
        val key = prefs.getString("api_key", "").orEmpty()
        if (endpoint.isBlank() || model.isBlank() || key.isBlank()) {
            callback(null, "AI connect nahi hai. Offline suggestions dikha rahe hain.")
            return
        }
        Thread {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 25000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Authorization", "Bearer $key")
                }
                val instruction = if (mode == "opener")
                    "You are a respectful Hinglish conversation coach. Based only on the public profile text supplied, write exactly 3 short, natural, non-creepy first-message openers. Refer to a visible interest only if it is actually present. Do not infer age, identity, location, personality, relationship status, or sensitive traits from photos. No pressure, sexual comments, manipulation, or claims of guaranteed attraction. If there is too little profile info, suggest friendly neutral openers."
                else
                    "You are a respectful Hinglish conversation coach. Based on the visible conversation text, suggest exactly 3 short, natural replies. Respect boundaries and disinterest. No manipulation, pressure, sexual comments, or false claims."
                val body = JSONObject()
                    .put("model", model)
                    .put("temperature", 0.8)
                    .put("messages", JSONArray()
                        .put(JSONObject().put("role", "system").put("content", instruction))
                        .put(JSONObject().put("role", "user").put("content", "Visible text:\\n" + visibleText.take(4500))))
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val response = stream.bufferedReader().use { it.readText() }
                if (code !in 200..299) throw Exception("Provider error $code: " + response.take(250))
                val content = JSONObject(response).getJSONArray("choices")
                    .getJSONObject(0).getJSONObject("message").getString("content")
                val lines = content.lines().map { it.trim().removePrefix("- ").removePrefix("1. ").removePrefix("2. ").removePrefix("3. ") }
                    .filter { it.isNotBlank() && it.length > 5 }.take(3)
                runOnMain(context) { callback(lines.ifEmpty { null }, null) }
            } catch (e: Exception) {
                runOnMain(context) { callback(null, "AI request failed: ${e.message ?: "unknown error"}") }
            } finally { conn?.disconnect() }
        }.start()
    }

    private fun runOnMain(context: Context, block: () -> Unit) {
        android.os.Handler(context.mainLooper).post(block)
    }
}
