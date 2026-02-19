package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    var groups by remember { mutableStateOf<List<GroupDto>>(emptyList()) }
    var selectedGroup by remember { mutableStateOf<GroupDto?>(null) }
    var schedule by remember { mutableStateOf<List<ScheduleByDateDto>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // Загрузка групп
    LaunchedEffect(Unit) {
        groups = RetrofitInstance.api.getGroups()
        selectedGroupName?.let { name ->
            selectedGroup = groups.find { it.groupName == name }
        }
    }

    // Загрузка расписания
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // 🔹 Заголовок
        Text(
            text = "Расписание",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(12.dp))

        // 🔹 Выбор группы + избранное
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            GroupDropdown(groups, selectedGroup) {
                selectedGroup = it
                onGroupSelected(it.groupName)
            }

            selectedGroup?.let {
                FavoriteButton(it.groupName, favoritesRepo)
            }
        }

        Spacer(Modifier.height(16.dp))

        // 🔹 Состояния
        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Text(
                    text = "Ошибка загрузки: $error",
                    color = MaterialTheme.colorScheme.error
                )
            }

            schedule.isEmpty() -> {
                Text(
                    text = "Расписание отсутствует",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            else -> ScheduleList(schedule)
        }
    }
}

