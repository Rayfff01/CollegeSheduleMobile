package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    var schedule by remember { mutableStateOf<List<ScheduleByDateDto>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // загрузка групп
    LaunchedEffect(Unit) {
        try {
            groups = RetrofitInstance.api.getGroups()
        } catch (e: Exception) {
            error = e.message
        }
    }

    val selectedGroup = groups.find { it.groupName == selectedGroupName }

    // загрузка расписания
    LaunchedEffect(selectedGroup) {
        selectedGroup?.let { group ->
            val (start, end) = getWeekDateRange()
            loading = true
            try {
                schedule = RetrofitInstance.api.getSchedule(
                    group.groupName,
                    start,
                    end
                )
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        GroupDropdown(
            groups = groups,
            selected = selectedGroup,
            onSelect = { group ->
                onGroupSelected(group.groupName)
            }
        )

        Spacer(Modifier.height(8.dp))

        selectedGroup?.let {
            FavoriteButton(it.groupName, favoritesRepo)
        }

        Spacer(Modifier.height(16.dp))

        when {
            loading -> CircularProgressIndicator()
            error != null -> Text("Ошибка: $error")
            else -> ScheduleList(schedule)
        }
    }
}
