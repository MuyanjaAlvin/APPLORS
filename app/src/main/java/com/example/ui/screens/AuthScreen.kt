package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.GlowingGradientButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.CinemaViewModel
import com.example.ui.viewmodel.UserType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: CinemaViewModel,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var code2FA by remember { mutableStateOf("") }
    
    // Auth sub-states
    var showForgotPassword by remember { mutableStateOf(false) }
    var show2FAScreen by remember { mutableStateOf(false) }
    var showVerificationNotice by remember { mutableStateOf(false) }
    var usePhoneLogin by remember { mutableStateOf(false) }

    val userType by viewModel.currentUserType.collectAsState()

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF140202), // hint of crimson dark
            Color(0xFF070709)
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().maxWidthIn(maxWidth = 450.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            
            // KACINEMA BRANDING Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = "Logo",
                    tint = PrimaryRed,
                    modifier = Modifier.size(42.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "KACINEMA",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
            }
            Text(
                text = "STREAM THE FUTURE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.secondary,
                letterSpacing = 4.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Auth card selector
            Crossfade(
                targetState = when {
                    showForgotPassword -> "forgot"
                    show2FAScreen -> "2fa"
                    showVerificationNotice -> "verify"
                    else -> "auth"
                },
                label = "auth_screen_switch"
            ) { screen ->
                when (screen) {
                    "forgot" -> {
                        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Forgot Password",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            Text(
                                text = "Enter your verified email address and we'll send you a secure link to reset your credentials.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address") },
                                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = "Email") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryRed,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                    focusedLabelColor = PrimaryRed
                                ),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                            )
                            GlowingGradientButton(
                                text = "Send Reset Link",
                                onClick = {
                                    Toast.makeText(context, "Reset link dispatched securely to $email", Toast.LENGTH_LONG).show()
                                    showForgotPassword = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            TextButton(onClick = { showForgotPassword = false }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                                Text("Back to Login", color = Color.White)
                            }
                        }
                    }

                    "2fa" -> {
                        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Two-Factor Verification",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = "A secure verification code has been dispatched to your mobile device for added safety.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            OutlinedTextField(
                                value = code2FA,
                                onValueChange = { code2FA = it },
                                label = { Text("6-Digit Code") },
                                leadingIcon = { Icon(Icons.Outlined.Shield, contentDescription = "Shield") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryRed,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                    focusedLabelColor = PrimaryRed
                                ),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                            )
                            GlowingGradientButton(
                                text = "Verify & Access",
                                onClick = {
                                    if (code2FA.length >= 4) {
                                        Toast.makeText(context, "Authentication successful!", Toast.LENGTH_SHORT).show()
                                        show2FAScreen = false
                                        onAuthSuccess()
                                    } else {
                                        Toast.makeText(context, "Please enter a valid code", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("verify_2fa_btn")
                            )
                        }
                    }

                    "verify" -> {
                        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Check Your Email",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = "We sent an email verification message to your address. Please tap the verification link inside to unlock premium content access.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            GlowingGradientButton(
                                text = "I've Verified",
                                onClick = {
                                    showVerificationNotice = false
                                    show2FAScreen = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            TextButton(
                                onClick = { Toast.makeText(context, "Verification email resent!", Toast.LENGTH_SHORT).show() },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text("Resend Code", color = PrimaryRed)
                            }
                        }
                    }

                    else -> {
                        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (isSignUp) "Create Account" else "Welcome Back",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // Phone vs Email switch
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (!usePhoneLogin) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                                        .clickable { usePhoneLogin = false }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Email", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (usePhoneLogin) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                                        .clickable { usePhoneLogin = true }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Phone", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (!usePhoneLogin) {
                                // Email field
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email Address") },
                                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = "Email") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryRed,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                        focusedLabelColor = PrimaryRed
                                    ),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("email_input")
                                )
                            } else {
                                // Phone field
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Phone Number") },
                                    leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = "Phone") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryRed,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                        focusedLabelColor = PrimaryRed
                                    ),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("phone_input")
                                )
                            }

                            // Password field
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = "Lock") },
                                visualTransformation = PasswordVisualTransformation(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryRed,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                    focusedLabelColor = PrimaryRed
                                ),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).testTag("password_input")
                            )

                            if (!isSignUp) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Text(
                                        text = "Forgot Password?",
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable { showForgotPassword = true }
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            GlowingGradientButton(
                                text = if (isSignUp) "Register" else "Login",
                                onClick = {
                                    if (usePhoneLogin && phone.isEmpty()) {
                                        Toast.makeText(context, "Enter your phone number", Toast.LENGTH_SHORT).show()
                                    } else if (!usePhoneLogin && email.isEmpty()) {
                                        Toast.makeText(context, "Enter your email", Toast.LENGTH_SHORT).show()
                                    } else {
                                        if (isSignUp) {
                                            showVerificationNotice = true
                                        } else {
                                            show2FAScreen = true
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("submit_button")
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Social logins (Google, Apple, Facebook)
                            Text(
                                text = "or continue with",
                                fontSize = 11.sp,
                                color = TextMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                IconButton(
                                    onClick = {
                                        Toast.makeText(context, "Logging in via Google...", Toast.LENGTH_SHORT).show()
                                        show2FAScreen = true
                                    },
                                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).size(48.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.Language, contentDescription = "Google", tint = Color.White)
                                }
                                IconButton(
                                    onClick = {
                                        Toast.makeText(context, "Logging in via Apple...", Toast.LENGTH_SHORT).show()
                                        show2FAScreen = true
                                    },
                                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).size(48.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.Key, contentDescription = "Apple", tint = Color.White)
                                }
                                IconButton(
                                    onClick = {
                                        Toast.makeText(context, "Logging in via Facebook...", Toast.LENGTH_SHORT).show()
                                        show2FAScreen = true
                                    },
                                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).size(48.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.Public, contentDescription = "Facebook", tint = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (isSignUp) "Already have an account? " else "New to KACINEMA? ",
                                    color = TextMuted,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = if (isSignUp) "Login Now" else "Sign Up Now",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.clickable { isSignUp = !isSignUp }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Premium Profile Selector (GUEST, SUBSCRIBER, CREATOR, ADMIN)
            GlassmorphicCard(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "DEV-MODE ROLE SIMULATOR",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Instantly switch user roles to test specialized workflows, admin moderation panels, and creator earnings dashboards.",
                    fontSize = 11.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val roles = listOf(UserType.GUEST, UserType.SUBSCRIBER, UserType.CREATOR, UserType.ADMIN)
                    roles.forEach { role ->
                        val isSelected = userType == role
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) PrimaryRed else Color.White.copy(alpha = 0.05f))
                                .clickable {
                                    viewModel.switchUserType(role)
                                    Toast.makeText(context, "Role Switched to: ${role.name}", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = role.name.substring(0, minOf(role.name.length, 4)),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onAuthSuccess() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Skip To Dashboard (${userType.name})", color = Color.White, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// Inline extension
fun Modifier.maxWidthIn(maxWidth: androidx.compose.ui.unit.Dp): Modifier {
    return this.widthIn(max = maxWidth)
}
