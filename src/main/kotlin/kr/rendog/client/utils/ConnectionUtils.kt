package kr.rendog.client.utils

import java.net.URI
import javax.net.ssl.HttpsURLConnection

object ConnectionUtils {
    private const val CONNECT_TIMEOUT_MS = 5_000
    private const val READ_TIMEOUT_MS = 5_000

    fun requestRawJsonFrom(url: String, onError: (Exception) -> Unit = { it.printStackTrace() }): String? {
        return try {
            val connection = URI.create(url).toURL().openConnection() as HttpsURLConnection
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = CONNECT_TIMEOUT_MS
                connection.readTimeout = READ_TIMEOUT_MS
                connection.setRequestProperty("Accept", "application/json")
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                connection.disconnect()
            }
        } catch (e: Exception) {
            onError(e)
            null
        }
    }
}
