package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.ChatMessage
import com.example.ui.SocietyViewModel
import com.example.ui.Notice
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Theme state representation
data class CustomPalette(
    val primary: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color,
    val onPrimary: Color,
    val onBackground: Color,
    val onSurface: Color,
    val success: Color = Color(0xFF10B981),
    val pending: Color = Color(0xFFF59E0B),
    val error: Color = Color(0xFFEF4444)
)

val ClassicTealTheme = CustomPalette(
    primary = Color(0xFF0D9488),
    secondary = Color(0xFF00B4D8),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF1E293B)
)

val LuxuryDarkTheme = CustomPalette(
    primary = Color(0xFFD4AF37), // Metallic Gold
    secondary = Color(0xFFC0C0C0),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color.Black,
    onBackground = Color(0xFFF3F4F6),
    onSurface = Color(0xFFE5E7EB),
    success = Color(0xFF34D399)
)

val CyberSlateTheme = CustomPalette(
    primary = Color(0xFFEC4899), // Neon Pink
    secondary = Color(0xFF06B6D4), // Cyan
    background = Color(0xFF0F172A), // Deep Slate
    surface = Color(0xFF1E293B),
    onPrimary = Color.White,
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFE2E8F0)
)

val WarmNordicTheme = CustomPalette(
    primary = Color(0xFF8B5A2B), // Earthy brown
    secondary = Color(0xFFD2B48C), // Light tan
    background = Color(0xFFFAF0E6), // Linen
    surface = Color(0xFFFFF8DC), // Cornsilk
    onPrimary = Color.White,
    onBackground = Color(0xFF3E2723),
    onSurface = Color(0xFF4E342E)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: SocietyViewModel = viewModel()
) {
    // Interactive Theme Selection State
    val themeSelection by viewModel.themeSelection.collectAsState()
    val palette = when (themeSelection) {
        "classic_teal" -> ClassicTealTheme
        "luxury_dark" -> LuxuryDarkTheme
        "neon_cyber" -> CyberSlateTheme
        "warm_nordic" -> WarmNordicTheme
        else -> ClassicTealTheme
    }

    val coroutineScope = rememberCoroutineScope()
    var currentTab by remember { mutableStateOf("home") }

    // Observe Data
    val myFlat by viewModel.myFlat.collectAsState()
    val visitors by viewModel.visitors.collectAsState()
    val staff by viewModel.staff.collectAsState()
    val tickets by viewModel.tickets.collectAsState()
    val invoices by viewModel.invoices.collectAsState()
    val bookings by viewModel.bookings.collectAsState()
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    val notices by viewModel.notices.collectAsState()

    // Dialog triggering states
    var showAddVisitorDialog by remember { mutableStateOf(false) }
    var showAddStaffDialog by remember { mutableStateOf(false) }
    var showAddTicketDialog by remember { mutableStateOf(false) }
    var showBookAmenityDialog by remember { mutableStateOf(false) }
    var showAddDirectoryDialog by remember { mutableStateOf(false) }
    var showPostNoticeDialog by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = if (themeSelection == "classic_teal" || themeSelection == "warm_nordic") {
            lightColorScheme(
                primary = palette.primary,
                secondary = palette.secondary,
                background = palette.background,
                surface = palette.surface,
                onPrimary = palette.onPrimary,
                onBackground = palette.onBackground,
                onSurface = palette.onSurface
            )
        } else {
            darkColorScheme(
                primary = palette.primary,
                secondary = palette.secondary,
                background = palette.background,
                surface = palette.surface,
                onPrimary = palette.onPrimary,
                onBackground = palette.onBackground,
                onSurface = palette.onSurface
            )
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.HomeWork,
                                contentDescription = "Logo",
                                tint = palette.primary,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = "SOCIETY CONNECT",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp,
                                    color = palette.onBackground
                                )
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = palette.surface
                    ),
                    actions = {
                        IconButton(onClick = { currentTab = "settings" }) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Theme Center",
                                tint = palette.primary
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = palette.surface,
                    tonalElevation = 8.dp
                ) {
                    val tabs = listOf(
                        Triple("home", Icons.Default.Dashboard, "Home"),
                        Triple("security", Icons.Default.Security, "Security"),
                        Triple("support", Icons.Default.Build, "Support"),
                        Triple("finance", Icons.Default.Payments, "Finance"),
                        Triple("assistant", Icons.Default.SupportAgent, "AI Bot")
                    )

                    tabs.forEach { (tabId, icon, label) ->
                        NavigationBarItem(
                            selected = currentTab == tabId,
                            onClick = { currentTab = tabId },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, style = TextStyle(fontSize = 10.sp)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.onPrimary,
                                unselectedIconColor = palette.onBackground.copy(alpha = 0.6f),
                                selectedTextColor = palette.primary,
                                unselectedTextColor = palette.onBackground.copy(alpha = 0.6f),
                                indicatorColor = palette.primary
                            )
                        )
                    }
                }
            },
            containerColor = palette.background
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Crossfade Transitions between App Sections
                Crossfade(targetState = currentTab, label = "tabTransition") { tab ->
                    when (tab) {
                        "home" -> DashboardTab(
                            myFlat = myFlat,
                            visitors = visitors,
                            tickets = tickets,
                            invoices = invoices,
                            notices = notices,
                            palette = palette,
                            onNavigateToTab = { currentTab = it },
                            onAddVisitor = { showAddVisitorDialog = true },
                            onAddTicket = { showAddTicketDialog = true },
                            onBookAmenity = { showBookAmenityDialog = true },
                            onPostNoticeClick = { showPostNoticeDialog = true }
                        )
                        "security" -> SecurityTab(
                            visitors = visitors,
                            staff = staff,
                            palette = palette,
                            onPreApproveClick = { showAddVisitorDialog = true },
                            onAddStaffClick = { showAddStaffDialog = true },
                            onToggleStatus = { viewModel.toggleVisitorStatus(it) },
                            onToggleStaff = { viewModel.toggleStaffStatus(it) },
                            onDeleteVisitor = { viewModel.deleteVisitor(it) }
                        )
                        "support" -> SupportTab(
                            tickets = tickets,
                            bookings = bookings,
                            palette = palette,
                            onAddTicketClick = { showAddTicketDialog = true },
                            onBookAmenityClick = { showBookAmenityDialog = true },
                            onStatusChange = { ticket, status -> viewModel.updateTicketStatus(ticket, status) },
                            onCancelBooking = { viewModel.cancelBooking(it) },
                            onDeleteTicket = { viewModel.deleteTicket(it) }
                        )
                        "finance" -> FinanceTab(
                            invoices = invoices,
                            palette = palette,
                            onPayClick = { viewModel.payInvoice(it) }
                        )
                        "assistant" -> AssistantTab(
                            chatHistory = chatHistory,
                            isChatLoading = isChatLoading,
                            palette = palette,
                            onSendMessage = { viewModel.askAssistant(it) },
                            onClearHistory = { viewModel.clearChat() }
                        )
                        "settings" -> SettingsTab(
                            currentTheme = themeSelection,
                            onThemeSelected = { viewModel.updateThemeSelection(it) },
                            palette = palette,
                            viewModel = viewModel,
                            showAddDirectoryDialog = { showAddDirectoryDialog = true }
                        )
                    }
                }

                // DIALOGS / POPUPS FOR SEAMLESS USER ENGAGEMENT
                if (showAddVisitorDialog) {
                    AddVisitorDialog(
                        onDismiss = { showAddVisitorDialog = false },
                        onSubmit = { name, category, tower, flatNo ->
                            viewModel.preApproveVisitor(name, category, tower, flatNo)
                            showAddVisitorDialog = false
                        },
                        palette = palette
                    )
                }

                if (showAddStaffDialog) {
                    AddStaffDialog(
                        onDismiss = { showAddStaffDialog = false },
                        onSubmit = { name, role, phone ->
                            viewModel.addStaffMember(name, role, phone)
                            showAddStaffDialog = false
                        },
                        palette = palette
                    )
                }

                if (showAddTicketDialog) {
                    AddTicketDialog(
                        onDismiss = { showAddTicketDialog = false },
                        onSubmit = { title, category, description ->
                            viewModel.raiseTicket(title, category, description)
                            showAddTicketDialog = false
                        },
                        palette = palette
                    )
                }

                if (showBookAmenityDialog) {
                    BookAmenityDialog(
                        onDismiss = { showBookAmenityDialog = false },
                        onSubmit = { amenity, date, slot ->
                            val residentLabel = myFlat?.let { "${it.tower} ${it.flatNo}" } ?: "B-1402"
                            viewModel.bookAmenity(amenity, date, slot, residentLabel)
                            showBookAmenityDialog = false
                        },
                        palette = palette
                    )
                }

                if (showAddDirectoryDialog) {
                    AddDirectoryDialog(
                        onDismiss = { showAddDirectoryDialog = false },
                        onSubmit = { tower, flatNo, name, type, phone ->
                            viewModel.addDirectoryFlat(tower, flatNo, name, type, phone)
                            showAddDirectoryDialog = false
                        },
                        palette = palette
                    )
                }

                if (showPostNoticeDialog) {
                    AddNoticeDialog(
                        onDismiss = { showPostNoticeDialog = false },
                        onSubmit = { title, content, isUrgent ->
                            viewModel.postNotice(title, content, isUrgent)
                            showPostNoticeDialog = false
                        },
                        palette = palette
                    )
                }
            }
        }
    }
}

