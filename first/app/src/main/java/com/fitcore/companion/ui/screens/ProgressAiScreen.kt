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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitcore.companion.data.model.FitnessPlanResponse
import com.fitcore.companion.data.model.ProgressRecordItem
import com.fitcore.companion.ui.components.FitCoreCardContainer
import com.fitcore.companion.ui.theme.FitCoreBorder
import com.fitcore.companion.ui.theme.FitCoreCrimson
import com.fitcore.companion.ui.theme.FitCoreElevated
import com.fitcore.companion.ui.theme.FitCoreMutedGray
import com.fitcore.companion.ui.theme.FitCoreSuccess
import com.fitcore.companion.ui.theme.FitCoreTextPrimary

@Composable
fun ProgressAiScreen(
    progressRecords: List<ProgressRecordItem>,
    aiPlanLoading: Boolean,
    aiPlanError: String?,
    aiPlanResult: FitnessPlanResponse?,
    onEstimatePlan: (
        fitnessGoal: String,
        targetWeight: Double?,
        weeklyWorkoutDays: Int,
        experienceLevel: String,
        notes: String
    ) -> Unit
) {
    var fitnessGoal by remember { mutableStateOf("Lean Muscle Gain") }
    var targetWeightText by remember { mutableStateOf("") }
    var weeklyDays by remember { mutableIntStateOf(4) }
    var experienceLevel by remember { mutableStateOf("Intermediate") }
    var notes by remember { mutableStateOf("") }

    val latest = progressRecords.lastOrNull()
    val previous = progressRecords.dropLast(1).lastOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Body Measurements & Trends",
                style = MaterialTheme.typography.titleLarge,
                color = FitCoreTextPrimary
            )
        }

        if (latest == null) {
            item {
                FitCoreCardContainer {
                    Text(
                        "No progress logs recorded yet. Measurements added by your trainer sync automatically here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FitCoreMutedGray
                    )
                }
            }
        } else {
            item {
                val metrics = listOf(
                    Triple("Weight", latest.weight, previous?.weight to "kg"),
                    Triple("Body Fat", latest.bodyFat, previous?.bodyFat to "%"),
                    Triple("Chest", latest.chest, previous?.chest to "cm"),
                    Triple("Biceps", latest.biceps, previous?.biceps to "cm"),
                    Triple("Waist", latest.waist, previous?.waist to "cm"),
                    Triple("Thighs", latest.thighs, previous?.thighs to "cm"),
                    Triple("Shoulders", latest.shoulders, previous?.shoulders to "cm"),
                    Triple("Full Body", latest.fullBody, previous?.fullBody to "score")
                )

                FitCoreCardContainer {
                    Text(
                        text = "Latest Snapshot (${latest.recordedAt.ifBlank { "Recent" }})",
                        style = MaterialTheme.typography.labelMedium,
                        color = FitCoreMutedGray
                    )
                    Spacer(Modifier.height(10.dp))
                    metrics.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { (label, value, prevAndUnit) ->
                                val (prevVal, unit) = prevAndUnit
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(label, style = MaterialTheme.typography.labelMedium, color = FitCoreMutedGray)
                                    Text(
                                        text = value?.let { String.format("%.1f %s", it, unit) } ?: "—",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = FitCoreTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (value != null && prevVal != null) {
                                        val delta = value - prevVal
                                        val sign = if (delta >= 0) "+" else ""
                                        Text(
                                            text = "$sign${String.format("%.1f", delta)} $unit vs prev",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (delta == 0.0) FitCoreMutedGray else FitCoreSuccess
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            HorizontalDivider(color = FitCoreBorder)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "AI Fitness Plan & Goal Timeline Estimator",
                style = MaterialTheme.typography.titleLarge,
                color = FitCoreTextPrimary
            )
        }

        item {
            FitCoreCardContainer {
                OutlinedTextField(
                    value = fitnessGoal,
                    onValueChange = { fitnessGoal = it },
                    label = { Text("Fitness Goal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = targetWeightText,
                    onValueChange = { targetWeightText = it },
                    label = { Text("Target Weight (kg, optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))

                Text("Weekly Workout Days", style = MaterialTheme.typography.labelMedium, color = FitCoreMutedGray)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (3..6).forEach { daysCount ->
                        FilterChip(
                            selected = weeklyDays == daysCount,
                            onClick = { weeklyDays = daysCount },
                            label = { Text("${daysCount}d") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitCoreCrimson,
                                selectedLabelColor = FitCoreTextPrimary,
                                containerColor = FitCoreElevated,
                                labelColor = FitCoreMutedGray
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Experience Level", style = MaterialTheme.typography.labelMedium, color = FitCoreMutedGray)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Beginner", "Intermediate", "Advanced").forEach { level ->
                        FilterChip(
                            selected = experienceLevel == level,
                            onClick = { experienceLevel = level },
                            label = { Text(level) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitCoreCrimson,
                                selectedLabelColor = FitCoreTextPrimary,
                                containerColor = FitCoreElevated,
                                labelColor = FitCoreMutedGray
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes, equipment, or injury context") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                aiPlanError?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(it, color = FitCoreCrimson, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    enabled = !aiPlanLoading && fitnessGoal.isNotBlank(),
                    onClick = {
                        onEstimatePlan(
                            fitnessGoal,
                            targetWeightText.toDoubleOrNull(),
                            weeklyDays,
                            experienceLevel,
                            notes
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FitCoreCrimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(if (aiPlanLoading) "Estimating Timeline..." else "Generate AI Plan & Timeline")
                }
            }
        }

        if (aiPlanResult != null) {
            item {
                FitCoreCardContainer {
                    Text(
                        text = aiPlanResult.estimatedTimelineLabel.ifBlank { "${aiPlanResult.estimatedDays} Days" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = FitCoreCrimson
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Estimated ${aiPlanResult.estimatedDays} days · Pace: ${aiPlanResult.weeklyPace}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FitCoreTextPrimary
                    )

                    if (aiPlanResult.milestones.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text("Milestones", style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                        Spacer(Modifier.height(4.dp))
                        aiPlanResult.milestones.forEach { m ->
                            Text("• $m", style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
                        }
                    }

                    if (aiPlanResult.weeklySplit.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text("Weekly Split", style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                        Spacer(Modifier.height(4.dp))
                        aiPlanResult.weeklySplit.forEach { split ->
                            Text(
                                "${split.day}: ${split.focus}${if (split.summary.isNotBlank()) " — ${split.summary}" else ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = FitCoreMutedGray
                            )
                        }
                    }

                    if (aiPlanResult.nutritionTips.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text("Nutrition Tips", style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                        Spacer(Modifier.height(4.dp))
                        aiPlanResult.nutritionTips.forEach { tip ->
                            Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
