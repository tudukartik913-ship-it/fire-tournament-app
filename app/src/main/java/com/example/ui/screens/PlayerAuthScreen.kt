package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PlayerSessionState
import com.example.ui.theme.EsportsTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerAuthScreen(
    playerSession: PlayerSessionState,
    referralBonusInr: Int,
    onRequestLoginOtp: (email: String, phoneNumber: String, password: String) -> Unit,
    onRequestRegisterOtp: (
        email: String,
        phoneNumber: String,
        password: String,
        confirmPassword: String,
        referralCode: String
    ) -> Unit,
    onVerifyOtp: (otp: String) -> Unit,
    onResendOtp: () -> Unit,
    onCancelOtp: () -> Unit,
    onClearError: () -> Unit,
    onOpenAdminPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsportsTheme.colors
    var isRegisterMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(playerSession.otpChallengeActive) {
        if (!playerSession.otpChallengeActive) {
            otpInput = ""
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.hotRose.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.2f, 0f),
                        radius = size.width * 0.9f
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.2f, 0f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.neonPurple.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.85f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.85f, size.height * 0.85f)
                )
            }
            .padding(16.dp)
            .testTag("player_auth_screen")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Emblem & Title (Owner can long-press emblem privately to access Admin Console)
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(colors.electricBlue, colors.neonPurple)))
                    .combinedClickable(
                        onClick = {},
                        onLongClick = onOpenAdminPortal
                    )
                    .padding(2.5.dp)
                    .testTag("auth_brand_emblem")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_uchiha_akatsuki_logo),
                    contentDescription = stringResource(id = R.string.cd_brand_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "SANJAY ",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "ESPORTS",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = colors.cyberCyan
                    )
                }
                Text(
                    text = "FREE FIRE TOURNAMENT ARENA • ₹1 = ₹1",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = colors.victoryGold
                )
            }

            // Auth Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colors.navySurface,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(colors.electricBlue.copy(alpha = 0.7f), colors.neonPurple.copy(alpha = 0.7f)))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    if (playerSession.otpChallengeActive) {
                        // Phone OTP Verification Step
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Sms,
                                contentDescription = null,
                                tint = colors.cyberCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "VERIFY PHONE NUMBER OTP",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.cyberCyan
                            )
                        }

                        Text(
                            text = "Enter the 6-digit OTP sent via SMS to +91 ${playerSession.pendingPhoneNumber} to complete ${if (playerSession.otpIsRegisterMode) "registration" else "login"}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.navyDeep,
                            border = BorderStroke(1.dp, colors.liveEmerald.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sms_otp_delivery_banner")
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = "SMS OTP SENT TO +91 ${playerSession.pendingPhoneNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.liveEmerald
                                )
                                Text(
                                    text = "Check your phone's SMS Messages inbox. Single-use 6-digit OTP is valid for 5 minutes.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = {
                                otpInput = it.filter(Char::isDigit).take(6)
                                onClearError()
                            },
                            label = { Text("Enter 6-Digit Phone OTP") },
                            leadingIcon = { Icon(Icons.Filled.Sms, contentDescription = null, tint = colors.cyberCyan) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.navyDeep,
                                unfocusedContainerColor = colors.navyDeep,
                                focusedBorderColor = colors.cyberCyan,
                                unfocusedBorderColor = colors.navyBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_auth_otp_input")
                        )

                        Text(
                            text = "Attempts left: ${playerSession.otpAttemptsRemaining}/5 • Single-use cryptographic OTP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (!playerSession.authError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.hotRose.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, colors.hotRose.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = playerSession.authError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.hotRose,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { onVerifyOtp(otpInput) },
                            enabled = otpInput.length == 6 && !playerSession.isSendingOtp,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.liveEmerald,
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("player_auth_verify_otp_button")
                        ) {
                            Text(
                                text = if (playerSession.otpIsRegisterMode) {
                                    "VERIFY OTP & REGISTER"
                                } else {
                                    "VERIFY OTP & LOGIN"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(
                                onClick = {
                                    otpInput = ""
                                    onResendOtp()
                                },
                                enabled = !playerSession.isSendingOtp,
                                modifier = Modifier.testTag("player_auth_resend_otp_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    tint = colors.cyberCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (playerSession.isSendingOtp) "Sending..." else "Resend SMS OTP",
                                    color = colors.cyberCyan
                                )
                            }
                            TextButton(
                                onClick = {
                                    otpInput = ""
                                    onCancelOtp()
                                },
                                modifier = Modifier.testTag("player_auth_cancel_otp_button")
                            ) {
                                Text("Change Details", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        // Mode Switch Tabs
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                onClick = {
                                    isRegisterMode = false
                                    onClearError()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (!isRegisterMode) colors.electricBlue else colors.navyDeep,
                                border = BorderStroke(1.dp, if (!isRegisterMode) colors.cyberCyan else colors.navyBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("player_auth_login_tab")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "LOGIN",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (!isRegisterMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    isRegisterMode = true
                                    onClearError()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isRegisterMode) colors.neonPurple else colors.navyDeep,
                                border = BorderStroke(1.dp, if (isRegisterMode) colors.cyberCyan else colors.navyBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("player_auth_register_tab")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "REGISTER",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isRegisterMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (isRegisterMode) {
                                "Register with Email, Phone OTP & Password. Invite friends later to earn ₹$referralBonusInr per verified referral!"
                            } else {
                                "Sign in with Email, 10-digit Phone Number, Password & Phone OTP verification."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                onClearError()
                            },
                            label = { Text("Email Address") },
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = colors.cyberCyan) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.navyDeep,
                                unfocusedContainerColor = colors.navyDeep,
                                focusedBorderColor = colors.cyberCyan,
                                unfocusedBorderColor = colors.navyBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_auth_email_input")
                        )

                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = {
                                phoneNumber = it.filter(Char::isDigit).take(10)
                                onClearError()
                            },
                            label = { Text("10-Digit Phone Number (OTP Verified)") },
                            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = colors.liveEmerald) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.navyDeep,
                                unfocusedContainerColor = colors.navyDeep,
                                focusedBorderColor = colors.cyberCyan,
                                unfocusedBorderColor = colors.navyBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_auth_phone_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                onClearError()
                            },
                            label = { Text(if (isRegisterMode) "Create Password (min 6 chars)" else "Password") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = colors.neonPurple) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showPassword) "Hide password" else "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.navyDeep,
                                unfocusedContainerColor = colors.navyDeep,
                                focusedBorderColor = colors.cyberCyan,
                                unfocusedBorderColor = colors.navyBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_auth_password_input")
                        )

                        if (isRegisterMode) {
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = {
                                    confirmPassword = it
                                    onClearError()
                                },
                                label = { Text("Confirm Password") },
                                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = colors.neonPurple) },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = colors.navyDeep,
                                    unfocusedContainerColor = colors.navyDeep,
                                    focusedBorderColor = colors.cyberCyan,
                                    unfocusedBorderColor = colors.navyBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("player_auth_confirm_password_input")
                            )

                            OutlinedTextField(
                                value = referralCode,
                                onValueChange = {
                                    referralCode = it.trim().uppercase().take(12)
                                    onClearError()
                                },
                                label = { Text("Referral Code (Optional • ₹$referralBonusInr Bonus)") },
                                placeholder = { Text("e.g. SNJ4K9P2") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.CardGiftcard,
                                        contentDescription = null,
                                        tint = colors.victoryGold
                                    )
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = colors.navyDeep,
                                    unfocusedContainerColor = colors.navyDeep,
                                    focusedBorderColor = colors.victoryGold,
                                    unfocusedBorderColor = colors.navyBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("player_auth_referral_input")
                            )
                        }

                        if (!playerSession.authError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.hotRose.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, colors.hotRose.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = playerSession.authError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.hotRose,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (isRegisterMode) {
                                    onRequestRegisterOtp(email, phoneNumber, password, confirmPassword, referralCode)
                                } else {
                                    onRequestLoginOtp(email, phoneNumber, password)
                                }
                            },
                            enabled = !playerSession.isSendingOtp,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRegisterMode) colors.neonPurple else colors.electricBlue
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("player_auth_submit_button")
                        ) {
                            if (playerSession.isSendingOtp) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "SENDING SMS OTP...",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            } else {
                                Text(
                                    text = "SEND SMS OTP & CONTINUE",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = colors.liveEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Phone OTP + PBKDF2-HMAC-SHA256 • Refer & Earn ₹$referralBonusInr",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "SANJAY ESPORTS • Official Free Fire Tournament Arena",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