// ==========================================
// TAB 1: DASHBOARD / OVERVIEW
// ==========================================
@Composable
fun DashboardTab(
    myFlat: Flat?,
    visitors: List<Visitor>,
    tickets: List<Ticket>,
    invoices: List<Invoice>,
    notices: List<Notice>,
    palette: CustomPalette,
    onNavigateToTab: (String) -> Unit,
    onAddVisitor: () -> Unit,
    onAddTicket: () -> Unit,
    onBookAmenity: () -> Unit,
    onPostNoticeClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header Flat Cards
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(palette.primary, palette.primary.copy(alpha = 0.85f))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = palette.onPrimary.copy(alpha = 0.15f)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "🌟 SMART SOCIETY MEMBER",
                                    color = palette.onPrimary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Good day, Resident! ☀️",
                                style = TextStyle(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.onPrimary
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Gate Profile: ${myFlat?.tower ?: "Tower B"} - ${myFlat?.flatNo ?: "1402"}",
                                style = TextStyle(
                                    fontSize = 13.sp,
                                    color = palette.onPrimary.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                            Text(
                                text = "Resident: ${myFlat?.residentName ?: "Praveen Ojha"}",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = palette.onPrimary.copy(alpha = 0.8f)
                                )
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            tint = palette.onPrimary.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }
            }
        }

        // Stats Row Quick overview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Inside Guests", style = TextStyle(fontSize = 11.sp, color = palette.onBackground.copy(alpha = 0.6f)))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = visitors.count { it.status == "Inside" }.toString(),
                            style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = palette.primary)
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Active Tickets", style = TextStyle(fontSize = 11.sp, color = palette.onBackground.copy(alpha = 0.6f)))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tickets.count { it.status != "Resolved" }.toString(),
                            style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = palette.pending)
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Due Bills", style = TextStyle(fontSize = 11.sp, color = palette.onBackground.copy(alpha = 0.6f)))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = invoices.count { it.status == "Unpaid" }.toString(),
                            style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = palette.error)
                        )
                    }
                }
            }
        }

        // Quick Actions Scrollable Header
        item {
            Column {
                Text(
                    text = "Quick Super Actions",
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = palette.onBackground)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        ActionChip(
                            icon = Icons.Default.AddModerator,
                            label = "Pre-Approve Cab/Guest",
                            onClick = onAddVisitor,
                            palette = palette
                        )
                    }
                    item {
                        ActionChip(
                            icon = Icons.Default.Event,
                            label = "Book Clubhouse/Pool",
                            onClick = onBookAmenity,
                            palette = palette
                        )
                    }
                    item {
                        ActionChip(
                            icon = Icons.Default.ReportProblem,
                            label = "File Maintenance Issue",
                            onClick = onAddTicket,
                            palette = palette
                        )
                    }
                    item {
                        ActionChip(
                            icon = Icons.Default.ReceiptLong,
                            label = "Go to Payments",
                            onClick = { onNavigateToTab("finance") },
                            palette = palette
                        )
                    }
                }
            }
        }

        // Dynamic Notice Board
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "📢 Society Notice Desk",
                                style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.primary)
                            )
                        }

                        Button(
                            onClick = onPostNoticeClick,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(14.dp), tint = palette.onPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Broadcast", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.onPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (notices.isEmpty()) {
                        Text(
                            text = "No notices posted currently.",
                            fontSize = 12.sp,
                            color = palette.onBackground.copy(alpha = 0.5f),
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            notices.forEachIndexed { index, notice ->
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = notice.title,
                                            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.onBackground)
                                        )
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (notice.isUrgent) palette.error.copy(alpha = 0.15f) else palette.primary.copy(alpha = 0.1f)
                                            )
                                        ) {
                                            Text(
                                                text = if (notice.isUrgent) "URGENT" else "NOTICE",
                                                color = if (notice.isUrgent) palette.error else palette.primary,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = notice.content,
                                        style = TextStyle(fontSize = 12.sp, color = palette.onBackground.copy(alpha = 0.8f), lineHeight = 15.sp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Posted by: ${notice.postedBy}",
                                        style = TextStyle(fontSize = 9.sp, color = palette.onBackground.copy(alpha = 0.4f), fontWeight = FontWeight.Medium)
                                    )
                                    if (index < notices.size - 1) {
                                        HorizontalDivider(
                                            color = palette.onBackground.copy(alpha = 0.08f),
                                            modifier = Modifier.padding(top = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onNavigateToTab("assistant") },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Help, contentDescription = "Rules", tint = palette.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Have queries? Ask Society AI Copilot", color = palette.primary, fontSize = 12.sp)
                    }
                }
            }
        }

        // Society Guard details
        item {
            Column {
                Text(
                    text = "🛡️ Live Security Guard Status",
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = palette.onBackground)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(palette.success)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "All 3 Security Gates Operating (Tower A-C, Tower D, Main Guard Room)",
                                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = palette.onBackground)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Gate Contacts: Main Gate Desk (+91 9999111222), Patrol Incharge (+91 9900990099)",
                            style = TextStyle(fontSize = 11.sp, color = palette.onBackground.copy(alpha = 0.6f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    palette: CustomPalette
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.2f)),
        modifier = Modifier
            .clickable(onClick = onClick)
            .widthIn(max = 160.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = label,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = palette.onBackground)
            )
        }
    }
}

