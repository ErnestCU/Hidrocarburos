package com.example.data

import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

data class UploadResult(
    val success: Boolean,
    val responseCode: Int,
    val errorMsg: String?
)

object FirebaseSyncHelper {
    private const val TAG = "FirebaseSyncHelper"
    private const val BASE_URL = "http://rente2.atwebpages.com/api.php"
    private const val AUTH_TOKEN = "ernesto5*"

    /**
     * Formats URL according to the manual (Punto 2.A):
     * If the base path contains api.php, we format it as api.php/endpoint.json?auth=token
     * This avoids HTTP 400 errors caused by servers requiring PATH_INFO to end in .json
     */
    fun getFormattedUrl(endpoint: String): String {
        val cleanEndpoint = if (endpoint.startsWith("/")) endpoint.substring(1) else endpoint
        return if (BASE_URL.contains(".php")) {
            val urlWithoutTrailingSlash = if (BASE_URL.endsWith("/")) BASE_URL.substring(0, BASE_URL.length - 1) else BASE_URL
            "$urlWithoutTrailingSlash/$cleanEndpoint?auth=$AUTH_TOKEN"
        } else {
            val divider = if (BASE_URL.endsWith("/")) "" else "/"
            "$BASE_URL$divider$cleanEndpoint?auth=$AUTH_TOKEN"
        }
    }

    /**
     * Downloads JSON content from a specific endpoint
     */
    fun downloadData(endpoint: String): String? {
        val urlStr = getFormattedUrl(endpoint)
        Log.d(TAG, "Downloading from endpoint: $endpoint using URL: $urlStr")
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlStr)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10005
            connection.setRequestProperty("Accept", "application/json")

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream, StandardCharsets.UTF_8))
                val sb = java.lang.StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    sb.append(line)
                }
                reader.close()
                sb.toString()
            } else {
                Log.e(TAG, "Unsuccessful GET on $endpoint, response code: $responseCode")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during GET on $endpoint", e)
            null
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Executes a single raw upload HTTP request
     */
    private fun executeRawUpload(endpoint: String, jsonPayload: String, method: String, useOverrideHeader: Boolean): UploadResult {
        val urlStr = getFormattedUrl(endpoint)
        Log.d(TAG, "Trying raw upload to $endpoint using method $method (OverrideHeader: $useOverrideHeader)")
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlStr)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = method
            connection.doOutput = true
            connection.connectTimeout = 12000
            connection.readTimeout = 12000
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            connection.setRequestProperty("Accept", "application/json")
            if (useOverrideHeader) {
                connection.setRequestProperty("X-HTTP-Method-Override", "PUT")
            }

            val writer = OutputStreamWriter(connection.outputStream, StandardCharsets.UTF_8)
            writer.write(jsonPayload)
            writer.flush()
            writer.close()

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                Log.d(TAG, "Upload success with $method. Code: $responseCode")
                UploadResult(true, responseCode, null)
            } else {
                val errorStream = connection.errorStream
                val errorText = if (errorStream != null) {
                    val r = BufferedReader(InputStreamReader(errorStream, StandardCharsets.UTF_8))
                    val sb = java.lang.StringBuilder()
                    var line: String?
                    while (r.readLine().also { line = it } != null) {
                        sb.append(line)
                    }
                    r.close()
                    sb.toString()
                } else {
                    connection.responseMessage ?: "Sin mensaje de error"
                }
                Log.e(TAG, "Upload failed with $method. Code: $responseCode, Error: $errorText")
                UploadResult(false, responseCode, errorText)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in raw upload with $method", e)
            UploadResult(false, -1, e.message ?: "Excepción desconocida")
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Uploads JSON string payload to a specific endpoint. Uses multi-stage fallback:
     * 1. Try PUT
     * 2. Try POST (since many free hosting servers like awardspace block PUT)
     * 3. Try POST with X-HTTP-Method-Override: PUT
     */
    fun uploadData(endpoint: String, jsonPayload: String, method: String = "PUT"): UploadResult {
        // Stage 1: Try requested method (usually PUT)
        val result = executeRawUpload(endpoint, jsonPayload, method, useOverrideHeader = false)
        if (result.success) return result

        Log.w(TAG, "PUT upload failed with code ${result.responseCode}. Trying fallback Stage 2: POST...")
        
        // Stage 2: Try POST
        val resultPost = executeRawUpload(endpoint, jsonPayload, "POST", useOverrideHeader = false)
        if (resultPost.success) return resultPost

        Log.w(TAG, "POST upload failed with code ${resultPost.responseCode}. Trying fallback Stage 3: POST with X-HTTP-Method-Override...")

        // Stage 3: Try POST with method override
        val resultOverride = executeRawUpload(endpoint, jsonPayload, "POST", useOverrideHeader = true)
        if (resultOverride.success) return resultOverride

        // If all stages fail, return combined details of the errors
        val combinedError = "PUT (HTTP ${result.responseCode}: ${result.errorMsg?.take(50)}) | " +
                "POST (HTTP ${resultPost.responseCode}: ${resultPost.errorMsg?.take(50)}) | " +
                "Override (HTTP ${resultOverride.responseCode}: ${resultOverride.errorMsg?.take(50)})"
        
        return UploadResult(false, resultOverride.responseCode, combinedError)
    }
}
