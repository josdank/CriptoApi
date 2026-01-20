package com.epn.criptoapi.ui.navigation

object Routes {
    const val LIST = "list"
    const val TRENDING = "trending"
    const val FAVORITES = "favorites"
    const val DETAIL = "detail/{id}"

    fun detail(id: String) = "detail/$id"
}
