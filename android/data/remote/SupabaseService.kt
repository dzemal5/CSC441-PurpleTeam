package edu.lemoyne.campusapp.data.remote

import edu.lemoyne.campusapp.data.session.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
object SupabaseService {
    fun create(session: SessionManager): SupabaseApi {
        val client = OkHttpClient.Builder()
            .addInterceptor(SupabaseAuthInterceptor(session))
            .build()

        return Retrofit.Builder()
            .baseUrl(SupabaseConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApi::class.java)
    }
}