// ==========================================
// TAB 2: SECURITY (VISITORS & STAFF)
// ==========================================
@Composable
fun SecurityTab(
    visitors: List<Visitor>,
    staff: List<Staff>,
    palette: CustomPalette,
    onPreApproveClick: () -> Unit,
    onAddStaffClick: () -> Unit,
    onToggleStatus: (Visitor) -> Unit,
    onToggleStaff: (Staff) -> Unit,
    onDeleteVisitor: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var securitySubTab by remember { mutableStateOf("visitors") } // "visitors" or "daily_help"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Sub Navigation Header
        TabRow(
            selectedTabIndex = if (securitySubTab == "visitors") 0 else 1,
            containerColor = palette.background,
            contentColor = palette.primary
        ) {
            Tab(
                selected = securitySubTab == "visitors",
                onClick = { securitySubTab = "visitors" },
                text = { Text("Gate Log & Pres", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = securitySubTab == "daily_help",
                onClick = { securitySubTab = "daily_help" },
                text = { Text("Daily Help Registry", fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search Visitor/Staff...", color = palette.onBackground.copy(alpha = 0.5f)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = palette.primary) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.primary,
                unfocusedBorderColor = palette.primary.copy(alpha = 0.3f),
                focusedContainerColor = palette.surface,
                unfocusedContainerColor = palette.surface,
                focusedTextColor = palette.onBackground,
                unfocusedTextColor = palette.onBackground
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (securitySubTab == "visitors") {
            // Visitors List & Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Authorized Visitor Logs",
                    style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.onBackground)
                )
                Button(
                    onClick = onPreApproveClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pre-Approve Code", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val filteredVisitors = visitors.filter {
                it.visitorName.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true) ||
                        it.entryCode.contains(query, ignoreCase = true)
            }

            if (filteredVisitors.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.HowToReg, contentDescription = null, modifier = Modifier.size(60.dp), tint = palette.primary.copy(alpha = 0.4f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No match found", color = palette.onBackground.copy(alpha = 0.6f))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredVisitors) { visitor ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.1f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = visitor.visitorName,
                                            style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.onBackground)
                                        )
                                        Text(
                                            text = "Category: ${visitor.category} | To: B-${visitor.flatNo}",
                                            style = TextStyle(fontSize = 12.sp, color = palette.onBackground.copy(alpha = 0.6f))
                                        )
                                    }

                                    // Entry Code Display Badge
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = palette.primary.copy(alpha = 0.08f)),
                                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.3f))
                                    ) {
                                        Text(
                                            text = visitor.entryCode,
                                            style = TextStyle(
                                                color = palette.primary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                letterSpacing = 1.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val statusColor = when (visitor.status) {
                                            "Inside" -> palette.success
                                            "Pre-approved" -> palette.pending
                                            "Completed" -> palette.onBackground.copy(alpha = 0.4f)
                                            else -> palette.error
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(statusColor)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Status: ${visitor.status}",
                                            fontSize = 12.sp,
                                            color = palette.onBackground.copy(alpha = 0.8f)
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        // Contextual check-in / check-out actions
                                        if (visitor.status == "Pre-approved") {
                                            Button(
                                                onClick = { onToggleStatus(visitor) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = palette.success.copy(alpha = 0.12f),
                                                    contentColor = palette.success
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Check In", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else if (visitor.status == "Inside") {
                                            Button(
                                                onClick = { onToggleStatus(visitor) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = palette.pending.copy(alpha = 0.12f),
                                                    contentColor = palette.pending
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Check Out", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        IconButton(
                                            onClick = { onDeleteVisitor(visitor.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Remove Code",
                                                tint = palette.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Daily Helpers Registry Sub Tab
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Verified Daily Helpers",
                    style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.onBackground)
                )
                Button(
                    onClick = onAddStaffClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Helper", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val filteredStaff = staff.filter {
                it.staffName.contains(query, ignoreCase = true) ||
                        it.staffRole.contains(query, ignoreCase = true)
            }

            if (filteredStaff.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No registered helpers found.", color = palette.onBackground.copy(alpha = 0.5f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredStaff) { s ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.1f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            s.staffName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = palette.onBackground
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = palette.primary.copy(alpha = 0.1f))
                                        ) {
                                            Text(
                                                s.staffRole,
                                                fontSize = 10.sp,
                                                color = palette.primary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Phone: ${s.phoneNumber} | ⭐ ${s.rating}",
                                        fontSize = 12.sp,
                                        color = palette.onBackground.copy(alpha = 0.6f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (s.isInside) palette.success else palette.error)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (s.isInside) "Inside Society Since: 10:30 AM" else "Outside Society",
                                            fontSize = 11.sp,
                                            color = palette.onBackground.copy(alpha = 0.5f)
                                        )
                                    }
                                }

                                // Interactive Log Gate simulation toggle
                                Switch(
                                    checked = s.isInside,
                                    onCheckedChange = { onToggleStaff(s) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = palette.primary,
                                        checkedTrackColor = palette.primary.copy(alpha = 0.3f),
                                        uncheckedThumbColor = palette.onBackground.copy(alpha = 0.4f),
                                        uncheckedTrackColor = palette.onBackground.copy(alpha = 0.1f)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 3: SUPPORT & TICKETS & BOOKINGS
// ==========================================
@Composable
fun SupportTab(
    tickets: List<Ticket>,
    bookings: List<AmenityBooking>,
    palette: CustomPalette,
    onAddTicketClick: () -> Unit,
    onBookAmenityClick: () -> Unit,
    onStatusChange: (Ticket, String) -> Unit,
    onCancelBooking: (Int) -> Unit,
    onDeleteTicket: (Int) -> Unit
) {
    var supportSubTab by remember { mutableStateOf("tickets") } // "tickets", "amenities"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TabRow(
            selectedTabIndex = if (supportSubTab == "tickets") 0 else 1,
            containerColor = palette.background,
            contentColor = palette.primary
        ) {
            Tab(
                selected = supportSubTab == "tickets",
                onClick = { supportSubTab = "tickets" },
                text = { Text("Maintenance Tickets", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = supportSubTab == "amenities",
                onClick = { supportSubTab = "amenities" },
                text = { Text("Amenity Bookings", fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (supportSubTab == "tickets") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Complaint Registry",
                    style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.onBackground)
                )
                Button(
                    onClick = onAddTicketClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("File Action", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (tickets.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No complaints filed recently.", color = palette.onBackground.copy(alpha = 0.5f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tickets) { ticket ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.1f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            ticket.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = palette.onBackground
                                        )
                                        Text(
                                            "Category: ${ticket.category}",
                                            fontSize = 11.sp,
                                            color = palette.primary
                                        )
                                    }

                                    // Interactive status label clickable switch
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = when (ticket.status) {
                                                "Open" -> palette.error.copy(alpha = 0.1f)
                                                "In Progress" -> palette.pending.copy(alpha = 0.1f)
                                                else -> palette.success.copy(alpha = 0.1f)
                                            }
                                        ),
                                        onClick = {
                                            val nextStatus = when (ticket.status) {
                                                "Open" -> "In Progress"
                                                "In Progress" -> "Resolved"
                                                else -> "Open"
                                            }
                                            onStatusChange(ticket, nextStatus)
                                        }
                                    ) {
                                        Text(
                                            text = ticket.status,
                                            color = when (ticket.status) {
                                                "Open" -> palette.error
                                                "In Progress" -> palette.pending
                                                else -> palette.success
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = ticket.description,
                                    fontSize = 12.sp,
                                    color = palette.onBackground.copy(alpha = 0.75f)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val dateStr = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
                                        .format(Date(ticket.timestamp))
                                    Text(
                                        text = "Filed on: $dateStr",
                                        fontSize = 10.sp,
                                        color = palette.onBackground.copy(alpha = 0.5f)
                                    )

                                    IconButton(
                                        onClick = { onDeleteTicket(ticket.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Board", tint = palette.error, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Communities Amenities booking log
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Amenities Bookings",
                    style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.onBackground)
                )
                Button(
                    onClick = onBookAmenityClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Booking", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (bookings.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No facilities booked currently.", color = palette.onBackground.copy(alpha = 0.5f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(bookings) { b ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.1f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        b.amenityName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = palette.onBackground
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Slot: ${b.bookingDate} | ${b.timeSlot}",
                                        fontSize = 12.sp,
                                        color = palette.onBackground.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        "Reserved For: ${b.bookedByFlat}",
                                        fontSize = 11.sp,
                                        color = palette.primary
                                    )
                                }

                                IconButton(
                                    onClick = { onCancelBooking(b.id) }
                                ) {
                                    Icon(
                                        Icons.Default.Cancel,
                                        contentDescription = "Cancel order",
                                        tint = palette.error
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

// ==========================================
// TAB 4: FINANCE & PAYMENTS
// ==========================================
@Composable
fun FinanceTab(
    invoices: List<Invoice>,
    palette: CustomPalette,
    onPayClick: (Invoice) -> Unit
) {
    var filterUnpaidOnly by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Society Accounts Desk",
            style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.onBackground)
        )
        Text(
            text = "Pay maintainence fees, utility water surcharges securely.",
            style = TextStyle(fontSize = 11.sp, color = palette.onBackground.copy(alpha = 0.5f))
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filters ROW
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Filter Outstanding Bills",
                style = TextStyle(fontSize = 12.sp, color = palette.onBackground)
            )
            Switch(
                checked = filterUnpaidOnly,
                onCheckedChange = { filterUnpaidOnly = it },
                colors = SwitchDefaults.colors(checkedThumbColor = palette.primary)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val displayedInvoices = if (filterUnpaidOnly) {
            invoices.filter { it.status == "Unpaid" }
        } else {
            invoices
        }

        if (displayedInvoices.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("Excellent! No dues to pay.", color = palette.success, fontWeight = FontWeight.Bold)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayedInvoices) { invoice ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        invoice.title,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.onBackground,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        "Billing Period: ${invoice.billingPeriod}",
                                        fontSize = 11.sp,
                                        color = palette.onBackground.copy(alpha = 0.5f)
                                    )
                                    Text(
                                        "Due: ${invoice.dueDate}",
                                        fontSize = 11.sp,
                                        color = if (invoice.status == "Unpaid") palette.error else palette.onBackground.copy(alpha = 0.5f)
                                    )
                                }

                                Text(
                                    "$${String.format(Locale.getDefault(), "%.2f", invoice.amount)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = palette.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (invoice.status == "Paid") palette.success.copy(alpha = 0.12f) else palette.pending.copy(alpha = 0.12f)
                                    )
                                ) {
                                    Text(
                                        text = invoice.status,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (invoice.status == "Paid") palette.success else palette.pending,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                if (invoice.status == "Unpaid") {
                                    Button(
                                        onClick = { onPayClick(invoice) },
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Quick Pay", fontSize = 12.sp)
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = palette.success, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Paid Online", color = palette.success, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 5: AI CONCIERGE (GEMINI BOT)
// ==========================================
@Composable
fun AssistantTab(
    chatHistory: List<ChatMessage>,
    isChatLoading: Boolean,
    palette: CustomPalette,
    onSendMessage: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    var textState by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI Society Concierge",
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.onBackground)
                )
                Text(
                    text = "Know rules, emergency contacts & plumber details.",
                    style = TextStyle(fontSize = 11.sp, color = palette.onBackground.copy(alpha = 0.5f))
                )
            }
            IconButton(onClick = onClearHistory) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset Chat", tint = palette.primary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Bubble Logs list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = false,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chatHistory) { msg ->
                val bubbleBg = if (msg.isUser) palette.primary else palette.surface
                val textColor = if (msg.isUser) palette.onPrimary else palette.onBackground
                val alignment = if (msg.isUser) Alignment.End else Alignment.Start

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = bubbleBg),
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isUser) 16.dp else 2.dp,
                            bottomEnd = if (msg.isUser) 2.dp else 16.dp
                        ),
                        border = if (!msg.isUser) BorderStroke(1.dp, palette.primary.copy(alpha = 0.15f)) else null,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = msg.text,
                                style = TextStyle(fontSize = 13.sp, color = textColor)
                            )
                        }
                    }
                }
            }

            if (isChatLoading) {
                item {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = palette.primary,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Drafting reply with Gemini...", fontSize = 11.sp, color = palette.onBackground.copy(alpha = 0.6f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Suggestion Micro-Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            item {
                SuggestionChip(
                    onClick = { textState = "What are the rules regarding quiet hours?" },
                    label = { Text("🔇 Quiet Hours") }
                )
            }
            item {
                SuggestionChip(
                    onClick = { textState = "I have a leaking tap, can someone help?" },
                    label = { Text("🔧 Tap Leak") }
                )
            }
            item {
                SuggestionChip(
                    onClick = { textState = "What is the pet policy here?" },
                    label = { Text("🐾 Pet Rules") }
                )
            }
        }

        // Send Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textState,
                onValueChange = { textState = it },
                placeholder = { Text("Query society rules/contacts...", style = TextStyle(fontSize = 13.sp)) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.primary.copy(alpha = 0.2f),
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            FloatingActionButton(
                onClick = {
                    if (textState.isNotBlank()) {
                        onSendMessage(textState)
                        textState = ""
                    }
                },
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Message", modifier = Modifier.size(18.dp))
            }
        }
    }
}

// ==========================================
// TAB 6: SETTINGS & DIRECTORY SETUP
// ==========================================
@Composable
fun SettingsTab(
    currentTheme: String,
    onThemeSelected: (String) -> Unit,
    palette: CustomPalette,
    viewModel: SocietyViewModel,
    showAddDirectoryDialog: () -> Unit
) {
    val flats by viewModel.allFlats.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Theme selector box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "🎨 UI UX Theme Customizer",
                            style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.primary)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Tap on any design preset below to dynamically switch the color system and contrast ratios across the entire portal.",
                        fontSize = 11.sp,
                        color = palette.onBackground.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val options = listOf(
                        Triple("classic_teal", "Classic Emerald (Light)", ClassicTealTheme),
                        Triple("luxury_dark", "Luxury Obsidian (Dark Premium)", LuxuryDarkTheme),
                        Triple("neon_cyber", "Neon Cyberpunk (Slates)", CyberSlateTheme),
                        Triple("warm_nordic", "Warm Terrazzo (Nordic Sand)", WarmNordicTheme)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        options.forEach { (key, label, themeObj) ->
                            val isSelected = currentTheme == key
                            Card(
                                onClick = { onThemeSelected(key) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) themeObj.primary.copy(alpha = 0.08f) else palette.surface.copy(alpha = 0.5f)
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) themeObj.primary else palette.onBackground.copy(alpha = 0.08f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = label,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) themeObj.primary else palette.onBackground
                                            )
                                            if (isSelected) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = themeObj.primary),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        "ACTIVE",
                                                        color = themeObj.onPrimary,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = when (key) {
                                                "classic_teal" -> "🏢 Professional, business-grade light layout with a modern emerald teal brand signature."
                                                "luxury_dark" -> "🏆 Deep premium dark mode embellished with warm true-metallic gold accents."
                                                "neon_cyber" -> "👾 High contrast energetic cyberpunk slate palette featuring intense pink & cyan branding."
                                                "warm_nordic" -> "🌾 Soft organic linen background with calming sand, cornsilk, and timber brown tones."
                                                else -> ""
                                            },
                                            fontSize = 11.sp,
                                            color = palette.onBackground.copy(alpha = 0.6f),
                                            lineHeight = 15.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        // Colored swatch circles for visual UI preview
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Swatches:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = palette.onBackground.copy(alpha = 0.4f))
                                            SwatchCircle(themeObj.primary, "Primary")
                                            SwatchCircle(themeObj.secondary, "Secondary")
                                            SwatchCircle(themeObj.background, "Background")
                                            SwatchCircle(themeObj.surface, "Surface")
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.width(8.dp))
                                    
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = themeObj.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .background(Color.Transparent, CircleShape)
                                                .border(1.dp, palette.onBackground.copy(alpha = 0.2f), CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = palette.onBackground.copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "🔍 Real-time Component Preview (UX Sandbox)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.onBackground.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Simulated live panel rendering the target palette dynamically!
                    Card(
                        colors = CardDefaults.cardColors(containerColor = palette.background),
                        border = BorderStroke(1.dp, palette.onBackground.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(palette.primary, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Interactive Mockup",
                                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.onBackground)
                                    )
                                }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = palette.success.copy(alpha = 0.12f)),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        "Live State",
                                        color = palette.success,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "This sandbox matches your selection above. Notice the exact harmony of text on background with your selected primary accents.",
                                fontSize = 10.sp,
                                color = palette.onBackground.copy(alpha = 0.7f),
                                lineHeight = 13.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {},
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Text("Primary Action", fontSize = 9.sp, color = palette.onPrimary, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {},
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.secondary.copy(alpha = 0.15f), contentColor = palette.primary),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Text("Alt Action", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // flats directory config list
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🏘️ Blocks & Flat Directory",
                        style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.onBackground)
                    )
                    Button(
                        onClick = showAddDirectoryDialog,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                    ) {
                        Icon(Icons.Default.AddHome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Flat", fontSize = 11.sp)
                    }
                }
                Text(
                    text = "💡 Tap any card below to log in as that resident profile instantly.",
                    style = TextStyle(fontSize = 11.sp, color = palette.primary, fontWeight = FontWeight.Medium)
                )
            }
        }

        items(flats) { flat ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (flat.isMe) palette.primary.copy(alpha = 0.05f) else palette.surface
                ),
                border = BorderStroke(
                    width = if (flat.isMe) 1.5.dp else 1.dp,
                    color = if (flat.isMe) palette.primary else palette.primary.copy(alpha = 0.1f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectActiveFlat(flat) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${flat.tower} - Flat ${flat.flatNo}",
                                fontWeight = FontWeight.Bold,
                                color = palette.onBackground,
                                fontSize = 13.sp
                            )
                            if (flat.isMe) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = palette.primary.copy(alpha = 0.15f))
                                ) {
                                    Text(
                                        "Me (Admin)",
                                        color = palette.primary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Resident: ${flat.residentName} (${flat.residentType})",
                            fontSize = 12.sp,
                            color = palette.onBackground.copy(alpha = 0.6f)
                        )
                    }

                    Text(
                        flat.phoneNumber,
                        fontSize = 11.sp,
                        color = palette.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// ==========================================
// FORM DIALOGS CONTROLLERS
// ==========================================

@Composable
fun AddVisitorDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit,
    palette: CustomPalette
) {
    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Cab") }
    var tower by remember { mutableStateOf("Tower B") }
    var flatNo by remember { mutableStateOf("") }

    val categories = listOf("Cab", "Delivery", "Guest", "Service Provider")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Create Gate Entry Code", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.primary)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Visitor / Agency Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Purpose Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 10.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = tower,
                        onValueChange = { tower = it },
                        label = { Text("Tower") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = flatNo,
                        onValueChange = { flatNo = it },
                        label = { Text("Flat No") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.5f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = palette.onBackground.copy(alpha = 0.6f))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && flatNo.isNotBlank()) {
                                onSubmit(name, selectedCategory, tower, flatNo)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                    ) {
                        Text("Generate Code")
                    }
                }
            }
        }
    }
}

