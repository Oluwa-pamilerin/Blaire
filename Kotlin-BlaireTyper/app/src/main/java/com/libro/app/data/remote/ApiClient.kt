package com.libro.app.data.remote

import com.libro.app.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiClient @Inject constructor(
    private val tokenManager: TokenManager
) {
    private val baseUrl = "http://54.229.28.74:4000/api/" // Replace with actual API URL
    
    // A simple tag for our logs so they are easy to find in Logcat
    private val TAG = "ApiClient"
    
    private val authInterceptor = Interceptor { chain ->
        // 1) Grab the incoming request (this is what we are about to send)
        val request = chain.request()

        // 2) For a beginner: we now fetch the saved token from our TokenManager.
        //    We use runBlocking here because interceptors are not suspend; this
        //    turns the asynchronous token read into a synchronous call for this moment.
        val token = runBlocking {
            tokenManager.accessToken.first()
        }
        val refreshToken = runBlocking {
            tokenManager.refreshToken.first()
        }

        // 3) Log what is happening in very simple terms
        // 4) If we have a token, we add it as the Authorization header.
        val newRequestBuilder = request.newBuilder()
        // Build Cookie header in the format the backend expects:
        // Cookie: access=<accessToken>; refresh=<refreshToken>
        val cookieParts = mutableListOf<String>()
        if (token != null) cookieParts.add("access=$token") else Log.d(TAG, "[Interceptor] Step 3: No access token available for Cookie")
        if (refreshToken != null) cookieParts.add("refresh=$refreshToken") else Log.d(TAG, "[Interceptor] Step 3b: No refresh token available for Cookie")

        // Remove any previously set Authorization/X-Refresh-Token to avoid conflicts
        newRequestBuilder.removeHeader("Authorization")
        newRequestBuilder.removeHeader("X-Refresh-Token")

        if (cookieParts.isNotEmpty()) {
            val cookieHeader = cookieParts.joinToString(separator = "; ")
            newRequestBuilder.header("Cookie", cookieHeader)
        } else {
            Log.d(TAG, "[Interceptor] Step 3c: No tokens found, sending WITHOUT Cookie header")
        }

        val newRequest = newRequestBuilder.build()

        // 5) Proceed with the request and get the response
        val response = chain.proceed(newRequest)

        // 7) Return the response to the caller
        response
    }
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val moshi = com.squareup.moshi.Moshi.Builder()
        .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
        .build()
    
    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    /**
     * BEGINNER-FRIENDLY EXPLANATION
     * --------------------------------
     * This function sends an HTTP request to a server and gives you the text that
     * the server sends back.
     *
     * What you give this function:
     * - url: where to send the request (like a website link)
     * - method: type of request, like GET or POST
     * - jsonBody: the data you want to send (in JSON format). Usually used for POST/PUT/PATCH/DELETE
     * - headers: extra information for the request (key-value pairs)
     *
     * What the function does (step-by-step):
     * 1) It prepares the request details.
     * 2) It adds the HTTP method (GET, POST, etc.).
     * 3) It adds any extra headers you gave it.
     * 4) It sends the request over the internet.
     * 5) It waits for the server to answer.
     * 6) It returns the server's answer (as text). If the server says there was an error,
     *    it will throw an exception explaining the error.
     *
     * NOTE ABOUT TOKENS:
     * The Authorization header with your token is added in the interceptor above. We also
     * log the token and steps there so you can SEE the token being sent and the response.
     */
    suspend fun request(
        url: String,
        method: String,
        jsonBody: String? = null,
        headers: Map<String, String> = emptyMap()
    ): String = withContext(Dispatchers.IO) {

        // Convert method like "post" or "Post" to "POST"
        val upperMethod = method.uppercase()

        val mediaType = "application/json; charset=utf-8".toMediaType()
        // If the method usually carries a body, we turn the JSON string into a RequestBody
        val body: RequestBody? = when (upperMethod) {
            "POST", "PUT", "PATCH", "DELETE" -> jsonBody?.toRequestBody(mediaType)
            else -> null
        }

        val builder = Request.Builder()
            .url(url)

        // Apply HTTP method
        when (upperMethod) {
            "GET" -> builder.get()
            "POST" -> builder.post(body ?: "".toRequestBody(mediaType))
            "PUT" -> builder.put(body ?: "".toRequestBody(mediaType))
            "PATCH" -> builder.patch(body ?: "".toRequestBody(mediaType))
            "DELETE" -> {
                // OkHttp supports DELETE with or without body
                if (body != null) builder.delete(body) else builder.delete()
            }
            else -> throw IllegalArgumentException("Unsupported HTTP method: $method")
        }

        // Add extra headers (auth header is added by interceptor)
        headers.forEach { (k, v) ->
            builder.addHeader(k, v)
        }

        val request = builder.build()

        okHttpClient.newCall(request).execute().use { response ->

            if (!response.isSuccessful) {
                // Read the error content as text so we can log and show a friendly message
                val errorBody = response.body?.string().orEmpty()

                val friendlyMessage = try {
                    val adapter = moshi.adapter(ErrorPayload::class.java)
                    val parsed = adapter.fromJson(errorBody)
                    parsed?.message?.takeIf { it.isNotBlank() }
                        ?: parsed?.error?.takeIf { it.isNotBlank() }
                        ?: "HTTP ${response.code}"
                } catch (_: Exception) {
                    "HTTP ${response.code}"
                }

                throw java.io.IOException(friendlyMessage)
            }

            // Success path: get the response body as text and log it
            val successBody = response.body?.string() ?: ""
            successBody
        }
    }
}

private data class ErrorPayload(
    val message: String?,
    val error: String?
)
