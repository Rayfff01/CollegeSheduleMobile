package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.collegeschedule.data.dto.GroupDto
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDropdown(
    groups: List<GroupDto>,
    selected: GroupDto?,
    onSelect: (GroupDto) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val filtered = groups.filter {
        it.groupName.contains(query, ignoreCase = true)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        TextField(
            value = selected?.groupName ?: query,
            onValueChange = {}, // <- делаем пустым, чтобы текст нельзя было вводить
            readOnly = true, // 🔹 главное — TextField только для отображения
            label = { Text("Группа") },
            modifier = Modifier.menuAnchor(),
            trailingIcon = {
                // стрелка вниз/вверх
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            filtered.forEach { group ->
                DropdownMenuItem(
                    text = { Text(group.groupName) },
                    onClick = {
                        onSelect(group)
                        query = ""
                        expanded = false
                    }
                )
            }
        }
    }
}
