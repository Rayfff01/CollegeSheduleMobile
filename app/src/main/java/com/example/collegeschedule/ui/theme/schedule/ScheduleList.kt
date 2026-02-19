package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.collegeschedule.data.dto.LessonGroupPart
import com.example.collegeschedule.data.dto.ScheduleByDateDto


@Composable
fun ScheduleList(data: List<ScheduleByDateDto>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        data.forEach { day ->
            item {
                Text(
                    text = "${day.weekday} • ${day.lessonDate}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            items(day.lessons) { lesson ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {

                        // Заголовок пары
                        Text(
                            "Пара ${lesson.lessonNumber} · ${lesson.time}",
                            style = MaterialTheme.typography.labelLarge
                        )

                        Spacer(Modifier.height(8.dp))

                        // 🔹 Выводим только подгруппы
                        lesson.groupParts.forEach { (part, info) ->
                            if (info != null) {
                                if (part != LessonGroupPart.FULL) {
                                    // Подпись подгруппы
                                    Text(
                                        text = when (part) {
                                            LessonGroupPart.SUB1 -> "1 подгруппа"
                                            LessonGroupPart.SUB2 -> "2 подгруппа"
                                            else -> ""
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Spacer(Modifier.height(4.dp))
                                }

                                // Данные пары
                                Text(
                                    info.subject,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    info.teacher,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "${info.building}, ауд. ${info.classroom}",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
