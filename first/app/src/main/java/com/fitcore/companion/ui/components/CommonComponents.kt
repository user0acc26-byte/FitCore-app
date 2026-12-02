package com.fitcore.companion.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.fitcore.companion.ui.theme.FitCoreBorder
import com.fitcore.companion.ui.theme.FitCoreCard
import com.fitcore.companion.ui.theme.FitCoreCrimson
import com.fitcore.companion.ui.theme.FitCoreMutedGray
import com.fitcore.companion.ui.theme.FitCoreTextPrimary
import com.fitcore.companion.ui.theme.FitCoreWarning
import java.text.NumberFormat
import java.util.Locale

fun formatPkr(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }
    return "PKR ${nf.format(amount)}"
}

@Composable
fun FitCoreCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = FitCoreCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, FitCoreBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun MustChangePasswordBanner(
    onOpenChangePassword: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FitCoreCrimson.copy(alpha = 0.14f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, FitCoreCrimson)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Password Update Required",
                    style = MaterialTheme.typography.titleMedium,
                    color = FitCoreTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Your account requires a new personal password before continued use.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FitCoreTextPrimary.copy(alpha = 0.85f)
                )
            }
            Button(
                onClick = onOpenChangePassword,
                colors = ButtonDefaults.buttonColors(containerColor = FitCoreCrimson),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Update", color = FitCoreTextPrimary)
            }
        }
    }
}

@Composable
fun ChangePasswordDialog(
    isLoading: Boolean,
    statusMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitCoreCard,
        title = { Text("Update Password", color = FitCoreTextPrimary) },
        text = {
            Column {
                Text(
                    text = "Set a strong password of at least 6 characters.",
                    color = FitCoreMutedGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; localError = null },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; localError = null },
                    label = { Text("Confirm Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                localError?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = FitCoreCrimson, style = MaterialTheme.typography.bodyMedium)
                }
                statusMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = FitCoreWarning, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = FitCoreCrimson),
                onClick = {
                    if (password.length < 6) {
                        localError = "Password must be at least 6 characters."
                    } else if (password != confirmPassword) {
                        localError = "Passwords do not match."
                    } else {
                        onSubmit(password)
                    }
                }
            ) {
                Text(if (isLoading) "Saving..." else "Save Password")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Later", color = FitCoreMutedGray)
            }
        }
    )
}
