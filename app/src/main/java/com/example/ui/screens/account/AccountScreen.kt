package com.example.ui.screens.account

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.PartnerEntity
import com.example.data.entity.TractorEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.PartnerAvatarImage
import com.example.ui.components.openDialer
import com.example.ui.components.openWhatsApp
import com.example.ui.screens.entry.FIXED_WORK_TYPES
import com.example.ui.theme.*
import com.example.ui.util.Localization
import com.example.ui.viewmodel.AccountSubPage

@Composable
fun AccountScreen(
    currentSubPage: AccountSubPage,
    onSubPageSelected: (AccountSubPage) -> Unit,
    settings: AppSettingsEntity,
    partners: List<PartnerEntity>,
    tractors: List<TractorEntity>,
    isSyncing: Boolean,
    onTriggerSync: () -> Unit,
    onAddTractor: (TractorEntity) -> Unit,
    onUpdateTractor: (TractorEntity) -> Unit,
    onDeleteTractor: (TractorEntity) -> Unit,
    onAddPartner: (PartnerEntity) -> Unit,
    onUpdatePartner: (PartnerEntity) -> Unit,
    onDeletePartner: (PartnerEntity) -> Unit,
    onUpdateSettings: (AppSettingsEntity) -> Unit,
    onLogout: () -> Unit
) {
    val isTamil = settings.language.equals("TA", ignoreCase = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
    ) {
        when (currentSubPage) {
            AccountSubPage.MAIN -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Custom Header Bar
                    Surface(
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth().shadow(1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE2EFE0)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isTamil) "அமைப்புகள்" else "Account & Fleet",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }

                    AccountMainDashboard(
                        settings = settings,
                        partners = partners,
                        tractors = tractors,
                        onNavigate = onSubPageSelected,
                        onTriggerSync = onTriggerSync,
                        onUpdateSettings = onUpdateSettings,
                        onLogout = onLogout
                    )
                }
            }
            AccountSubPage.MANAGE_TRACTORS -> {
                ManageTractorsPage(
                    settings = settings,
                    tractors = tractors,
                    onAddTractor = onAddTractor,
                    onUpdateTractor = onUpdateTractor,
                    onDeleteTractor = onDeleteTractor,
                    onBack = { onSubPageSelected(AccountSubPage.MAIN) }
                )
            }
            AccountSubPage.MANAGE_PARTNERS -> {
                ManagePartnersPage(
                    settings = settings,
                    partners = partners,
                    activePartnerName = settings.activePartnerName,
                    onAddPartner = onAddPartner,
                    onUpdatePartner = onUpdatePartner,
                    onDeletePartner = onDeletePartner,
                    onSwitchActivePartner = { partner ->
                        onUpdateSettings(
                            settings.copy(
                                activePartnerName = partner.name,
                                activePartnerPhone = partner.phone,
                                profilePhotoUri = partner.photoUri.ifBlank { settings.profilePhotoUri }
                            )
                        )
                    },
                    onBack = { onSubPageSelected(AccountSubPage.MAIN) }
                )
            }
            AccountSubPage.SETTINGS -> {
                BusinessSettingsPage(
                    settings = settings,
                    onUpdateSettings = onUpdateSettings,
                    onBack = { onSubPageSelected(AccountSubPage.MAIN) }
                )
            }
            else -> {}
        }
    }
}

