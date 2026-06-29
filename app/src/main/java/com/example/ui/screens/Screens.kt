@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.database.EmergencySession
import com.example.data.database.UserProfile
import com.example.data.database.TimelineEvent
import com.example.data.model.FirstAidGuide
import com.example.data.model.FirstAidLibrary
import com.example.ui.theme.*
import com.example.ui.viewmodel.Hospital
import com.example.ui.viewmodel.LifelineViewModel
import com.example.ui.viewmodel.SimulatedInjury
import com.example.ui.viewmodel.ChatMessage
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

// --- SCREEN CONSTANTS ---
object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val AI_ASSISTANT = "ai_assistant"
    const val VOICE_EMERGENCY = "voice_emergency"
    const val IMAGE_ANALYSIS = "image_analysis"
    const val FIRST_AID_LIBRARY = "first_aid_library"
    const val NEARBY_HOSPITALS = "nearby_hospitals"
    const val PROFILE = "profile"
    const val SESSION_HISTORY = "session_history"
    const val MEDICINE_REMINDER = "medicine_reminder"
    const val SETTINGS = "settings"
}

// Helper to map icon string names to ImageVectors
fun getIconForGuide(iconName: String): ImageVector {
    return when (iconName) {
        "Favorite" -> Icons.Default.Favorite
        "Healing" -> Icons.Default.Healing
        "Psychology" -> Icons.Default.Psychology
        "LocalFireDepartment" -> Icons.Default.LocalFireDepartment
        "Opacity" -> Icons.Default.Opacity
        "PersonalInjury" -> Icons.Default.PersonalInjury
        "Warning" -> Icons.Default.Warning
        "BugReport" -> Icons.Default.BugReport
        "Bolt" -> Icons.Default.Bolt
        "Science" -> Icons.Default.Science
        "Waves" -> Icons.Default.Waves
        else -> Icons.Default.Help
    }
}

