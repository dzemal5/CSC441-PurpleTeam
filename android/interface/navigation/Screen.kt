package edu.lemoyne.campusapp.ui.navigation

import androidx.annotation.DrawableRes
import edu.lemoyne.android.R

sealed class Screen(val route: String) {
    // The bottom-bar tabs
    sealed class Tab(route: String, val label: String, @get:DrawableRes val icon: Int) : Screen(route)

    data object Discover : Tab("discover", "Discover", R.drawable.search)
    data object Filter : Tab("filter", "Filter", R.drawable.filter)
    data object Liked : Tab("liked", "Liked", R.drawable.liked)


    data object Login : Screen("login")

    companion object {
        val tabs: List<Tab> = listOf(Discover, Filter, Liked)
    }
}