@Composable
fun AccountMainDashboard(
    settings: AppSettingsEntity,
    partners: List<PartnerEntity>,
    tractors: List<TractorEntity>,
    onNavigate: (AccountSubPage) -> Unit,
    onTriggerSync: () -> Unit,
    onUpdateSettings: (AppSettingsEntity) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    val isTamil = settings.language.equals("TA", ignoreCase = true)
    var pendingPickedUri by remember { mutableStateOf<Uri?>(null) }
    var showCropChoiceDialog by remember { mutableStateOf(false) }

    // Launched after crop intent returns — saves the cropped URI
    val cropResultLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val croppedUri = result.data?.data ?: pendingPickedUri
        if (croppedUri != null) {
            onUpdateSettings(settings.copy(profilePhotoUri = croppedUri.toString()))
        }
        pendingPickedUri = null
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pendingPickedUri = uri
            showCropChoiceDialog = true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Info Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.BottomEnd,
                        modifier = Modifier.clickable { photoPickerLauncher.launch("image/*") }
                    ) {
                        PartnerAvatarImage(
                            photoUri = settings.profilePhotoUri,
                            name = settings.activePartnerName,
                            size = 56.dp,
                            avatarColorHex = "#1E4D2B"
                        )
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E4D2B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = settings.activePartnerName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Text(text = settings.activePartnerPhone, fontSize = 12.sp, color = Color.Gray)
                        Text(text = settings.businessName, fontSize = 11.sp, color = Color.Gray)
                    }

                    OutlinedButton(
                        onClick = { photoPickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(if (isTamil) "புகைப்படம்" else "Edit Photo", fontSize = 11.sp, color = Color(0xFF1E4D2B), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Prefs (Currency, Language)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(if (isTamil) "செயலி விருப்பங்கள்" else "App Preferences", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                    // Currency Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                            Text("Currency", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("₹", "$", "€").forEach { cur ->
                                val isSelected = settings.currency == cur
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) Color(0xFF1E4D2B) else Color(0xFFEEEEEE),
                                    modifier = Modifier.clickable { onUpdateSettings(settings.copy(currency = cur)) }
                                ) {
                                    Text(
                                        text = cur,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color.Black,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFEEEEEE))

                    // Language Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                            Text("Language", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(Pair("EN", "English"), Pair("TA", "தமிழ்")).forEach { pair ->
                                val isSelected = settings.language.equals(pair.first, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) Color(0xFF1E4D2B) else Color(0xFFEEEEEE),
                                    modifier = Modifier.clickable { onUpdateSettings(settings.copy(language = pair.first)) }
                                ) {
                                    Text(
                                        text = pair.second,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color.Black,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Navigation cards
        item {
            AccountCleanMenuCard(
                title = if (isTamil) "டிராக்டர்கள் மேலாண்மை" else "Manage Fleet Tractors",
                badgeText = "${tractors.size} Fleet",
                icon = Icons.Default.Agriculture,
                onClick = { onNavigate(AccountSubPage.MANAGE_TRACTORS) }
            )
        }

        item {
            AccountCleanMenuCard(
                title = if (isTamil) "கூட்டாளிகள் மேலாண்மை" else "Manage Partners",
                badgeText = "${partners.size} Members",
                icon = Icons.Default.People,
                onClick = { onNavigate(AccountSubPage.MANAGE_PARTNERS) }
            )
        }

        item {
            AccountCleanMenuCard(
                title = if (isTamil) "அமைப்புகள்" else "Business Preferences",
                badgeText = "${settings.currency}${settings.defaultHourlyRate.toInt()}/hr",
                icon = Icons.Default.Settings,
                onClick = { onNavigate(AccountSubPage.SETTINGS) }
            )
        }

        // Cloud sync Status card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
                            Text("Cloud Share Synchronizer", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Active", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }

                    Button(
                        onClick = onTriggerSync,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4D2B)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().height(40.dp)
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isTamil) "ஒத்திசைக்கவும்" else "Sync Cloud Data Now", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Support Contact
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.HeadsetMic, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(22.dp))
                        Column {
                            Text("AIDHUNT Trac Support", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Helpline: 8778285956", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { openDialer(context, "8778285956") },
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(Color(0xFFEEEEEE))
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = { openWhatsApp(context, "8778285956", "Hello Support!") },
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(Color(0xFFE2EFE0))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Logout
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { showLogoutDialog = true },
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCDD2))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.Red, modifier = Modifier.size(20.dp))
                    Text("Logout from Account", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Red)
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log Out?") },
            text = { Text("You will need verification OTP to log back in.") },
            confirmButton = {
                Button(onClick = { showLogoutDialog = false; onLogout() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Crop choice dialog — shown after a photo is picked
    if (showCropChoiceDialog && pendingPickedUri != null) {
        AlertDialog(
            onDismissRequest = { showCropChoiceDialog = false; pendingPickedUri = null },
            icon = {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE2EFE0)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(24.dp))
                }
            },
            title = {
                Text(
                    if (isTamil) "புகைப்படம் சேர்" else "Profile Photo",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    if (isTamil) "புகைப்படத்தை நேரடியாக பயன்படுத்தவா அல்லது வெட்டி சேமிக்கவா?"
                    else "Would you like to use this photo as is, or crop it first?",
                    fontSize = 13.sp, color = Color.Gray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Launch Android built-in crop
                        val uri = pendingPickedUri!!
                        val cropIntent = Intent("com.android.camera.action.CROP").apply {
                            setDataAndType(uri, "image/*")
                            putExtra("crop", "true")
                            putExtra("aspectX", 1)
                            putExtra("aspectY", 1)
                            putExtra("outputX", 512)
                            putExtra("outputY", 512)
                            putExtra("return-data", false)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        try {
                            cropResultLauncher.launch(cropIntent)
                        } catch (e: Exception) {
                            // Crop not supported — just use as-is
                            onUpdateSettings(settings.copy(profilePhotoUri = uri.toString()))
                            Toast.makeText(context, "Crop not supported on this device, photo saved as-is", Toast.LENGTH_SHORT).show()
                            pendingPickedUri = null
                        }
                        showCropChoiceDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4D2B)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Crop, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isTamil) "வெட்டி சேமி" else "Crop & Save", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        onUpdateSettings(settings.copy(profilePhotoUri = pendingPickedUri.toString()))
                        pendingPickedUri = null
                        showCropChoiceDialog = false
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (isTamil) "நேரடியாக பயன்படுத்து" else "Use As Is")
                }
            }
        )
    }
}

