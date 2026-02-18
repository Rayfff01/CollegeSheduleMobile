package com.example.collegeschedule.data.repository

import android.content.Context

class FavoritesRepository(context: Context) {

    private val prefs = context.getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)
    private val KEY = "favorite_groups"

    fun getFavorites(): Set<String> {
        return prefs.getStringSet(KEY, emptySet()) ?: emptySet()
    }

    fun isFavorite(group: String): Boolean {
        return getFavorites().contains(group)
    }

    fun toggle(group: String) {
        val current = getFavorites().toMutableSet()
        if (current.contains(group)) {
            current.remove(group)
        } else {
            current.add(group)
        }
        prefs.edit().putStringSet(KEY, current).apply()
    }
}