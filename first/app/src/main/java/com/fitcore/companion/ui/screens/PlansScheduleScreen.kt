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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitcore.companion.data.model.AttendanceLog
import com.fitcore.companion.data.model.PaymentLog
import com.fitcore.companion.data.model.SubscriptionRecord
import com.fitcore.companion.data.model.TrainingScheduleItem
import com.fitcore.companion.ui.components.FitCoreCardContainer
import com.fitcore.companion.ui.components.formatPkr
import com.fitcore.companion.ui.theme.FitCoreCharcoal
import com.fitcore.companion.ui.theme.FitCoreCrimson
import com.fitcore.companion.ui.theme.FitCoreMutedGray
import com.fitcore.companion.ui.theme.FitCoreSuccess
import com.fitcore.companion.ui.theme.FitCoreTextPrimary

@Composable
fun PlansScheduleScreen(
    subscriptions: List<SubscriptionRecord>,
    schedules: List<TrainingScheduleItem>,
    attendance: List<AttendanceLog>,
    payments: List<PaymentLog>
) {
    val sections = listOf("Subscriptions", "Schedules", "Attendance", "PKR Payments")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = FitCoreCharcoal,
            contentColor = FitCoreTextPrimary,
            edgePadding = 16.dp
        ) {
            sections.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = label,
                            color = if (selectedTab == index) FitCoreCrimson else FitCoreMutedGray,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (subscriptions.isEmpty()) {
                        item { EmptySectionCard("No subscription records synced.") }
                    } else {
                        items(subscriptions, key = { it.id }) { sub ->
                            FitCoreCardContainer {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(sub.planName, style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                                    Text(
                                        sub.status,
                                        color = if (sub.status.equals("Active", true)) FitCoreSuccess else FitCoreMutedGray,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(formatPkr(sub.amount), style = MaterialTheme.typography.titleLarge, color = FitCoreCrimson)
                                Spacer(Modifier.height(4.dp))
                                Text("${sub.startDate} to ${sub.endDate}", style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
                            }
                        }
                    }
                }

                1 -> {
                    if (schedules.isEmpty()) {
                        item { EmptySectionCard("No training schedules found.") }
                    } else {
                        items(schedules, key = { it.id }) { item ->
                            FitCoreCardContainer {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                                    Text(item.status, style = MaterialTheme.typography.labelMedium, color = FitCoreCrimson)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("${item.day} · ${item.time}", style = MaterialTheme.typography.bodyMedium, color = FitCoreTextPrimary)
                                if (item.trainerName.isNotBlank() || item.focus.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        listOfNotNull(
                                            item.trainerName.takeIf { it.isNotBlank() }?.let { "Trainer: $it" },
                                            item.focus.takeIf { it.isNotBlank() }
                                        ).joinToString(" · "),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = FitCoreMutedGray
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (attendance.isEmpty()) {
                        item { EmptySectionCard("No gym check-in logs yet.") }
                    } else {
                        items(attendance, key = { it.id }) { log ->
                            FitCoreCardContainer {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(log.date.ifBlank { "Check-In" }, style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                                    Text(log.status, style = MaterialTheme.typography.labelMedium, color = FitCoreSuccess)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "In: ${log.checkInTime.ifBlank { "-" }}  ·  Out: ${log.checkOutTime.ifBlank { "-" }}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FitCoreMutedGray
                                )
                            }
                        }
                    }
                }

                else -> {
                    if (payments.isEmpty()) {
                        item { EmptySectionCard("No PKR payment records found.") }
                    } else {
                        items(payments, key = { it.id }) { pay ->
                            FitCoreCardContainer {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(pay.description, style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                                    Text(pay.status, style = MaterialTheme.typography.labelMedium, color = FitCoreSuccess)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(formatPkr(pay.amount), style = MaterialTheme.typography.titleLarge, color = FitCoreCrimson)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "${pay.date} · ${pay.method} · Ref #${pay.reference}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FitCoreMutedGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySectionCard(message: String) {
    FitCoreCardContainer {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
    }
}
