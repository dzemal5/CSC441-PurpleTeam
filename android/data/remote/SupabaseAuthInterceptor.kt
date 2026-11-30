package edu.lemoyne.campusapp.data.remote

import edu.lemoyne.campusapp.data.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

// Adds the apikey to every call and the user's bearer token when signed in.
class SupabaseAuthInterceptor(private val session: SessionManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("apikey", SupabaseConfig.API_KEY)
            .apply { session.accessToken?.let { header("Authorization", "Bearer $it") } }
            .build()
        return chain.proceed(request)
    }
}
