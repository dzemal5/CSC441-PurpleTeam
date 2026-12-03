package edu.lemoyne.android.data.remote

import java.util.concurrent.TimeUnit
import edu.lemoyne.android.BuildConfig // adjust if your namespace differs
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {
    private val client = OkHttpClient.Builder()
        // Android app timeout for lowend timeout
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
                .build()
            chain.proceed(request)
        }
        .build()

    private val rawUrl = BuildConfig.SUPABASE_URL.trim()
    private val baseUrl = when {
        rawUrl.isBlank() -> "https://placeholder.supabase.co/"
        !rawUrl.startsWith("http://") && !rawUrl.startsWith("https://") -> "https://" + rawUrl.trimEnd('/') + "/"
        else -> rawUrl.trimEnd('/') + "/"
    }

    val api: SupabaseApi by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApi::class.java)
    }
}
