package com.example.collegeschedule.ui.theme.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.collegeschedule.data.dto.LessonGroupPart
import com.example.collegeschedule.data.dto.ScheduleByDateDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun formatDate(dateTime: String): String {
    return try {
        val parsed = LocalDate.parse(dateTime.substringBefore("T"))
        parsed.format(DateTimeFormatter.ofPattern("dd MMMM yyyy"))
    } catch (e: Exception) {
        dateTime
    }
}

@Composable
fun ScheduleList(data: List<ScheduleByDateDto>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(data) { day ->
            // 🔹 ОДНА карточка на ВЕСЬ день
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    // 🔹 Заголовок дня
                    Text(
                        text = "${day.weekday} • ${formatDate(day.lessonDate)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(12.dp))

                    // 🔹 Пары внутри дня
                    day.lessons.forEachIndexed { index, lesson ->

                        // Карточка пары (внутри дня)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {

                                // 🔹 Номер пары и время
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Пара ${lesson.lessonNumber}",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = lesson.time,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                // 🔹 Подгруппы
                                lesson.groupParts.forEach { (part, info) ->
                                    info?.let {

                                        if (part != LessonGroupPart.FULL) {
                                            Text(
                                                text = when (part) {
                                                    LessonGroupPart.SUB1 -> "1 подгруппа"
                                                    LessonGroupPart.SUB2 -> "2 подгруппа"
                                                    else -> ""
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                        }

                                        Text(
                                            text = it.subject,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            text = it.teacher,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "${it.building}, ауд. ${it.classroom}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Spacer(Modifier.height(8.dp))
                                    }
                                }
                            }
                        }

                        // 🔹 Разделитель между парами
                        if (index != day.lessons.lastIndex) {
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}