@Composable
fun AccountCleanMenuCard(
    title: String,
    badgeText: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFE2EFE0)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                }
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (badgeText.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE2EFE0)) {
                        Text(text = badgeText, fontSize = 10.sp, color = Color(0xFF1E4D2B), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
            }
        }
    }
}

// Subpage: Manage Tractors
@Composable
fun ManageTractorsPage(
    settings: AppSettingsEntity,
    tractors: List<TractorEntity>,
    onAddTractor: (TractorEntity) -> Unit,
    onUpdateTractor: (TractorEntity) -> Unit,
    onDeleteTractor: (TractorEntity) -> Unit,
    onBack: () -> Unit
) {
    val isTamil = settings.language.equals("TA", ignoreCase = true)
    var isAddingTractor by remember { mutableStateOf(false) }
    var tractorToEdit by remember { mutableStateOf<TractorEntity?>(null) }
    var tractorToDelete by remember { mutableStateOf<TractorEntity?>(null) }

    if (isAddingTractor || tractorToEdit != null) {
        val editing = tractorToEdit
        Dialog(onDismissRequest = { isAddingTractor = false; tractorToEdit = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            var label by remember { mutableStateOf(editing?.label ?: "") }
            var chassisNo by remember { mutableStateOf(editing?.chassisNo ?: "") }
            var operatorName by remember { mutableStateOf(editing?.operatorName ?: "") }

            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF5F5F5)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Surface(color = Color(0xFF1E4D2B), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { isAddingTractor = false; tractorToEdit = null }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                                }
                                Text("Tractor Details", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }

                            Row(
                                modifier = Modifier.clickable {
                                    if (label.isNotBlank() && chassisNo.isNotBlank()) {
                                        val tractor = TractorEntity(
                                            id = editing?.id ?: 0L,
                                            label = label,
                                            chassisNo = chassisNo,
                                            modelYear = editing?.modelYear ?: "2024",
                                            operatorName = operatorName,
                                            isActive = true
                                        )
                                        if (editing == null) onAddTractor(tractor) else onUpdateTractor(tractor)
                                        isAddingTractor = false
                                        tractorToEdit = null
                                    }
                                },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Label
                        Card(
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Agriculture, contentDescription = null, tint = Color(0xFF1E4D2B))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Display Name / Model*", fontSize = 9.sp, color = Color.Gray)
                                    TextField(
                                        value = label,
                                        onValueChange = { label = it },
                                        singleLine = true,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent
                                        ),
                                        modifier = Modifier.fillMaxWidth().height(36.dp)
                                    )
                                }
                            }
                        }

                        // Chassis No
                        Card(
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Build, contentDescription = null, tint = Color(0xFF1E4D2B))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Chassis / Registration No.*", fontSize = 9.sp, color = Color.Gray)
                                    TextField(
                                        value = chassisNo,
                                        onValueChange = { chassisNo = it },
                                        singleLine = true,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent
                                        ),
                                        modifier = Modifier.fillMaxWidth().height(36.dp)
                                    )
                                }
                            }
                        }

                        // Default Operator
                        Card(
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1E4D2B))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Default Assigned Driver*", fontSize = 9.sp, color = Color.Gray)
                                    TextField(
                                        value = operatorName,
                                        onValueChange = { operatorName = it },
                                        singleLine = true,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent
                                        ),
                                        modifier = Modifier.fillMaxWidth().height(36.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF9F9F9))) {
            // Header
            Surface(color = Color.White, modifier = Modifier.fillMaxWidth().shadow(1.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.Black) }
                        Text("Manage Fleet", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }

                    Button(
                        onClick = { isAddingTractor = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4D2B)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Tractor", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (tractors.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text("No tractors registered in fleet", color = Color.Gray)
                        }
                    }
                } else {
                    items(tractors, key = { it.id }) { tr ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { tractorToEdit = tr },
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xFFE2EFE0)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Agriculture, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    }
                                    Column {
                                        Text(tr.label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("Chassis: " + tr.chassisNo, fontSize = 11.sp, color = Color.Gray)
                                        Text("Driver: " + tr.operatorName, fontSize = 10.sp, color = Color.Gray)
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(onClick = { tractorToEdit = tr }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { tractorToDelete = tr }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    tractorToDelete?.let { tr ->
        AlertDialog(
            onDismissRequest = { tractorToDelete = null },
            title = { Text("Delete Tractor?") },
            text = { Text("Remove '${tr.label}' from fleet?") },
            confirmButton = {
                Button(onClick = { onDeleteTractor(tr); tractorToDelete = null }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { tractorToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

// Subpage: Manage Partners
@Composable
fun ManagePartnersPage(
    settings: AppSettingsEntity,
    partners: List<PartnerEntity>,
    activePartnerName: String,
    onAddPartner: (PartnerEntity) -> Unit,
    onUpdatePartner: (PartnerEntity) -> Unit,
    onDeletePartner: (PartnerEntity) -> Unit,
    onSwitchActivePartner: (PartnerEntity) -> Unit,
    onBack: () -> Unit
) {
    val isTamil = settings.language.equals("TA", ignoreCase = true)
    var showAddDialog by remember { mutableStateOf(false) }
    var partnerToEdit by remember { mutableStateOf<PartnerEntity?>(null) }
    var partnerToDelete by remember { mutableStateOf<PartnerEntity?>(null) }
    var showSubscriptionDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF9F9F9))) {
        // Header
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth().shadow(1.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.Black) }
                    Text("Manage Partners", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }

                Button(
                    onClick = {
                        if (partners.size >= 2) {
                            showSubscriptionDialog = true
                        } else {
                            showAddDialog = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4D2B)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isTamil) "கூட்டாளர் சேர்" else "Add Partner", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(partners, key = { it.id }) { partner ->
                val isCurrent = partner.name.equals(activePartnerName, ignoreCase = true)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isCurrent) Color(0xFFE2EFE0) else Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PartnerAvatarImage(photoUri = partner.photoUri, name = partner.name, size = 40.dp, avatarColorHex = "#1E4D2B")
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(partner.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (isCurrent) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF1E4D2B)) {
                                            Text("Active", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                                Text(partner.role + " • " + partner.phone, fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (!isCurrent) {
                                TextButton(onClick = { onSwitchActivePartner(partner) }) {
                                    Text("Switch", fontWeight = FontWeight.Bold, color = Color(0xFF1E4D2B), fontSize = 12.sp)
                                }
                            }
                            IconButton(onClick = { partnerToEdit = partner }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }
                            if (partners.size > 1) {
                                IconButton(onClick = { partnerToDelete = partner }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog || partnerToEdit != null) {
        val editing = partnerToEdit
        Dialog(onDismissRequest = { showAddDialog = false; partnerToEdit = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            var name by remember { mutableStateOf(editing?.name ?: "") }
            var phone by remember { mutableStateOf(editing?.phone ?: "") }
            var role by remember { mutableStateOf(editing?.role ?: "Partner") }

            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF5F5F5)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Surface(color = Color(0xFF1E4D2B), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { showAddDialog = false; partnerToEdit = null }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                                }
                                Text("Partner Details", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }

                            Row(
                                modifier = Modifier.clickable {
                                    if (name.isNotBlank()) {
                                        val partner = PartnerEntity(
                                            id = editing?.id ?: 0L,
                                            name = name,
                                            phone = phone,
                                            role = role,
                                            isCurrentActive = editing?.isCurrentActive ?: false
                                        )
                                        if (editing == null) onAddPartner(partner) else onUpdatePartner(partner)
                                        showAddDialog = false
                                        partnerToEdit = null
                                    }
                                },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Name
                        Card(
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1E4D2B))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Partner Name*", fontSize = 9.sp, color = Color.Gray)
                                    TextField(
                                        value = name,
                                        onValueChange = { name = it },
                                        singleLine = true,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent
                                        ),
                                        modifier = Modifier.fillMaxWidth().height(36.dp)
                                    )
                                }
                            }
                        }

                        // Phone
                        Card(
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF1E4D2B))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Phone / Contact*", fontSize = 9.sp, color = Color.Gray)
                                    TextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent
                                        ),
                                        modifier = Modifier.fillMaxWidth().height(36.dp)
                                    )
                                }
                            }
                        }

                        // Role
                        Card(
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.People, contentDescription = null, tint = Color(0xFF1E4D2B))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Business Role*", fontSize = 9.sp, color = Color.Gray)
                                    TextField(
                                        value = role,
                                        onValueChange = { role = it },
                                        singleLine = true,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent
                                        ),
                                        modifier = Modifier.fillMaxWidth().height(36.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    partnerToDelete?.let { partner ->
        AlertDialog(
            onDismissRequest = { partnerToDelete = null },
            title = { Text(if (isTamil) "கூட்டாளரை நீக்கவா?" else "Delete partner?") },
            text = { Text(if (isTamil) "'${partner.name}'-ஐ நீக்க வேண்டுமா?" else "Are you sure you want to remove '${partner.name}'?") },
            confirmButton = {
                Button(onClick = { onDeletePartner(partner); partnerToDelete = null }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text(if (isTamil) "நீக்கு" else "Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { partnerToDelete = null }) { Text(if (isTamil) "ரத்து" else "Cancel") }
            }
        )
    }

    // Partner subscription gate dialog
    if (showSubscriptionDialog) {
        AlertDialog(
            onDismissRequest = { showSubscriptionDialog = false },
            icon = {
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFFE2EFE0)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.People, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(28.dp))
                }
            },
            title = {
                Text(
                    if (isTamil) "கூட்டாளர் வரம்பு அடைந்தது" else "Partner Limit Reached",
                    fontWeight = FontWeight.Bold, fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isTamil) "2 கூட்டாளர்கள் இலவசம். மூன்றாவது கூட்டாளரை சேர்க்க ₹700/ஆண்டு சந்தா தேவை."
                        else "2 partners are free. Adding a 3rd partner requires a subscription of ₹700/year.",
                        fontSize = 13.sp, color = Color.Gray
                    )
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE2EFE0)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(if (isTamil) "கூட்டாளர் சந்தா" else "Partner Subscription", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(if (isTamil) "ஆண்டு திட்டம் • வரம்பற்ற கூட்டாளர்கள்" else "Yearly plan • Unlimited partners", fontSize = 10.sp, color = Color.Gray)
                            }
                            Text("₹700", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1E4D2B))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSubscriptionDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4D2B)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isTamil) "சந்தா செய்யவும் (₹700)" else "Subscribe (₹700)", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubscriptionDialog = false }) {
                    Text(if (isTamil) "ரத்து" else "Cancel", color = Color.Gray)
                }
            }
        )
    }
}

