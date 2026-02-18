package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.collegeschedule.data.repository.FavoritesRepository

@Composable
fun FavoritesScreen(repo: FavoritesRepository) {
    var favorites by remember { mutableStateOf(repo.getFavorites().toList()) }

    LazyColumn {
        items(favorites) { group ->
            Text(
                text = group,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}