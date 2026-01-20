package com.epn.criptoapi.data.local

import android.content.Context

class FavoritesManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getFavoriteIds(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
    }

    fun isFavorite(id: String): Boolean {
        return getFavoriteIds().contains(id)
    }

    fun toggleFavorite(id: String): Set<String> {
        val current = getFavoriteIds().toMutableSet()
        if (current.contains(id)) current.remove(id) else current.add(id)
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
        return current
    }

    fun removeFavorite(id: String): Set<String> {
        val current = getFavoriteIds().toMutableSet()
        current.remove(id)
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
        return current
    }

    companion object {
        private const val PREFS_NAME = "cripto_prefs"
        private const val KEY_FAVORITES = "favorite_ids"
    }
}
