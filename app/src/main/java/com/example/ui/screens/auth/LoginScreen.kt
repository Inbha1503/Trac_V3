package com.example.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.glassScreenBackground
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DeepSageGreen
import com.example.ui.theme.ForestGreenHeader
import com.example.ui.theme.GlassBorderSage
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassPanelLight
import com.example.ui.theme.GlassPanelSage
import com.example.ui.theme.SageAccent
import com.example.ui.theme.SageCardBg
import com.example.ui.theme.SageOutline
import com.example.ui.theme.SoftSageGreen
import com.example.ui.theme.TextMutedDark

@Composable
fun LoginScreen(
    onLoginSuccess: (phone: String, otp: String) -> Unit,
    isLoggingIn: Boolean
) {
    var phoneNumber by remember { mutableStateOf("9842154321") }
    var otpCode by remember { mutableStateOf("8890") }
    var isOtpSent by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .glassScreenBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Emblem
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepSageGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Agriculture,
                    contentDescription = "AIDHUNT Trac Logo",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "AIDHUNT Trac",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreenHeader
            )

            Text(
                text = "Shared Tractor Business Management",
                fontSize = 14.sp,
                color = SageAccent,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Shared Account Notice Card
            GlassCard(
                containerColor = GlassPanelSage,
                borderColor = GlassBorderSage,
                elevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = null,
                        tint = DeepSageGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Single Shared Login: Owner & 2 Partners share this account with 100% offline & auto-cloud sync across all devices.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = ForestGreenHeader
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Phone Input
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Registered Partner Mobile No.") },
                leadingIcon = {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = SageAccent)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_phone_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepSageGreen,
                    unfocusedBorderColor = SageOutline,
                    focusedLabelColor = DeepSageGreen
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // OTP Input
            if (isOtpSent) {
                OutlinedTextField(
                    value = otpCode,
                    onValueChange = { otpCode = it },
                    label = { Text("Enter 4-Digit OTP (Default: 8890)") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = SageAccent)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_otp_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepSageGreen,
                        unfocusedBorderColor = SageOutline,
                        focusedLabelColor = DeepSageGreen
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        onLoginSuccess(phoneNumber, otpCode)
                    },
                    enabled = !isLoggingIn && phoneNumber.isNotBlank() && otpCode.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("verify_otp_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSageGreen)
                ) {
                    if (isLoggingIn) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Verify OTP & Open App", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Button(
                    onClick = { isOtpSent = true },
                    enabled = phoneNumber.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("send_otp_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSageGreen)
                ) {
                    Text("Get Login OTP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "— Or Quick Select Partner —",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick partner selector buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        phoneNumber = "9842154321"
                        otpCode = "8890"
                        onLoginSuccess("9842154321", "8890")
                    },
                    modifier = Modifier.weight(1f).testTag("quick_login_muthu"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Muthu\n(Owner)", textAlign = TextAlign.Center, fontSize = 11.sp, lineHeight = 14.sp)
                }

                OutlinedButton(
                    onClick = {
                        phoneNumber = "9789012345"
                        otpCode = "8890"
                        onLoginSuccess("9789012345", "8890")
                    },
                    modifier = Modifier.weight(1f).testTag("quick_login_suresh"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Suresh\n(Partner)", textAlign = TextAlign.Center, fontSize = 11.sp, lineHeight = 14.sp)
                }

                OutlinedButton(
                    onClick = {
                        phoneNumber = "9443267890"
                        otpCode = "8890"
                        onLoginSuccess("9443267890", "8890")
                    },
                    modifier = Modifier.weight(1f).testTag("quick_login_ramesh"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Ramesh\n(Partner)", textAlign = TextAlign.Center, fontSize = 11.sp, lineHeight = 14.sp)
                }
            }
        }
    }
}