@Composable
fun AddStaffDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
    palette: CustomPalette
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Maid") }
    var phone by remember { mutableStateOf("") }

    val roles = listOf("Maid", "Driver", "Cook", "Nanny", "Security Liaison")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Register Daily Helper", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.primary)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Helper Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Role/Service Name", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(roles) { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val isPhoneError = phone.isNotEmpty() && phone.length != 10

                OutlinedTextField(
                    value = phone,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        if (digits.length <= 10) {
                            phone = digits
                        }
                    },
                    label = { Text("Contact Number (10 Digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = isPhoneError,
                    supportingText = if (isPhoneError) {
                        { Text("Please enter a valid 10-digit number", color = MaterialTheme.colorScheme.error) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && phone.length == 10) {
                                onSubmit(name, role, "+91 $phone")
                            }
                        },
                        enabled = name.isNotBlank() && phone.length == 10,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                    ) {
                        Text("Save Helper")
                    }
                }
            }
        }
    }
}

@Composable
fun AddTicketDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
    palette: CustomPalette
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Electrical") }
    var desc by remember { mutableStateOf("") }

    val cats = listOf("Electrical", "Plumbing", "Cleaning", "CCTV Security", "Gardening", "Elevators")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Report Society Complaint", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.primary)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Issue Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Incident Group", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(cats) { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c, fontSize = 10.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Describe details of complaint") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && desc.isNotBlank()) {
                                onSubmit(title, category, desc)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                    ) {
                        Text("Submit Ticket")
                    }
                }
            }
        }
    }
}

