package com.fitcore.companion.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitcore.companion.ui.theme.FitCoreBorder
import com.fitcore.companion.ui.theme.FitCoreCard
import com.fitcore.companion.ui.theme.FitCoreCharcoal
import com.fitcore.companion.ui.theme.FitCoreCrimson
import com.fitcore.companion.ui.theme.FitCoreMutedGray
import com.fitcore.companion.ui.theme.FitCoreTextPrimary
import com.fitcore.companion.ui.viewmodel.CoachChatMessage

@Composable
fun HealthCoachScreen(
    messages: List<CoachChatMessage>,
    isLoading: Boolean,
    errorMessage: String?,
    onSendMessage: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FitCoreCharcoal)
            .padding(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FitCoreCard,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, FitCoreBorder)
        ) {
            Text(
                text = "Medical Disclaimer: AI Health Coach provides general fitness, nutrition, and recovery education—not medical advice.",
                style = MaterialTheme.typography.labelMedium,
                color = FitCoreMutedGray,
                modifier = Modifier.padding(12.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.isUser) FitCoreCrimson else FitCoreCard,
                        shape = RoundedCornerShape(14.dp),
                        border = if (msg.isUser) null else BorderStroke(1.dp, FitCoreBorder),
                        modifier = Modifier.fillMaxWidth(0.86f)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FitCoreTextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        errorMessage?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, color = FitCoreCrimson, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask about workouts, nutrition, recovery...") },
                modifier = Modifier.weight(1f),
                maxLines = 3
            )
            Spacer(Modifier.width(8.dp))
            Button(
                enabled = !isLoading && input.isNotBlank(),
                onClick = {
                    val text = input
                    input = ""
                    onSendMessage(text)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FitCoreCrimson),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Text(if (isLoading) "..." else "Send")
            }
        }
    }
}
