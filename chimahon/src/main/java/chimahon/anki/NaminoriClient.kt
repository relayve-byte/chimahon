package chimahon.anki

import eu.kanade.tachiyomi.network.NetworkHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

object NaminoriClient {

    sealed class Outcome {
        data class Added(val deckName: String) : Outcome()
        data class Exists(val deckName: String) : Outcome()
        data class Failed(val message: String) : Outcome()
    }

    suspend fun mine(
        token: String,
        deckId: String,
        jp: String,
        kana: String,
        ru: String,
        sourceTitle: String,
        snippet: String,
    ): Outcome = withContext(Dispatchers.IO) {
        try {
            val text = JSONObject()
                .put("kind", "manga")
                .put("sourceTitle", sourceTitle)
                .put("snippet", snippet)
            val json = JSONObject()
                .put("jp", jp)
                .put("kana", kana)
                .put("ru", ru)
                .put("text", text)
            if (deckId.isNotBlank()) json.put("deckId", deckId)

            val request = Request.Builder()
                .url("https://naminori.fun/api/v1/vocab/mine")
                .header("Authorization", "Bearer $token")
                .post(json.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val client = Injekt.get<NetworkHelper>().client
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                                        return@withContext Outcome.Failed("HTTP ${response.code}: ${body.take(200)}")
                }
                val obj = JSONObject(body)
                val deck = obj.optString("deckName")
                when (obj.optString("status")) {
                    "exists" -> Outcome.Exists(deck)
                    else -> Outcome.Added(deck)
                }
            }
        } catch (e: Exception) {
            Outcome.Failed(e.message ?: "error")
        }
    }
}
