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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitcore.companion.data.model.MemberProfile
import com.fitcore.companion.data.model.NotificationItem
import com.fitcore.companion.data.model.SubscriptionRecord
import com.fitcore.companion.data.model.TrainerProfile
import com.fitcore.companion.data.model.TrainingScheduleItem
import com.fitcore.companion.data.model.WorkoutPlanItem
import com.fitcore.companion.ui.components.FitCoreCardContainer
import com.fitcore.companion.ui.components.MustChangePasswordBanner
import com.fitcore.companion.ui.components.formatPkr
import com.fitcore.companion.ui.theme.FitCoreBorder
import com.fitcore.companion.ui.theme.FitCoreCrimson
import com.fitcore.companion.ui.theme.FitCoreMutedGray
import com.fitcore.companion.ui.theme.FitCoreSuccess
import com.fitcore.companion.ui.theme.FitCoreTextPrimary

@Composable
fun OverviewScreen(
    member: MemberProfile?,
    subscriptions: List<SubscriptionRecord>,
    trainers: List<TrainerProfile>,
    schedules: List<TrainingScheduleItem>,
    workoutPlans: List<WorkoutPlanItem>,
    notifications: List<NotificationItem>,
    onOpenChangePassword: () -> Unit
) {
    val activeSub = subscriptions.firstOrNull { it.status.equals("Active", ignoreCase = true) }
        ?: subscriptions.firstOrNull()
    val assignedTrainer = trainers.firstOrNull {
        it.id == member?.trainerId || it.name.equals(member?.trainerName, ignoreCase = true)
    }
    val nextSchedule = schedules.firstOrNull()
    val firstWorkout = workoutPlans.firstOrNull()?.days?.firstOrNull()
    val unreadCount = notifications.count { !it.read }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        if (member?.mustChangePassword == true) {
            item {
                MustChangePasswordBanner(onOpenChangePassword = onOpenChangePassword)
            }
        }

        item {
            Column {
                Text(
                    text = "Welcome back, ${member?.name?.ifBlank { "Athlete" } ?: "Athlete"}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = FitCoreTextPrimary
                )
                Text(
                    text = "Member Status: ${member?.status ?: "Active"} · Unread Alerts: $unreadCount",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FitCoreMutedGray
                )
            }
        }

        item {
            FitCoreCardContainer {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Active Subscription", style = MaterialTheme.typography.labelMedium, color = FitCoreMutedGray)
                    Text(
                        text = activeSub?.status ?: "No Plan",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (activeSub?.status.equals("Active", true)) FitCoreSuccess else FitCoreCrimson,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = activeSub?.planName ?: "No active membership plan found",
                    style = MaterialTheme.typography.titleLarge,
                    color = FitCoreTextPrimary
                )
                if (activeSub != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${formatPkr(activeSub.amount)} · Valid ${activeSub.startDate} to ${activeSub.endDate}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FitCoreMutedGray
                    )
                }
            }
        }

        item {
            FitCoreCardContainer {
                Text("Assigned Trainer", style = MaterialTheme.typography.labelMedium, color = FitCoreMutedGray)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = assignedTrainer?.name ?: member?.trainerName?.ifBlank { "Unassigned" } ?: "Unassigned",
                    style = MaterialTheme.typography.titleLarge,
                    color = FitCoreTextPrimary
                )
                val detail = assignedTrainer?.specialty?.ifBlank { null }
                    ?: assignedTrainer?.bio?.ifBlank { null }
                    ?: "Syncs automatically when assigned by Gym Admin."
                Spacer(modifier = Modifier.height(4.dp))
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
            }
        }

        item {
            FitCoreCardContainer {
                Text("Next Workout & Schedule", style = MaterialTheme.typography.labelMedium, color = FitCoreMutedGray)
                Spacer(modifier = Modifier.height(8.dp))
                if (nextSchedule != null) {
                    Text(nextSchedule.title, style = MaterialTheme.typography.titleLarge, color = FitCoreTextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${nextSchedule.day} · ${nextSchedule.time} · Coach ${nextSchedule.trainerName.ifBlank { "Staff" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FitCoreMutedGray
                    )
                } else if (firstWorkout != null) {
                    Text(
                        "${firstWorkout.dayLabel}: ${firstWorkout.focus}",
                        style = MaterialTheme.typography.titleLarge,
                        color = FitCoreTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${firstWorkout.exercises.size} exercises queued in your assigned plan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FitCoreMutedGray
                    )
                } else {
                    Text("No upcoming session scheduled", style = MaterialTheme.typography.bodyLarge, color = FitCoreMutedGray)
                }
            }
        }

        item {
            Text(
                text = "Notifications ($unreadCount unread)",
                style = MaterialTheme.typography.titleMedium,
                color = FitCoreTextPrimary
            )
        }

        if (notifications.isEmpty()) {
            item {
                FitCoreCardContainer {
                    Text("No notifications right now.", color = FitCoreMutedGray, style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(notifications.take(6), key = { it.id }) { item ->
                FitCoreCardContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                        if (!item.read) {
                            Text("Unread", style = MaterialTheme.typography.labelMedium, color = FitCoreCrimson)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.message, style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
                    if (item.createdAt.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = FitCoreBorder)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(item.createdAt, style = MaterialTheme.typography.labelMedium, color = FitCoreMutedGray)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
