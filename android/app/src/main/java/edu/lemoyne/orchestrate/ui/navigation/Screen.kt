package edu.lemoyne.orchestrate.ui.navigation

import androidx.annotation.DrawableRes
import edu.lemoyne.orchestrate.R

sealed class Screen(val route: String) {
    // The bottom-bar tabs
    sealed class Tab(route: String, val label: String, @get:DrawableRes val icon: Int) : Screen(route) {
        fun isSelected(currentRoute: String?): Boolean = currentRoute == route
    }

    data object Discover : Tab("discover", "Discover", R.drawable.tab_discover)

    // Detail shows whatever song is cached.
    data object Detail : Tab("detail", "Detail", R.drawable.tab_detail)

    companion object {
        val tabs: List<Tab> = listOf(Discover, Detail)
    }
}
