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
import com.fitcore.companion.data.model.AnnouncementItem
import com.fitcore.companion.data.model.GymClass
import com.fitcore.companion.data.model.GymFacility
import com.fitcore.companion.data.model.ShopProduct
import com.fitcore.companion.data.model.TrainerProfile
import com.fitcore.companion.ui.components.FitCoreCardContainer
import com.fitcore.companion.ui.components.formatPkr
import com.fitcore.companion.ui.theme.FitCoreCharcoal
import com.fitcore.companion.ui.theme.FitCoreCrimson
import com.fitcore.companion.ui.theme.FitCoreMutedGray
import com.fitcore.companion.ui.theme.FitCoreSuccess
import com.fitcore.companion.ui.theme.FitCoreTextPrimary

@Composable
fun ExploreScreen(
    facilities: List<GymFacility>,
    classes: List<GymClass>,
    trainers: List<TrainerProfile>,
    shopProducts: List<ShopProduct>,
    announcements: List<AnnouncementItem>
) {
    val tabs = listOf("Facilities", "Classes", "Trainers", "Shop (PKR)", "Announcements")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = FitCoreCharcoal,
            contentColor = FitCoreTextPrimary,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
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
                0 -> items(facilities, key = { it.id }) { fac ->
                    FitCoreCardContainer {
                        Text(fac.name, style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                        if (fac.zone.isNotBlank() || fac.hours.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                listOfNotNull(fac.zone.takeIf { it.isNotBlank() }, fac.hours.takeIf { it.isNotBlank() }).joinToString(" · "),
                                style = MaterialTheme.typography.labelMedium,
                                color = FitCoreCrimson
                            )
                        }
                        if (fac.description.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(fac.description, style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
                        }
                    }
                }

                1 -> items(classes, key = { it.id }) { cls ->
                    FitCoreCardContainer {
                        Text(cls.title, style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            listOfNotNull(
                                cls.schedule.takeIf { it.isNotBlank() },
                                cls.duration.takeIf { it.isNotBlank() },
                                cls.level.takeIf { it.isNotBlank() }
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodyMedium,
                            color = FitCoreCrimson
                        )
                        if (cls.instructor.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Instructor: ${cls.instructor}", style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
                        }
                    }
                }

                2 -> items(trainers, key = { it.id }) { tr ->
                    FitCoreCardContainer {
                        Text(tr.name, style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                        if (tr.specialty.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(tr.specialty, style = MaterialTheme.typography.labelMedium, color = FitCoreCrimson)
                        }
                        if (tr.bio.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(tr.bio, style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
                        }
                    }
                }

                3 -> items(shopProducts, key = { it.id }) { prod ->
                    FitCoreCardContainer {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(prod.name, style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                            Text(
                                text = if (prod.inStock) "In Stock" else "Out of Stock",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (prod.inStock) FitCoreSuccess else FitCoreMutedGray
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(formatPkr(prod.price), style = MaterialTheme.typography.titleLarge, color = FitCoreCrimson)
                        if (prod.description.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(prod.description, style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
                        }
                    }
                }

                else -> items(announcements, key = { it.id }) { ann ->
                    FitCoreCardContainer {
                        Text(ann.title, style = MaterialTheme.typography.titleMedium, color = FitCoreTextPrimary)
                        if (ann.publishedAt.isNotBlank() || ann.category.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                listOfNotNull(ann.category.takeIf { it.isNotBlank() }, ann.publishedAt.takeIf { it.isNotBlank() }).joinToString(" · "),
                                style = MaterialTheme.typography.labelMedium,
                                color = FitCoreCrimson
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(ann.body, style = MaterialTheme.typography.bodyMedium, color = FitCoreMutedGray)
                    }
                }
            }
        }
    }
}
