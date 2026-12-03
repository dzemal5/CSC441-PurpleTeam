package edu.lemoyne.android.ui.navigation

import androidx.annotation.DrawableRes
import edu.lemoyne.android.R

sealed class Screen(val route: String) {
    // The bottom-bar tabs
    sealed class Tab(route: String, val label: String, @get:DrawableRes val icon: Int) : Screen(route) {
        fun isSelected(currentRoute: String?): Boolean = currentRoute == route
    }

    data object Discover : Tab("discover", "Discover", R.drawable.discover)

    // Detail shows whatever song is cached; falls back to details.png
    data object Detail : Tab("detail", "Detail", R.drawable.details)

    companion object {
        val tabs: List<Tab> = listOf(Discover, Detail)
    }
}
