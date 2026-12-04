package cat.institut.dam.contactes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONException
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

object ContactesService {
    private const val URL_CONTACTES = "https://jsonplaceholder.typicode.com/users"
    private const val TEMPS_ESPERA_MS = 8_000

    @Throws(IOException::class, JSONException::class)
    fun desDeXarxa(): List<Contacte> {
        val connexio = URL(URL_CONTACTES).openConnection() as HttpURLConnection
        connexio.connectTimeout = TEMPS_ESPERA_MS
        connexio.readTimeout = TEMPS_ESPERA_MS
        connexio.requestMethod = "GET"
        try {
            if (connexio.responseCode !in 200..299) {
                throw IOException("HTTP ${connexio.responseCode}")
            }
            val text = connexio.inputStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
            return parseja(text)
        } finally {
            connexio.disconnect()
        }
    }

    @Throws(IOException::class, JSONException::class)
    fun desDeRecurs(context: Context): List<Contacte> {
        val text = context.assets.open("contactes.json").use { entrada ->
            InputStreamReader(entrada, StandardCharsets.UTF_8).buffered().use { it.readText() }
        }
        return parseja(text)
    }

    @Throws(JSONException::class)
    fun parseja(text: String): List<Contacte> {
        val array = JSONArray(text)
        return List(array.length()) { index ->
            Contacte.desDeJson(array.getJSONObject(index))
        }
    }

    fun baixaImatge(url: String): Bitmap? {
        val connexio = try {
            URL(url).openConnection() as HttpURLConnection
        } catch (_: IOException) {
            return null
        }
        connexio.connectTimeout = TEMPS_ESPERA_MS
        connexio.readTimeout = TEMPS_ESPERA_MS
        return try {
            if (connexio.responseCode !in 200..299) return null
            connexio.inputStream.use { BitmapFactory.decodeStream(it) }
        } catch (_: IOException) {
            null
        } finally {
            connexio.disconnect()
        }
    }
}
