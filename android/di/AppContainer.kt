package edu.lemoyne.campusapp.di

import edu.lemoyne.campusapp.data.remote.SupabaseService
import edu.lemoyne.campusapp.data.repository.AuthRepositoryImpl
import edu.lemoyne.campusapp.data.repository.LikedRepositoryImpl
import edu.lemoyne.campusapp.data.repository.SongRepositoryImpl
import edu.lemoyne.campusapp.data.session.SessionManager
import edu.lemoyne.campusapp.domain.repository.AuthRepository
import edu.lemoyne.campusapp.domain.repository.LikedRepository
import edu.lemoyne.campusapp.domain.repository.SongRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Hand-wired dependencies so every ViewModel shares one session and one set of repositories. */
object AppContainer {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val session = SessionManager()
    private val api = SupabaseService.create(session)

    val authRepository: AuthRepository by lazy { AuthRepositoryImpl(api, session) }
    val songRepository: SongRepository by lazy { SongRepositoryImpl(api) }
    val likedRepository: LikedRepository by lazy { LikedRepositoryImpl(api, authRepository, appScope) }
}