@Composable
fun BookAmenityDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
    palette: CustomPalette
) {
    val amenities = listOf("Clubhouse Hall", "Championship Pool", "Rooftop Gym", "Squash Court")
    var selectedAmenity by remember { mutableStateOf("Clubhouse Hall") }

    var dateInput by remember { mutableStateOf("June 20, 2026") }
    var slotInput by remember { mutableStateOf("6:00 PM - 8:00 PM") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Reserve Society Facility", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.primary)
                Spacer(modifier = Modifier.height(12.dp))

                Text("Select Facility", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    amenities.forEach { am ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedAmenity = am }
                        ) {
                            RadioButton(
                                selected = selectedAmenity == am,
                                onClick = { selectedAmenity = am },
                                colors = RadioButtonDefaults.colors(selectedColor = palette.primary)
                            )
                            Text(am, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = dateInput,
                    onValueChange = { dateInput = it },
                    label = { Text("Date (e.g. June 20, 2026)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = slotInput,
                    onValueChange = { slotInput = it },
                    label = { Text("Preferred Time Slot") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (dateInput.isNotBlank() && slotInput.isNotBlank()) {
                                onSubmit(selectedAmenity, dateInput, slotInput)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                    ) {
                        Text("Confirm Slots")
                    }
                }
            }
        }
    }
}

@Composable
fun AddDirectoryDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String) -> Unit,
    palette: CustomPalette
) {
    var tower by remember { mutableStateOf("Tower B") }
    var flatNo by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Owner") }
    var phone by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Register Flat Resident", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.primary)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = tower,
                        onValueChange = { tower = it },
                        label = { Text("Tower") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = flatNo,
                        onValueChange = { flatNo = it },
                        label = { Text("Flat") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Resident Primary Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Resident Status type", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("Owner", "Tenant").forEach { st ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { type = st }
                        ) {
                            RadioButton(
                                selected = type == st,
                                onClick = { type = st },
                                colors = RadioButtonDefaults.colors(selectedColor = palette.primary)
                            )
                            Text(st, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val isPhoneError = phone.isNotEmpty() && phone.length != 10

                OutlinedTextField(
                    value = phone,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        if (digits.length <= 10) {
                            phone = digits
                        }
                    },
                    label = { Text("Contact Mobile Phone (10 Digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = isPhoneError,
                    supportingText = if (isPhoneError) {
                        { Text("Please enter a valid 10-digit number", color = MaterialTheme.colorScheme.error) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (flatNo.isNotBlank() && name.isNotBlank() && phone.length == 10) {
                                onSubmit(tower, flatNo, name, type, "+91 $phone")
                            }
                        },
                        enabled = flatNo.isNotBlank() && name.isNotBlank() && phone.length == 10,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                    ) {
                        Text("Add to Directory")
                    }
                }
            }
        }
    }
}

@Composable
fun SwatchCircle(color: Color, name: String) {
    Box(
        modifier = Modifier
            .size(14.dp)
            .background(color, CircleShape)
            .border(1.dp, Color.Gray.copy(alpha = 0.2f), CircleShape)
    )
}

@Composable
fun AddNoticeDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, Boolean) -> Unit,
    palette: CustomPalette
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isUrgent by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.15f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                Text("Post Society Broadcast Notice", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.primary)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notice Title (e.g. Water Purifier Clean)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Details & Description") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isUrgent = !isUrgent }
                ) {
                    Checkbox(
                        checked = isUrgent,
                        onCheckedChange = { isUrgent = it },
                        colors = CheckboxDefaults.colors(checkedColor = palette.error)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Mark as Urgent (Triggers red notice badge)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isUrgent) palette.error else palette.onBackground.copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = palette.onBackground.copy(alpha = 0.6f))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && content.isNotBlank()) {
                                onSubmit(title, content, isUrgent)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                    ) {
                        Text("Post Broadcast")
                    }
                }
            }
        }
    }
}

