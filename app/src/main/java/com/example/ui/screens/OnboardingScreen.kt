package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: MainViewModel,
    onOnboarded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentRole by viewModel.onboardingRole.collectAsState()
    val name by viewModel.onboardingName.collectAsState()
    val age by viewModel.onboardingAge.collectAsState()
    val nid by viewModel.onboardingNid.collectAsState()
    val parentNid by viewModel.onboardingParentNid.collectAsState()
    val birthCert by viewModel.onboardingBirthCert.collectAsState()
    val certDetails by viewModel.onboardingCertDetails.collectAsState()
    val email by viewModel.onboardingEmail.collectAsState()
    val phone by viewModel.onboardingPhone.collectAsState()
    val error by viewModel.registrationError.collectAsState()

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightIndigo, DeepSpaceBlue)
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Brand Header
            Image(
                painter = painterResource(id = AppResources.appIcon),
                contentDescription = "Heal Me Logo",
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, MoonlitLavender, RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Heal Me",
                style = MaterialTheme.typography.displayLarge,
                color = PureCreamText,
                textAlign = TextAlign.Center
            )

            Text(
                text = "A safe, gentle space to share your feelings and find support",
                style = MaterialTheme.typography.bodyMedium,
                color = StarLightText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Main Registration Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_card"),
                colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, SoftDuskViolet)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "How would you like to use Heal Me?",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureCreamText,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Role Selection Grid/Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Storyteller", "Storygoer", "Professional").forEach { role ->
                            val isSelected = currentRole == role
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) MoonlitLavender else DeepSpaceBlue)
                                    .border(1.dp, if (isSelected) MoonlitLavender else SoftDuskViolet, RoundedCornerShape(12.dp))
                                    .clickable { viewModel.setOnboardingRole(role) }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = role,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MidnightIndigo else StarLightText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Role Description
                    val roleDescription = when (currentRole) {
                        "Storyteller" -> "Share Your Story: A safe, quiet, and friendly space to share your feelings without any judgment."
                        "Storygoer" -> "Kind Listener: Help others by listening with a warm heart when they need someone to talk to (Age 22+)."
                        else -> "Professional Helper: Licensed therapists or counselors who can offer gentle, structured guidance."
                    }
                    Text(
                        text = roleDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarLightText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Inputs
                    OutlinedTextField(
                        value = name,
                        onValueChange = { viewModel.setOnboardingName(it) },
                        label = { Text("Your Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MoonlitLavender) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("name_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MoonlitLavender,
                            unfocusedBorderColor = SoftDuskViolet,
                            focusedLabelColor = MoonlitLavender,
                            unfocusedLabelColor = StarLightText,
                            focusedTextColor = PureCreamText,
                            unfocusedTextColor = PureCreamText
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = age,
                        onValueChange = { viewModel.setOnboardingAge(it) },
                        label = { Text("Your Age") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = MoonlitLavender) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("age_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MoonlitLavender,
                            unfocusedBorderColor = SoftDuskViolet,
                            focusedLabelColor = MoonlitLavender,
                            unfocusedLabelColor = StarLightText,
                            focusedTextColor = PureCreamText,
                            unfocusedTextColor = PureCreamText
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Dynamic Fields based on Role & Verification rules
                    AnimatedContent(targetState = currentRole, label = "RoleForm") { role ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            when (role) {
                                "Storyteller" -> {
                                    val parsedAge = age.toIntOrNull() ?: 18
                                    if (parsedAge in 15..17) {
                                        Text(
                                            text = "Note: Under-18 registration requires a parent's National ID (NID) and your birth certificate.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmHealingGlow,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )

                                        OutlinedTextField(
                                            value = parentNid,
                                            onValueChange = { viewModel.setOnboardingParentNid(it) },
                                            label = { Text("Parent's National ID (NID) Number") },
                                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MoonlitLavender) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MoonlitLavender,
                                                unfocusedBorderColor = SoftDuskViolet,
                                                focusedLabelColor = MoonlitLavender,
                                                focusedTextColor = PureCreamText,
                                                unfocusedTextColor = PureCreamText
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        OutlinedTextField(
                                            value = birthCert,
                                            onValueChange = { viewModel.setOnboardingBirthCert(it) },
                                            label = { Text("Birth Certificate Number") },
                                            leadingIcon = { Icon(Icons.Default.AccountBox, contentDescription = null, tint = MoonlitLavender) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MoonlitLavender,
                                                unfocusedBorderColor = SoftDuskViolet,
                                                focusedLabelColor = MoonlitLavender,
                                                focusedTextColor = PureCreamText,
                                                unfocusedTextColor = PureCreamText
                                            )
                                        )
                                    } else {
                                        OutlinedTextField(
                                            value = nid,
                                            onValueChange = { viewModel.setOnboardingNid(it) },
                                            label = { Text("Your National ID (NID) Number") },
                                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MoonlitLavender) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MoonlitLavender,
                                                unfocusedBorderColor = SoftDuskViolet,
                                                focusedLabelColor = MoonlitLavender,
                                                focusedTextColor = PureCreamText,
                                                unfocusedTextColor = PureCreamText
                                            )
                                        )
                                    }
                                }
                                "Storygoer" -> {
                                    Text(
                                        text = "Listeners must be kind adults (at least 22 years old) and will take a simple, short quiz after signing up to make sure they are ready to help.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = StarLightText,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                                "Professional" -> {
                                    OutlinedTextField(
                                        value = nid,
                                        onValueChange = { viewModel.setOnboardingNid(it) },
                                        label = { Text("National ID (NID) Number") },
                                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MoonlitLavender) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MoonlitLavender,
                                            unfocusedBorderColor = SoftDuskViolet,
                                            focusedLabelColor = MoonlitLavender,
                                            focusedTextColor = PureCreamText,
                                            unfocusedTextColor = PureCreamText
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = certDetails,
                                        onValueChange = { viewModel.setOnboardingCertDetails(it) },
                                        label = { Text("Professional Certification & Degrees") },
                                        leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, tint = MoonlitLavender) },
                                        placeholder = { Text("e.g. Masters in Counseling, Psychiatry Degree") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MoonlitLavender,
                                            unfocusedBorderColor = SoftDuskViolet,
                                            focusedLabelColor = MoonlitLavender,
                                            focusedTextColor = PureCreamText,
                                            unfocusedTextColor = PureCreamText
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = { viewModel.setOnboardingEmail(it) },
                                        label = { Text("Professional Email") },
                                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MoonlitLavender) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MoonlitLavender,
                                            unfocusedBorderColor = SoftDuskViolet,
                                            focusedLabelColor = MoonlitLavender,
                                            focusedTextColor = PureCreamText,
                                            unfocusedTextColor = PureCreamText
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { viewModel.setOnboardingPhone(it) },
                                        label = { Text("Contact Phone") },
                                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = MoonlitLavender) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MoonlitLavender,
                                            unfocusedBorderColor = SoftDuskViolet,
                                            focusedLabelColor = MoonlitLavender,
                                            focusedTextColor = PureCreamText,
                                            unfocusedTextColor = PureCreamText
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Error Box
                    error?.let { err ->
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(AlertCrimson.copy(alpha = 0.15f))
                                .border(1.dp, AlertCrimson, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = "Error", tint = AlertCrimson)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AlertCrimson
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Register Button
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            if (viewModel.registerUser()) {
                                onOnboarded()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("submit_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoonlitLavender,
                            contentColor = MidnightIndigo
                        )
                    ) {
                        Text(
                            text = "Enter Sanctuary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
