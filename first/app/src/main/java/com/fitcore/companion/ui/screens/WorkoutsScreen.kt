package com.fitcore.companion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitcore.companion.data.model.WorkoutPlanItem
import com.fitcore.companion.ui.components.FitCoreCardContainer
import com.fitcore.companion.ui.theme.FitCoreBorder
import com.fitcore.companion.ui.theme.FitCoreCrimson
import com.fitcore.companion.ui.theme.FitCoreElevated
import com.fitcore.companion.ui.theme.FitCoreMutedGray
import com.fitcore.companion.ui.theme.FitCoreTextPrimary

@Composable
fun WorkoutsScreen(workoutPlans: List<WorkoutPlanItem>) {
    var selectedPlanIdx by remember { mutableIntStateOf(0) }
    var selectedDayIdx by remember { mutableIntStateOf(0) }
    val completedExercises = remember { mutableStateMapOf<String, Boolean>() }

    if (workoutPlans.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            FitCoreCardContainer {
                Text("No Assigned Workout Plans", style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Once your FitCore trainer assigns a program on the web portal, your day-by-day exercises will appear here live.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FitCoreMutedGray
                )
            }
        }
        return
    }

    val plan = workoutPlans.getOrElse(selectedPlanIdx) { workoutPlans.first() }
    val days = plan.days
    val activeDay = days.getOrNull(selectedDayIdx) ?: days.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (workoutPlans.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(workoutPlans) { index, item ->
                        FilterChip(
                            selected = index == selectedPlanIdx,
                            onClick = {
                                selectedPlanIdx = index
                                selectedDayIdx = 0
                            },
                            label = { Text(item.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitCoreCrimson,
                                selectedLabelColor = FitCoreTextPrimary,
                                containerColor = FitCoreElevated,
                                labelColor = FitCoreMutedGray
                            )
                        )
                    }
                }
            }
        }

        item {
            FitCoreCardContainer {
                Text(plan.title, style = MaterialTheme.typography.titleLarge, color = FitCoreTextPrimary)
                if (plan.goal.isNotBlank() || plan.trainerName.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        listOfNotNull(
                            plan.goal.takeIf { it.isNotBlank() },
                            plan.trainerName.takeIf { it.isNotBlank() }?.let { "Coach $it" }
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = FitCoreCrimson
                    )
                }
                if (plan.trainerNotes.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = FitCoreBorder)
                    Spacer(Modifier.height(10.dp))
                    Text("Trainer Notes", style = MaterialTheme.typography.labelMedium, color = FitCoreMutedGray)
                    Spacer(Modifier.height(4.dp))
                    Text(plan.trainerNotes, style = MaterialTheme.typography.bodyMedium, color = FitCoreTextPrimary)
                }
            }
        }

        if (days.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(days) { index, day ->
                        FilterChip(
                            selected = index == selectedDayIdx,
                            onClick = { selectedDayIdx = index },
                            label = { Text(day.dayLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitCoreCrimson,
                                selectedLabelColor = FitCoreTextPrimary,
                                containerColor = FitCoreElevated,
                                labelColor = FitCoreMutedGray
                            )
                        )
                    }
                }
            }
        }

        if (activeDay != null) {
            item {
                Text(
                    text = "${activeDay.dayLabel}${if (activeDay.focus.isNotBlank()) " — ${activeDay.focus}" else ""}",
                    style = MaterialTheme.typography.titleMedium,
                    color = FitCoreTextPrimary
                )
            }

            itemsIndexed(activeDay.exercises) { idx, exercise ->
                val checkKey = "${plan.id}_${selectedDayIdx}_$idx"
                val checked = completedExercises[checkKey] == true

                FitCoreCardContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exercise.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = FitCoreTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${exercise.sets} sets · ${exercise.reps} reps${if (exercise.rest.isNotBlank()) " · Rest ${exercise.rest}" else ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = FitCoreCrimson
                            )
                            if (exercise.notes.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(exercise.notes, style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
                            }
                        }
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { completedExercises[checkKey] = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = FitCoreCrimson,
                                uncheckedColor = FitCoreMutedGray
                            )
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
