package edu.lemoyne.campusapp.ui.common

import edu.lemoyne.campusapp.domain.model.Song
import edu.lemoyne.campusapp.domain.repository.AuthRepository
import edu.lemoyne.campusapp.domain.repository.LikedRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The like/unlike logic shared by every screen that shows hearts (Discover, Filter). */
class LikeController(
    private val liked: LikedRepository,
    auth: AuthRepository,
    private val scope: CoroutineScope,
) {
    val isLoggedIn: StateFlow<Boolean> = auth.isLoggedIn

    val likedIds: StateFlow<Set<String>> = liked.likedSongs
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(scope,
            SharingStarted.WhileSubscribed(5_000),
            emptySet()
        )

    // Force logging in to save liked songs.
    fun toggle(song: Song) {
        scope.launch {
            runCatching {
                if (liked.likedSongs.value.any { it.id == song.id })
                    liked.unlike(song) else liked.like(song)
            }
        }
    }
}
