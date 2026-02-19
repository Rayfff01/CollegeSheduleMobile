package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.collegeschedule.data.dto.GroupDto
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupSelector(
    groups: List<GroupDto>,
    selectedGroup: GroupDto?,
    onGroupSelected: (GroupDto) -> Unit
) {
    var filterText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) } // управление видимостью списка

    // Список для отображения
    val displayedGroups = if (filterText.isBlank()) groups
    else groups.filter { it.groupName.contains(filterText, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxWidth()) {
        // 🔹 Поле поиска
        TextField(
            value = filterText,
            onValueChange = {
                filterText = it
                expanded = true // показываем список при вводе
            },
            label = { Text("Выберите группу") },
            placeholder = { Text("Начните вводить...") },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }, // клик по полю — показать/скрыть
            singleLine = true
        )

        Spacer(Modifier.height(4.dp))

        // 🔹 Список под полем поиска (только если expanded == true)
        if (expanded && displayedGroups.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
            ) {
                items(displayedGroups) { group ->
                    Text(
                        text = group.groupName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onGroupSelected(group)
                                filterText = group.groupName
                                expanded = false // скрываем список после выбора
                            }
                            .padding(12.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}