package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.collegeschedule.data.dto.GroupDto
import com.example.collegeschedule.data.dto.ScheduleByDateDto
import com.example.collegeschedule.data.network.RetrofitInstance
import com.example.collegeschedule.data.repository.FavoritesRepository
import com.example.collegeschedule.utils.getWeekDateRange


@Composable
fun ScheduleScreen(
    favoritesRepo: FavoritesRepository,
    selectedGroupName: String?,
    onGroupSelected: (String) -> Unit
) {
    var selectedGroupNameState by rememberSaveable { mutableStateOf(selectedGroupName) }
    var selectedGroup by remember { mutableStateOf<GroupDto?>(null) }
    var groups by remember { mutableStateOf<List<GroupDto>>(emptyList()) }
    var schedule by remember { mutableStateOf<List<ScheduleByDateDto>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    // 🔹 Загрузка групп
    LaunchedEffect(Unit) {
        groups = RetrofitInstance.api.getGroups()
        selectedGroupNameState?.let { name ->
            selectedGroup = groups.find { it.groupName == name }
            searchQuery = selectedGroup?.groupName ?: ""
        }
    }

    // 🔹 Загрузка расписания
    LaunchedEffect(selectedGroup) {
        selectedGroup?.let { group ->
            loading = true
            error = null
            val (start, end) = getWeekDateRange()
            try {
                schedule = RetrofitInstance.api.getSchedule(group.groupName, start, end)
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // 🔹 Панель поиска с фоном на всю ширину
        Surface(
            tonalElevation = 4.dp,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {

                Text(
                    text = "Расписание",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {

                        TextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                expanded = true
                            },
                            label = { Text("Выберите группу") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        val filtered = if (searchQuery.isBlank()) groups else groups.filter {
                            it.groupName.contains(searchQuery, ignoreCase = true)
                        }

                        if (expanded && filtered.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                tonalElevation = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                            ) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 220.dp)
                                ) {
                                    items(filtered) { group ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedGroup = group
                                                    selectedGroupNameState = group.groupName
                                                    searchQuery = group.groupName
                                                    onGroupSelected(group.groupName)
                                                    expanded = false
                                                }
                                                .background(
                                                    color = if (group == selectedGroup) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                                    else Color.Transparent
                                                )
                                                .padding(vertical = 12.dp, horizontal = 16.dp)
                                        ) {
                                            Text(
                                                text = group.groupName,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    selectedGroup?.let {
                        FavoriteButton(it.groupName, favoritesRepo)
                    }
                }
            }
        }

        // 🔹 Зона скролла расписания занимает оставшееся место, без верхнего и нижнего белого отступа
        when {
            loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ошибка загрузки: $error",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            schedule.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Расписание отсутствует",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            else -> {
                // 🔹 LazyColumn расписания занимает оставшееся пространство
                ScheduleList(schedule, modifier = Modifier.weight(1f))
            }
        }
    }
}