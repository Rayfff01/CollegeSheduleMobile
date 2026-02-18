package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.collegeschedule.data.repository.FavoritesRepository

@Composable
fun FavoriteButton(
    groupName: String,
    repo: FavoritesRepository
) {
    var isFavorite by remember { mutableStateOf(repo.isFavorite(groupName)) }

    IconButton(onClick = {
        repo.toggle(groupName)
        isFavorite = repo.isFavorite(groupName)
    }) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}