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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.fitcore.companion.data.model.PortalAccountType
import com.fitcore.companion.ui.components.FitCoreCardContainer
import com.fitcore.companion.ui.theme.FitCoreBorder
import com.fitcore.companion.ui.theme.FitCoreCharcoal
import com.fitcore.companion.ui.theme.FitCoreCrimson
import com.fitcore.companion.ui.theme.FitCoreElevated
import com.fitcore.companion.ui.theme.FitCoreMutedGray
import com.fitcore.companion.ui.theme.FitCoreTextPrimary

@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onSignInEmail: (String, String, PortalAccountType) -> Unit,
    onSignUpWebsiteUser: (String, String, String) -> Unit,
    onGoogleSignIn: (android.content.Context, PortalAccountType) -> Unit,
    onOpenPublicExplore: () -> Unit
) {
    val context = LocalContext.current
    var portalType by remember { mutableStateOf(PortalAccountType.MEMBER) }
    var isSignUpMode by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FitCoreCharcoal)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "FITCORE",
            style = MaterialTheme.typography.displaySmall,
            color = FitCoreCrimson,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Strength, conditioning, and real-time coaching synced with your FitCore gym profile.",
            style = MaterialTheme.typography.bodyMedium,
            color = FitCoreMutedGray
        )
        Spacer(modifier = Modifier.height(24.dp))

        FitCoreCardContainer {
            Text(
                text = "Select Account Portal",
                style = MaterialTheme.typography.titleMedium,
                color = FitCoreTextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = portalType == PortalAccountType.MEMBER,
                    onClick = {
                        portalType = PortalAccountType.MEMBER
                        isSignUpMode = false
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = FitCoreCrimson,
                        activeContentColor = FitCoreTextPrimary,
                        inactiveContainerColor = FitCoreElevated,
                        inactiveContentColor = FitCoreMutedGray
                    )
                ) {
                    Text("Member Portal")
                }
                SegmentedButton(
                    selected = portalType == PortalAccountType.WEBSITE_USER,
                    onClick = { portalType = PortalAccountType.WEBSITE_USER },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = FitCoreCrimson,
                        activeContentColor = FitCoreTextPrimary,
                        inactiveContainerColor = FitCoreElevated,
                        inactiveContentColor = FitCoreMutedGray
                    )
                ) {
                    Text("Website User")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isSignUpMode && portalType == PortalAccountType.WEBSITE_USER) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            errorMessage?.let {
                Spacer(modifier = Modifier.height(10.dp))
                Text(it, color = FitCoreCrimson, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                onClick = {
                    if (isSignUpMode && portalType == PortalAccountType.WEBSITE_USER) {
                        onSignUpWebsiteUser(fullName, email, password)
                    } else {
                        onSignInEmail(email, password, portalType)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = FitCoreCrimson),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = when {
                        isLoading -> "Connecting..."
                        isSignUpMode -> "Create Website Account"
                        portalType == PortalAccountType.MEMBER -> "Sign In to Member Portal"
                        else -> "Sign In as Website User"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                enabled = !isLoading,
                onClick = { onGoogleSignIn(context, portalType) },
                border = BorderStroke(1.dp, FitCoreBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Continue with Google", color = FitCoreTextPrimary)
            }

            if (portalType == PortalAccountType.WEBSITE_USER) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(onClick = { isSignUpMode = !isSignUpMode }) {
                        Text(
                            text = if (isSignUpMode) "Already have an account? Sign In" else "New to FitCore? Create Website Account",
                            color = FitCoreMutedGray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        TextButton(
            onClick = onOpenPublicExplore,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Explore Gym Facilities, Classes & Shop without signing in", color = FitCoreMutedGray)
        }
    }
}
