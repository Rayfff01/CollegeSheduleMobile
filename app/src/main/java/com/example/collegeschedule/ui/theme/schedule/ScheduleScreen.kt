package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.collegeschedule.data.dto.GroupDto
import com.example.collegeschedule.data.dto.ScheduleByDateDto
import com.example.collegeschedule.data.network.RetrofitInstance
import com.example.collegeschedule.data.repository.FavoritesRepository
import com.example.collegeschedule.utils.getWeekDateRange

@Composable
fun ScheduleScreen(favoritesRepo: FavoritesRepository) {
    var groups by remember { mutableStateOf<List<GroupDto>>(emptyList()) }
    var selectedGroup by remember { mutableStateOf<GroupDto?>(null) }
    var schedule by remember { mutableStateOf<List<ScheduleByDateDto>>(emptyList()) }

    LaunchedEffect(Unit) {
        groups = RetrofitInstance.api.getGroups()
    }

    LaunchedEffect(selectedGroup) {
        selectedGroup?.let {
            val (start, end) = getWeekDateRange()
            schedule = RetrofitInstance.api.getSchedule(
                it.groupName,
                start,
                end
            )
        }
    }

    Column {
        GroupDropdown(groups, selectedGroup) {
            selectedGroup = it
        }
        selectedGroup?.let { group ->
            FavoriteButton(group.groupName, favoritesRepo)
        }
        ScheduleList(schedule)
    }
}