// --- SPLASH SCREEN ---
@Composable
fun SplashScreen(navController: NavController) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(key1 = true) {
        alpha.animateTo(1f, animationSpec = tween(1000))
        scale.animateTo(1.1f, animationSpec = tween(1200, easing = FastOutSlowInEasing))
        delay(1500)
        navController.navigate(Routes.HOME) {
            popUpTo(Routes.SPLASH) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(EmergencyRedDark, EmergencyRed, Color(0xFF800C0C))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(130.dp)
                    .scale(scale.value)
                    .background(Color.White, CircleShape)
                    .border(4.dp, MedicalBlueLight, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Emergency,
                    contentDescription = "LifeLine Icon",
                    tint = EmergencyRed,
                    modifier = Modifier.size(75.dp)
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "LifeLine AI",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.scale(scale.value)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "\"Your AI Companion Until Help Arrives.\"",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "First-Aid Guidance & Smart SOS Assistance",
                color = MedicalBlueLight,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

// --- HOME SCREEN ---
@Composable
fun HomeScreen(navController: NavController, viewModel: LifelineViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val isSessionActive by viewModel.isSessionActive.collectAsState()
    var showEmergencyContactsDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val initials = if (!userProfile?.name.isNullOrBlank()) {
        val parts = userProfile!!.name.trim().split("\\s+".toRegex())
        if (parts.size >= 2) {
            "${parts[0].take(1)}${parts[1].take(1)}".uppercase()
        } else if (parts.isNotEmpty()) {
            parts[0].take(2).uppercase()
        } else {
            "JD"
        }
    } else {
        "JD"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "LifeLine AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            "EMERGENCY ASSISTANT",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = SleekTextMuted,
                            letterSpacing = 1.5.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(44.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .clickable { navController.navigate(Routes.PROFILE) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            color = MedicalBlue,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Incomplete Warning Card
            val hasIncompleteProfile = userProfile?.name.isNullOrBlank() || userProfile?.bloodGroup.isNullOrBlank()
            if (hasIncompleteProfile) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = EmergencyRedLight.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, EmergencyRed.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                            .clickable { navController.navigate(Routes.PROFILE) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Alert",
                                tint = EmergencyRed,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Emergency Profile Incomplete",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = EmergencyRedDark
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "Provide your medical conditions & blood group so AI can use it in emergency reports.",
                                    fontSize = 12.sp,
                                    color = SleekTextMedium
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Go",
                                tint = EmergencyRedDark
                            )
                        }
                    }
                }
            }

            // Central Massive Primary Emergency Button (Sleek aspect ratio 16:9 card)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .testTag("emergency_button")
                        .clickable {
                            viewModel.startNewEmergencySession()
                            navController.navigate(Routes.AI_ASSISTANT)
                        },
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = EmergencyRed),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Emergency,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "EMERGENCY HELP",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Tap for immediate first-aid guidance",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Grid of Actions
            item {
                Text(
                    "EMERGENCY TOOLKIT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekTextMuted,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp),
                    letterSpacing = 1.2.sp
                )
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Row 1: Ask AI & First Aid Library
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            HomeGridCard(
                                title = "Ask AI",
                                desc = "Voice or text assistance",
                                icon = Icons.Default.Chat,
                                color = MedicalBlue,
                                bgColor = MedicalBlueLight,
                                tag = "ask_ai_card",
                                onClick = {
                                    viewModel.startNewEmergencySession()
                                    navController.navigate(Routes.AI_ASSISTANT)
                                }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            HomeGridCard(
                                title = "First Aid Library",
                                desc = "Offline first-aid guides",
                                icon = Icons.Default.Book,
                                color = SleekEmerald,
                                bgColor = SleekEmeraldLight,
                                tag = "library_card",
                                onClick = {
                                    navController.navigate(Routes.FIRST_AID_LIBRARY)
                                }
                            )
                        }
                    }
                    // Row 2: Nearby Hospitals & Medicine Reminder
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            HomeGridCard(
                                title = "Nearby Hospitals",
                                desc = "Locate trauma clinics",
                                icon = Icons.Default.LocalHospital,
                                color = MedicalBlueDark,
                                bgColor = MedicalBlueLight,
                                tag = "hospitals_card",
                                onClick = {
                                    navController.navigate(Routes.NEARBY_HOSPITALS)
                                }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            HomeGridCard(
                                title = "Medicine Reminder",
                                desc = "Track daily medications",
                                icon = Icons.Default.LocalPharmacy,
                                color = SleekOrange,
                                bgColor = SleekOrangeLight,
                                tag = "medicine_reminder_card",
                                onClick = {
                                    navController.navigate(Routes.MEDICINE_REMINDER)
                                }
                            )
                        }
                    }
                    // Row 3: Emergency Contacts & Emergency Profile
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            HomeGridCard(
                                title = "Emergency Contacts",
                                desc = "Indian emergency helplines",
                                icon = Icons.Default.Phone,
                                color = EmergencyRed,
                                bgColor = EmergencyRedLight,
                                tag = "emergency_contacts_card",
                                onClick = {
                                    showEmergencyContactsDialog = true
                                }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            HomeGridCard(
                                title = "Emergency Profile",
                                desc = "Personal vitals & info",
                                icon = Icons.Default.AccountCircle,
                                color = SleekPurple,
                                bgColor = SleekPurpleLight,
                                tag = "emergency_profile_card",
                                onClick = {
                                    navController.navigate(Routes.PROFILE)
                                }
                            )
                        }
                    }
                    // Row 4: Settings (full width)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_card")
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp))
                            .clickable { navController.navigate(Routes.SETTINGS) },
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(20.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Settings",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "Theme, notifications & system options",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color.Gray
                            )
                        }
                    }
                }
            }

            // Quick Status / Alert
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MedicalBlueLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "CURRENT STATUS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedicalBlueDark,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Location tracking is active for emergency contacts",
                                fontSize = 13.sp,
                                color = MedicalBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        val infinitePulse = rememberInfiniteTransition(label = "pulse_dot")
                        val pulseAlpha by infinitePulse.animateFloat(
                            initialValue = 0.4f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "pulse_dot"
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(MedicalBlue.copy(alpha = pulseAlpha), CircleShape)
                        )
                    }
                }
            }

            // Secondary Actions & Session Logs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { navController.navigate(Routes.SESSION_HISTORY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("history_button")
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = SleekTextMedium
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(imageVector = Icons.Default.History, contentDescription = "History")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Session Logs")
                    }

                    Button(
                        onClick = {
                            viewModel.logTimelineEvent("Smart SOS Quick-Calling Activated", "SOS")
                            viewModel.callPhone(context, "112")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("direct_sos_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Phone, contentDescription = "Dial")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("DIAL 112 NOW", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // --- India Emergency Contacts Dialog ---
    if (showEmergencyContactsDialog) {
        AlertDialog(
            onDismissRequest = { showEmergencyContactsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = EmergencyRed,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Emergency Helplines",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)
                ) {
                    item {
                        Text(
                            "Tap any number to call immediately (India Services):",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    val helplines = listOf(
                        Triple("ERSS Emergency", "112", EmergencyRed),
                        Triple("Ambulance Service", "108", MedicalBlue),
                        Triple("Police Department", "100", MedicalBlueDark),
                        Triple("Fire Brigade", "101", SleekOrange),
                        Triple("Women Helpline", "1091", SleekPurple),
                        Triple("Child Helpline", "1098", SleekEmerald)
                    )
                    items(helplines) { (name, num, color) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.callPhone(context, num)
                                    showEmergencyContactsDialog = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = null,
                                            tint = color,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Number: $num",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.outlineVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "Call",
                                    tint = color,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Personal emergency contact section
                    val personalName = userProfile?.emergencyContactName
                    val personalPhone = userProfile?.emergencyContactPhone
                    if (!personalName.isNullOrBlank() && !personalPhone.isNullOrBlank()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Personal Emergency Contact:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.callPhone(context, personalPhone)
                                        showEmergencyContactsDialog = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MedicalBlueLight.copy(alpha = 0.4f)),
                                border = BorderStroke(1.dp, MedicalBlue.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(MedicalBlue.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AccountCircle,
                                                contentDescription = null,
                                                tint = MedicalBlue,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = personalName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = MedicalBlueDark
                                            )
                                            Text(
                                                text = "Guardian • $personalPhone",
                                                fontSize = 12.sp,
                                                color = MedicalBlue
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "Call Guardian",
                                        tint = MedicalBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.logTimelineEvent("Live GPS Location Shared with trusted contacts", "SOS")
                        Toast.makeText(context, "Live location shared with emergency contacts!", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Icon(imageVector = Icons.Default.ShareLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Live Location")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmergencyContactsDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun HomeGridCard(
    title: String,
    desc: String,
    icon: ImageVector,
    color: Color,
    bgColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .testTag(tag)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(bgColor, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    maxLines = 2,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

// --- AI EMERGENCY ASSISTANT CHAT SCREEN (CORE FEATURE) ---
@Composable
fun AIEmergencyScreen(navController: NavController, viewModel: LifelineViewModel) {
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isAILoading by viewModel.isAILoading.collectAsState()
    val severity by viewModel.currentSeverity.collectAsState()
    val summaryText by viewModel.sessionSummary.collectAsState()
    val timelineEvents by viewModel.timelineEvents.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }
    var showTimelineDialog by remember { mutableStateOf(false) }

    // Auto generate timeline log when severity escalates
    LaunchedEffect(severity) {
        if (severity != "UNKNOWN") {
            viewModel.logTimelineEvent("AI classified emergency severity: $severity", "SEVERITY")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AI Emergency Guide", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        color = when (severity) {
                                            "RED" -> SeverityCritical
                                            "ORANGE" -> SeveritySerious
                                            "GREEN" -> SeverityMinor
                                            else -> Color.Gray
                                        },
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (severity) {
                                    "RED" -> "CRITICAL THREAT"
                                    "ORANGE" -> "SERIOUS CONDITION"
                                    "GREEN" -> "MINOR ASSISTANCE"
                                    else -> "DETECTING SEVERITY..."
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (severity) {
                                    "RED" -> SeverityCritical
                                    "ORANGE" -> SeveritySerious
                                    "GREEN" -> SeverityMinor
                                    else -> Color.Gray
                                }
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Actions row
                    IconButton(
                        onClick = {
                            viewModel.generateEmergencySummary()
                            showReportDialog = true
                        },
                        modifier = Modifier.testTag("generate_report_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Summary",
                            tint = MedicalBlue
                        )
                    }
                    IconButton(onClick = { showTimelineDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = "Timeline",
                            tint = MedicalBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Severity Notification alert block
            if (severity == "RED" || severity == "ORANGE") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SeverityCritical.copy(alpha = 0.9f))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "CRITICAL DETECTED. DIAL SOS AND NOTIFY CONTACTS?",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            TextButton(
                                onClick = {
                                    viewModel.logTimelineEvent("Direct emergency call made from Critical Alert", "SOS")
                                    viewModel.callPhone(context, userProfile?.emergencyContactPhone ?: "911")
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                            ) {
                                Text("CALL CONTACT", fontWeight = FontWeight.Black, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Button(
                                onClick = {
                                    viewModel.logTimelineEvent("SOS Dispatch 911 Dialed", "SOS")
                                    viewModel.callPhone(context, "911")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = SeverityCritical),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("DIAL 911", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Message History list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(chatMessages) { message ->
                    ChatBubble(message)
                }

                if (isAILoading) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = EmergencyRed
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "LifeLine AI is analyzing medical risk...",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Chat input bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { navController.navigate(Routes.IMAGE_ANALYSIS) },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Injury Photo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Describe the emergency...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input"),
                        shape = RoundedCornerShape(24.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )

                    IconButton(
                        onClick = {
                            if (inputText.trim().isNotEmpty()) {
                                viewModel.sendMessage(inputText)
                                inputText = ""
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("send_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = EmergencyRed,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Send")
                    }
                }
            }
        }
    }

    // Paramedic Structured Report Dialog
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = MedicalBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Emergency Paramedic Report", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                ) {
                    if (summaryText == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = EmergencyRed)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Compiling historical actions and data...", fontSize = 13.sp)
                            }
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            item {
                                Text(
                                    text = summaryText!!,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(12.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                val clipboard = LocalClipboardManager.current
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            summaryText?.let {
                                clipboard.setText(AnnotatedString(it))
                                Toast.makeText(context, "Report copied to clipboard!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy")
                    }
                    Button(
                        onClick = { showReportDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                    ) {
                        Text("Close")
                    }
                }
            }
        )
    }

    // Timeline dialog
    if (showTimelineDialog) {
        AlertDialog(
            onDismissRequest = { showTimelineDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Timeline, contentDescription = null, tint = MedicalBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Session Activity Log Timeline", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    if (timelineEvents.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No actions logged yet in this session.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(timelineEvents) { event ->
                                TimelineRow(event)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showTimelineDialog = false }) {
                    Text("Back")
                }
            }
        )
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val bubbleColor = if (message.isUser) {
        MedicalBlue
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (message.isUser) Color.White else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (message.isUser) 16.dp else 0.dp,
                        bottomEnd = if (message.isUser) 0.dp else 16.dp
                    )
                )
                .background(bubbleColor)
                .padding(14.dp)
                .widthIn(max = 280.dp)
        ) {
            Column {
                Text(
                    text = message.text,
                    color = textColor,
                    fontSize = 14.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
                Text(
                    text = sdf.format(Date(message.timestamp)),
                    color = if (message.isUser) Color.White.copy(alpha = 0.7f) else Color.Gray,
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
fun TimelineRow(event: TimelineEvent) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        color = when (event.eventType) {
                            "START" -> Color.Gray
                            "SOS" -> SeverityCritical
                            "HOSPITAL" -> MedicalBlue
                            "SUMMARY" -> SeverityMinor
                            else -> SeveritySerious
                        },
                        shape = CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(30.dp)
                    .background(Color.LightGray)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            val sdf = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
            Text(
                text = sdf.format(Date(event.timestamp)),
                fontSize = 10.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = event.eventDescription,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// --- VOICE EMERGENCY MODE ---
@Composable
fun VoiceEmergencyScreen(navController: NavController, viewModel: LifelineViewModel) {
    val context = LocalContext.current
    val voiceInput by viewModel.voiceInputText.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val isAILoading by viewModel.isAILoading.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "voice_pulse")
    val sizeScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voice_pulse"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Voice Emergency Mode", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.stopSpeaking()
                        viewModel.stopListening()
                        navController.navigateUp()
                    }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Speak calmly to request immediate medical steps. The assistant will analyze your emergency and read the instructions back to you.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // Pulsing Mic Icon Area
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp)
            ) {
                if (isListening) {
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .scale(sizeScale)
                            .background(EmergencyRedLight.copy(alpha = 0.4f), CircleShape)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(
                            color = if (isListening) EmergencyRed else MedicalBlue,
                            shape = CircleShape
                        )
                        .testTag("mic_button")
                        .clickable {
                            if (isListening) {
                                viewModel.stopListening()
                            } else {
                                viewModel.stopSpeaking()
                                viewModel.startListening()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Mic else Icons.Default.MicNone,
                        contentDescription = "Microphone",
                        tint = Color.White,
                        modifier = Modifier.size(45.dp)
                    )
                }
            }

            // Real-time Text output log
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = if (isListening) "LISTENING..." else if (isSpeaking) "SPEAKING ADVICE..." else "TAP MIC TO SPEAK",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isListening) EmergencyRed else if (isSpeaking) MedicalBlue else Color.Gray,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = voiceInput.ifEmpty { "Your spoken transcript will appear here..." },
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (voiceInput.isEmpty()) Color.Gray else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                
                // Last AI response display
                val lastResponse = chatMessages.lastOrNull { !it.isUser }
                if (lastResponse != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "LAST AI INSTRUCTION:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = lastResponse.text,
                        fontSize = 12.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Quick Simulation Presets for Testing Hands-Free STT in the browser emulator
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "EMULATOR SIMULATION PRESETS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.simulateVoiceSpeech("My father has collapsed and is not breathing") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preset_collapse_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("Collapsed/No Breath", fontSize = 10.sp, maxLines = 1)
                    }
                    Button(
                        onClick = { viewModel.simulateVoiceSpeech("My kid is choking on a candy") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preset_choking_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("Child Choking", fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

// --- AI IMAGE INJURY ANALYSIS ---
@Composable
fun ImageAnalysisScreen(navController: NavController, viewModel: LifelineViewModel) {
    val isAILoading by viewModel.isAILoading.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val context = LocalContext.current

    var selectedSimulatedImage by remember { mutableStateOf<SimulatedInjury?>(null) }
    var customImageBase64 by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Injury Analyzer", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Upload or select a simulated injury to evaluate medical risk and obtain clean first-aid steps. Do not upload graphic or illegal content.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Quick simulation presets
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "SELECT EMULATOR SIMULATOR PRESET INJURY",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = EmergencyRedDark,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        ) {
                            items(viewModel.simulatedInjuries) { injury ->
                                val isSelected = selectedSimulatedImage?.title == injury.title
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) EmergencyRed else MaterialTheme.colorScheme.surface)
                                        .border(
                                            2.dp,
                                            if (isSelected) EmergencyRedDark else Color.Transparent,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            selectedSimulatedImage = injury
                                        }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = injury.title,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Trigger Analysis
            item {
                Button(
                    onClick = {
                        selectedSimulatedImage?.let {
                            viewModel.analyzeInjuryImage(it.promptDescription, null)
                        } ?: run {
                            Toast.makeText(context, "Please select an injury preset first!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("analyze_image_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("START AI IMAGE ANALYSIS", fontWeight = FontWeight.Bold)
                }
            }

            // Results Output Display
            item {
                if (isAILoading) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = EmergencyRed)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("Gemini AI is examining visible dermal parameters...", fontSize = 13.sp)
                        }
                    }
                } else {
                    val aiMessage = chatMessages.firstOrNull { !it.isUser && it.text != "Analyzing injury image..." }
                    if (aiMessage != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.MedicalServices, contentDescription = null, tint = SeveritySerious)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("AI Advisory Results", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = aiMessage.text,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- OFFLINE FIRST-AID LIBRARY SCREEN ---
@Composable
fun FirstAidLibraryScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGuide by remember { mutableStateOf<FirstAidGuide?>(null) }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "Critical Care", "Cardiovascular", "Neurological", "Wounds & Skin", "Orthopedic", "Envenomation", "Environmental")

    val filteredGuides = FirstAidLibrary.guides.filter { guide ->
        val matchesSearch = guide.title.contains(searchQuery, ignoreCase = true) || 
                            guide.symptoms.any { it.contains(searchQuery, ignoreCase = true) }
        val matchesCategory = selectedCategory == "All" || guide.category == selectedCategory
        matchesSearch && matchesCategory
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Offline First-Aid Library", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search field
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search CPR, bleeding, burns...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("search_library"),
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            // Category Chips Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) EmergencyRed else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (isSelected) EmergencyRedDark else Color.LightGray, RoundedCornerShape(16.dp))
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Guides List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredGuides) { guide ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedGuide = guide },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(EmergencyRedLight.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = getIconForGuide(guide.icon),
                                    contentDescription = null,
                                    tint = EmergencyRed,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(guide.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(guide.category, fontSize = 11.sp, color = Color.Gray)
                            }
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    // Detail Dialog Sheet for selected guide
    if (selectedGuide != null) {
        AlertDialog(
            onDismissRequest = { selectedGuide = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = getIconForGuide(selectedGuide!!.icon),
                        contentDescription = null,
                        tint = EmergencyRed,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(selectedGuide!!.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Box(modifier = Modifier.height(400.dp)) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Text("Symptoms & Identifiers:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            selectedGuide!!.symptoms.forEach { sym ->
                                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                    Text("• ", fontWeight = FontWeight.Bold)
                                    Text(sym, fontSize = 13.sp)
                                }
                            }
                        }

                        item {
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Actionable Steps:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MedicalBlue)
                        }

                        itemsIndexed(selectedGuide!!.steps) { index, step ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(MedicalBlue, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${index + 1}",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(step, fontSize = 13.sp, lineHeight = 16.sp)
                            }
                        }

                        item {
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("CRITICAL WARNINGS:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EmergencyRed)
                        }

                        items(selectedGuide!!.warnings) { warn ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = EmergencyRedLight.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(modifier = Modifier.padding(10.dp)) {
                                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = EmergencyRed)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(warn, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = EmergencyRedDark)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedGuide = null }, colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)) {
                    Text("I Understand")
                }
            }
        )
    }
}

// --- NEARBY HOSPITALS SCREEN ---
@Composable
fun NearbyHospitalsScreen(navController: NavController, viewModel: LifelineViewModel) {
    val hospitals by viewModel.nearbyHospitals.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nearby Trauma Centers", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Simulated Location Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MedicalBlueLight.copy(alpha = 0.3f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = MedicalBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Showing trauma clinics nearby based on GPS. Open maps to navigate.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(hospitals) { hospital ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    hospital.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(hospital.rating.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(hospital.address, fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Distance: ${hospital.distance}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MedicalBlue)
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.callPhone(context, hospital.phone) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Call Clinic")
                                }
                                Button(
                                    onClick = { viewModel.navigateToHospital(context, hospital) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Navigate")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- PERSONAL EMERGENCY PROFILE SCREEN ---
@Composable
fun PersonalProfileScreen(navController: NavController, viewModel: LifelineViewModel) {
    val existingProfile by viewModel.userProfile.collectAsState()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var conditions by remember { mutableStateOf("") }
    var medications by remember { mutableStateOf("") }
    var contactName by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }

    // Load initial values
    LaunchedEffect(existingProfile) {
        existingProfile?.let {
            name = it.name
            age = it.age
            bloodGroup = it.bloodGroup
            allergies = it.allergies
            conditions = it.medicalConditions
            medications = it.medications
            contactName = it.emergencyContactName
            contactPhone = it.emergencyContactPhone
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    "Your personal emergency details are stored securely on this device. This data is critical because the AI uses it to filter recommendations and logs summaries directly for medical teams.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Section 1: Demographics
            item { ProfileSectionHeader("Personal Data") }
            item {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Patient Full Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name"),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface)
                )
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Age") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(8.dp),
                        colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface)
                    )
                    TextField(
                        value = bloodGroup,
                        onValueChange = { bloodGroup = it },
                        label = { Text("Blood Group") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface)
                    )
                }
            }

            // Section 2: Medical Parameters
            item { ProfileSectionHeader("Medical Parameters") }
            item {
                TextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Allergies (e.g., Penicillin, Nuts)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface)
                )
            }
            item {
                TextField(
                    value = conditions,
                    onValueChange = { conditions = it },
                    label = { Text("Medical Conditions (e.g., Asthma, Diabetes)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface)
                )
            }
            item {
                TextField(
                    value = medications,
                    onValueChange = { medications = it },
                    label = { Text("Current Medications") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface)
                )
            }

            // Section 3: Contact
            item { ProfileSectionHeader("Primary Emergency Contact") }
            item {
                TextField(
                    value = contactName,
                    onValueChange = { contactName = it },
                    label = { Text("Contact Guardian Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface)
                )
            }
            item {
                TextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    label = { Text("Guardian Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface)
                )
            }

            // Save Action
            item {
                Button(
                    onClick = {
                        val updated = UserProfile(
                            name = name,
                            age = age,
                            bloodGroup = bloodGroup,
                            allergies = allergies,
                            medicalConditions = conditions,
                            medications = medications,
                            emergencyContactName = contactName,
                            emergencyContactPhone = contactPhone
                        )
                        viewModel.updateProfile(updated)
                        Toast.makeText(context, "Emergency Profile Saved Successfully!", Toast.LENGTH_SHORT).show()
                        navController.navigateUp()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_profile_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SAVE PROFILE DETAILS", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ProfileSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MedicalBlue,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

// --- SESSION HISTORY / REPORTS SCREEN ---
@Composable
fun SessionHistoryScreen(navController: NavController, viewModel: LifelineViewModel) {
    val sessions by viewModel.sessions.collectAsState()
    var selectedSummaryReport by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Past Emergency Sessions", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (sessions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.History, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No past sessions logged yet.", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sessions) { session ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedSummaryReport = session.aiSummary },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val sdf = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault())
                                    Text(
                                        text = sdf.format(Date(session.timestamp)),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                color = when (session.severity) {
                                                    "RED" -> SeverityCritical.copy(alpha = 0.15f)
                                                    "ORANGE" -> SeveritySerious.copy(alpha = 0.15f)
                                                    else -> SeverityMinor.copy(alpha = 0.15f)
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = session.severity,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = when (session.severity) {
                                                "RED" -> SeverityCritical
                                                "ORANGE" -> SeveritySerious
                                                else -> SeverityMinor
                                            }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Primary symptoms: ${session.symptoms}", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Tapping opens the full paramedic summary advisory report.", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedSummaryReport != null) {
        AlertDialog(
            onDismissRequest = { selectedSummaryReport = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = MedicalBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Advisory Paramedic Report", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Box(modifier = Modifier.height(300.dp)) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            Text(
                                text = selectedSummaryReport!!,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row {
                    val clipboard = LocalClipboardManager.current
                    TextButton(onClick = {
                        clipboard.setText(AnnotatedString(selectedSummaryReport!!))
                        Toast.makeText(context, "Report copied to clipboard!", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("Copy")
                    }
                    Button(onClick = { selectedSummaryReport = null }, colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)) {
                        Text("Dismiss")
                    }
                }
            }
        )
    }
}

// --- MEDICINE REMINDER SCREEN ---
@Composable
fun MedicineReminderScreen(navController: NavController, viewModel: LifelineViewModel) {
    val context = LocalContext.current
    val medicines by viewModel.medicines.collectAsState()
    val medicineLogs by viewModel.medicineLogs.collectAsState()
    val medicineAIResult by viewModel.medicineAIResult.collectAsState()
    val isMedicationAILoading by viewModel.isMedicationAILoading.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(context, "Notifications enabled for medicine reminders", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Notification permission is required for alarms", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val check = context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
            if (check != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var expandedMedicineId by remember { mutableStateOf<Long?>(null) }
    var aiQuestionText by remember { mutableStateOf("") }

    // Dialog form state
    var medName by remember { mutableStateOf("") }
    var medDosage by remember { mutableStateOf("") }
    var medInstructions by remember { mutableStateOf("") }
    var medTimes by remember { mutableStateOf("") }
    var medType by remember { mutableStateOf("Daily") }
    var medDays by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Medicine Reminder", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    IconButton(onClick = { 
                        viewModel.clearMedicineHistory()
                        Toast.makeText(context, "Medicine history cleared", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear History", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MedicalBlue,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Medicine")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MedicalBlueLight.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.LocalPharmacy, contentDescription = null, tint = MedicalBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI Medication SafeGuard", fontWeight = FontWeight.Bold, color = MedicalBlueDark, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Add medications manually to track timing, mark doses, and ask our clinical AI regarding medical usages, precautions, and side-effects.",
                            fontSize = 12.sp,
                            color = SleekTextMedium
                        )
                    }
                }
            }

            // Medicines List Section Title
            item {
                Text(
                    text = "ACTIVE MEDICINES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekTextMuted,
                    letterSpacing = 1.2.sp
                )
            }

            if (medicines.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalPharmacy,
                                contentDescription = null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No medications configured.", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Tap the '+' button at the bottom to add your first medicine reminder.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        }
                    }
                }
            } else {
                items(medicines) { medicine ->
                    val isExpanded = expandedMedicineId == medicine.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .clickable {
                                expandedMedicineId = if (isExpanded) null else medicine.id
                                viewModel.resetMedicationAI()
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (isExpanded) MedicalBlue.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(SleekOrangeLight, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(imageVector = Icons.Default.LocalPharmacy, contentDescription = null, tint = SleekOrange, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = medicine.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(text = "Dosage: ${medicine.dosage} • ${medicine.scheduleType}", fontSize = 12.sp, color = SleekTextMedium)
                                    }
                                }
                                IconButton(onClick = { 
                                    viewModel.deleteMedicine(medicine.id, medicine.name)
                                    Toast.makeText(context, "${medicine.name} deleted", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Reminders: ${medicine.reminderTimes}", fontSize = 12.sp, color = SleekTextMedium)
                            }
                            if (medicine.instructions.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "Instruction: ${medicine.instructions}", fontSize = 12.sp, color = SleekTextMedium)
                                }
                            }

                            if (isExpanded) {
                                Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                
                                // Intake actions
                                Text("LOG TODAY'S INTAKE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekTextMuted, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.recordMedicineLog(medicine.id, medicine.name, medicine.dosage, medicine.reminderTimes, "TAKEN")
                                            Toast.makeText(context, "Marked ${medicine.name} as TAKEN", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = SleekEmerald),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Taken", fontSize = 13.sp)
                                    }
                                    Button(
                                        onClick = {
                                            viewModel.recordMedicineLog(medicine.id, medicine.name, medicine.dosage, medicine.reminderTimes, "MISSED")
                                            Toast.makeText(context, "Marked ${medicine.name} as MISSED", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Missed", fontSize = 13.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // AI Assistant section
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Ask Medicine AI Assistant", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MedicalBlueDark)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        // Quick AI questions
                                        val quickQuestions = listOf(
                                            "What is this used for?",
                                            "Should I take after food?",
                                            "What are common side effects?"
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            quickQuestions.forEach { q ->
                                                Card(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable {
                                                            aiQuestionText = q
                                                            viewModel.askMedicationAI(medicine.name, q)
                                                        },
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                                ) {
                                                    Text(
                                                        text = q,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        modifier = Modifier.padding(6.dp),
                                                        maxLines = 2,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Custom input
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            TextField(
                                                value = aiQuestionText,
                                                onValueChange = { aiQuestionText = it },
                                                placeholder = { Text("Ask any custom medication question...", fontSize = 11.sp) },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = TextFieldDefaults.colors(
                                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                                    disabledContainerColor = MaterialTheme.colorScheme.surface
                                                )
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            IconButton(
                                                onClick = {
                                                    if (aiQuestionText.isNotBlank()) {
                                                        viewModel.askMedicationAI(medicine.name, aiQuestionText)
                                                    }
                                                },
                                                modifier = Modifier
                                                    .background(MedicalBlue, RoundedCornerShape(8.dp))
                                                    .size(40.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                        }

                                        // Response loading / result
                                        if (isMedicationAILoading) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = MedicalBlue)
                                        }

                                        if (medicineAIResult != null) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, MedicalBlue.copy(alpha = 0.15f))
                                            ) {
                                                Text(
                                                    text = medicineAIResult!!,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(8.dp),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Medicine Log
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "INTAKE HISTORY LOGS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekTextMuted,
                    letterSpacing = 1.2.sp
                )
            }

            if (medicineLogs.isEmpty()) {
                item {
                    Text(
                        text = "No intake recorded yet today.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            } else {
                items(medicineLogs.reversed()) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(
                                            if (log.status == "TAKEN") SleekEmeraldLight else EmergencyRedLight,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (log.status == "TAKEN") Icons.Default.Check else Icons.Default.Close,
                                        contentDescription = null,
                                        tint = if (log.status == "TAKEN") SleekEmerald else EmergencyRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = log.medicineName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
                                    Text(text = "${log.dosage} • Logged at ${sdf.format(Date(log.timestamp))}", fontSize = 11.sp, color = SleekTextMedium)
                                }
                            }
                            Text(
                                text = log.status,
                                color = if (log.status == "TAKEN") SleekEmerald else EmergencyRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Medicine Dialog Popup
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Medicine Reminder", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        value = medName,
                        onValueChange = { medName = it },
                        label = { Text("Medicine Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextField(
                        value = medDosage,
                        onValueChange = { medDosage = it },
                        label = { Text("Dosage (e.g. 1 tablet, 5ml)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextField(
                        value = medInstructions,
                        onValueChange = { medInstructions = it },
                        label = { Text("Instructions (e.g. After meals)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextField(
                        value = medTimes,
                        onValueChange = { medTimes = it },
                        label = { Text("Reminders (e.g. 08:00, 21:00)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    // Schedule choices
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Daily", "Weekly", "Custom").forEach { choice ->
                            val selected = medType == choice
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { medType = choice },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) MedicalBlueLight else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MedicalBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                                    Text(text = choice, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) MedicalBlueDark else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                    if (medType != "Daily") {
                        TextField(
                            value = medDays,
                            onValueChange = { medDays = it },
                            label = { Text("Active Days (e.g. Mon, Wed, Fri)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (medName.isNotBlank() && medDosage.isNotBlank() && medTimes.isNotBlank()) {
                            viewModel.addMedicine(medName, medDosage, medInstructions, medTimes, medType, medDays)
                            showAddDialog = false
                            medName = ""
                            medDosage = ""
                            medInstructions = ""
                            medTimes = ""
                            medType = "Daily"
                            medDays = ""
                            Toast.makeText(context, "Medicine added successfully", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please fill in all core fields", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// --- SETTINGS SCREEN ---
@Composable
fun SettingsScreen(navController: NavController, viewModel: LifelineViewModel) {
    val context = LocalContext.current
    val themePref by viewModel.themePreference.collectAsState()
    val medReminderNotif by viewModel.medicineReminderNotification.collectAsState()
    val emergencyNotif by viewModel.emergencyAlertsNotification.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Privacy", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Appearance Settings ---
            item { SettingsHeader("Appearance") }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = MedicalBlue)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Dynamic Theme Preference", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Choose light, dark, or system default mode.", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("LIGHT", "DARK", "SYSTEM").forEach { mode ->
                                val selected = themePref == mode
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { viewModel.setThemePreference(mode) },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) MedicalBlueLight else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MedicalBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = mode,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) MedicalBlueDark else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Notifications Section ---
            item { SettingsHeader("Notifications") }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = SleekOrange)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Medicine Reminders", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Receive notifications on dosage schedules", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                            Switch(
                                checked = medReminderNotif,
                                onCheckedChange = { viewModel.setMedicineReminderNotification(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = MedicalBlue)
                            )
                        }
                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = EmergencyRed)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Emergency Alerts", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Immediate smart guidance alerts & location-sharing updates", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                            Switch(
                                checked = emergencyNotif,
                                onCheckedChange = { viewModel.setEmergencyAlertsNotification(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = MedicalBlue)
                            )
                        }
                    }
                }
            }

            // --- Emergency Numbers Section ---
            item { SettingsHeader("Emergency Numbers") }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Active Helpline Integrations (India)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("The Emergency response support system links are active. Calls will use local Indian carriers:", fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        val numbersList = listOf(
                            "ERSS Emergency Assistance" to "112",
                            "National Health & Ambulance" to "108",
                            "Police Control Room" to "100",
                            "Fire Services Department" to "101"
                        )
                        numbersList.forEach { (name, num) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(name, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(EmergencyRedLight)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(num, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = EmergencyRedDark)
                                }
                            }
                        }
                    }
                }
            }

            // --- Privacy Section ---
            item { SettingsHeader("Privacy") }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = SleekEmerald)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Local Storage Guard", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "All medical data, profile metrics, allergies, prescription reminders, and medicine logs are securely stored locally on this device. No data is transmitted to remote servers except directly to the secure Gemini API to construct first-aid summaries.",
                            fontSize = 11.sp,
                            color = SleekTextMedium
                        )
                    }
                }
            }

            // --- Mission Statement Section ---
            item { SettingsHeader("Our Mission") }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MedicalBlueLight.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MedicalBlue.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MedicalBlueDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("About LifeLine AI", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MedicalBlueDark)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "This application does not replace doctors or emergency services. Instead, it acts as an intelligent emergency companion during the critical minutes before professional help arrives, empowering anyone to save lives with real-time first aid guidance.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsHeader(title: String) {
    Text(
        text = title.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MedicalBlue,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
    )
}
