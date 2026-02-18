package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.collegeschedule.data.repository.FavoritesRepository
import androidx.compose.foundation.lazy.items



@Composable
fun FavoritesScreen(
    favoritesRepo: FavoritesRepository,
    onGroupClick: (String) -> Unit
) {
    val favorites = favoritesRepo.getFavorites().toList()

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Избранные группы", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(favorites) { group ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onGroupClick(group) }, // <-- сюда добавили
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(group, style = MaterialTheme.typography.bodyLarge)
                        FavoriteButton(group, favoritesRepo)
                    }
                }
            }
        }
    }
}