// Subpage: Business Preferences Settings
@Composable
fun BusinessSettingsPage(
    settings: AppSettingsEntity,
    onUpdateSettings: (AppSettingsEntity) -> Unit,
    onBack: () -> Unit
) {
    val isTamil = settings.language.equals("TA", ignoreCase = true)
    var businessName by remember { mutableStateOf(settings.businessName) }
    var ownerName by remember { mutableStateOf(settings.ownerName) }
    var businessPhone by remember { mutableStateOf(settings.businessPhone) }
    var businessAddress by remember { mutableStateOf(settings.businessAddress) }
    var defaultRate by remember { mutableStateOf(settings.defaultHourlyRate.toInt().toString()) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF9F9F9))) {
        // Header
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth().shadow(1.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.Black) }
                    Text("Business Preferences", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }

                Row(
                    modifier = Modifier.clickable {
                        onUpdateSettings(
                            settings.copy(
                                businessName = businessName,
                                ownerName = ownerName,
                                businessPhone = businessPhone,
                                businessAddress = businessAddress,
                                defaultHourlyRate = defaultRate.toDoubleOrNull() ?: settings.defaultHourlyRate
                            )
                        )
                        onBack()
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save", color = Color(0xFF1E4D2B), fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Business Name
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Agriculture, contentDescription = null, tint = Color(0xFF1E4D2B))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Business / Service Name*", fontSize = 9.sp, color = Color.Gray)
                            TextField(
                                value = businessName,
                                onValueChange = { businessName = it },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth().height(36.dp)
                            )
                        }
                    }
                }
            }

            // Owner Name
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1E4D2B))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Primary Owner*", fontSize = 9.sp, color = Color.Gray)
                            TextField(
                                value = ownerName,
                                onValueChange = { ownerName = it },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth().height(36.dp)
                            )
                        }
                    }
                }
            }

            // Phone
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF1E4D2B))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Business Contact No.*", fontSize = 9.sp, color = Color.Gray)
                            TextField(
                                value = businessPhone,
                                onValueChange = { businessPhone = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth().height(36.dp)
                            )
                        }
                    }
                }
            }

            // Address
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF1E4D2B))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Office Address (Optional)", fontSize = 9.sp, color = Color.Gray)
                            TextField(
                                value = businessAddress,
                                onValueChange = { businessAddress = it },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth().height(36.dp)
                            )
                        }
                    }
                }
            }

            // Default Hourly Rate
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("₹", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E4D2B))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Default Work Hourly Rate*", fontSize = 9.sp, color = Color.Gray)
                            TextField(
                                value = defaultRate,
                                onValueChange = { defaultRate = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth().height(36.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
