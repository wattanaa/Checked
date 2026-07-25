package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CheckInEntity
import com.example.data.entity.EventEntity
import com.example.data.entity.StudentEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.StatCard
import com.example.viewmodel.AdminViewModel

enum class AdminTab {
    DASHBOARD,
    STUDENTS,
    EVENTS,
    CHECKINS,
    AUDIT_LOGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: AdminViewModel,
    modifier: Modifier = Modifier
) {
    val currentAdmin by viewModel.adminLoginState.collectAsState()
    val loginError by viewModel.adminLoginError.collectAsState()

    var usernameInput by remember { mutableStateOf("admin") }
    var passwordInput by remember { mutableStateOf("admin123") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (currentAdmin == null) {
            // ADMIN LOGIN FORM
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier.widthIn(max = 440.dp),
                    cornerRadius = 28.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Admin Portal",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Super Admin • Admin • Staff Access",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = usernameInput,
                            onValueChange = { usernameInput = it },
                            label = { Text("Username") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )

                        if (loginError != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = loginError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { viewModel.loginAdmin(usernameInput, passwordInput) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Sign In to Dashboard", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Demo Admin: admin / admin123 | SuperAdmin: superadmin / admin123",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // MAIN ADMIN DASHBOARD
            val admin = currentAdmin!!
            var selectedTab by remember { mutableStateOf(AdminTab.DASHBOARD) }

            val students by viewModel.allStudents.collectAsState()
            val events by viewModel.allEvents.collectAsState()
            val activeEvent by viewModel.activeEvent.collectAsState()
            val checkIns by viewModel.allCheckIns.collectAsState()
            val auditLogs by viewModel.auditLogs.collectAsState()

            var showCreateEventModal by remember { mutableStateOf(false) }
            var showManualCheckInModal by remember { mutableStateOf(false) }
            var showImportModal by remember { mutableStateOf(false) }
            var showExportModal by remember { mutableStateOf(false) }

            Column(modifier = Modifier.fillMaxSize()) {
                // Admin Top Header Navigation
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Dashboard,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Smart Event Admin Console",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "${admin.fullname} (${admin.role})",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            IconButton(onClick = { viewModel.logout() }) {
                                Icon(Icons.Default.Logout, contentDescription = "Logout", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Admin Navigation Tabs
                        ScrollableTabRow(
                            selectedTabIndex = selectedTab.ordinal,
                            edgePadding = 0.dp,
                            containerColor = Color.Transparent
                        ) {
                            Tab(
                                selected = selectedTab == AdminTab.DASHBOARD,
                                onClick = { selectedTab = AdminTab.DASHBOARD },
                                text = { Text("Dashboard") },
                                icon = { Icon(Icons.Default.Analytics, contentDescription = null) }
                            )
                            Tab(
                                selected = selectedTab == AdminTab.STUDENTS,
                                onClick = { selectedTab = AdminTab.STUDENTS },
                                text = { Text("Students (${students.size})") },
                                icon = { Icon(Icons.Default.People, contentDescription = null) }
                            )
                            Tab(
                                selected = selectedTab == AdminTab.EVENTS,
                                onClick = { selectedTab = AdminTab.EVENTS },
                                text = { Text("Events (${events.size})") },
                                icon = { Icon(Icons.Default.Event, contentDescription = null) }
                            )
                            Tab(
                                selected = selectedTab == AdminTab.CHECKINS,
                                onClick = { selectedTab = AdminTab.CHECKINS },
                                text = { Text("Check-ins (${checkIns.size})") },
                                icon = { Icon(Icons.Default.FactCheck, contentDescription = null) }
                            )
                            Tab(
                                selected = selectedTab == AdminTab.AUDIT_LOGS,
                                onClick = { selectedTab = AdminTab.AUDIT_LOGS },
                                text = { Text("Security Logs") },
                                icon = { Icon(Icons.Default.Security, contentDescription = null) }
                            )
                        }
                    }
                }

                // Tab Content Body
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp)
                ) {
                    when (selectedTab) {
                        AdminTab.DASHBOARD -> DashboardContent(
                            students = students,
                            activeEvent = activeEvent,
                            checkIns = checkIns,
                            onOpenManualCheckIn = { showManualCheckInModal = true },
                            onOpenExport = { showExportModal = true }
                        )
                        AdminTab.STUDENTS -> StudentsContent(
                            viewModel = viewModel,
                            students = students,
                            onOpenImportModal = { showImportModal = true }
                        )
                        AdminTab.EVENTS -> EventsContent(
                            events = events,
                            activeEvent = activeEvent,
                            onActivateEvent = { viewModel.activateEvent(it) },
                            onDeleteEvent = { viewModel.deleteEvent(it) },
                            onOpenCreateModal = { showCreateEventModal = true }
                        )
                        AdminTab.CHECKINS -> CheckInsContent(
                            checkIns = checkIns,
                            onUndoCheckIn = { viewModel.undoCheckIn(it) },
                            onOpenManualCheckIn = { showManualCheckInModal = true }
                        )
                        AdminTab.AUDIT_LOGS -> AuditLogsContent(auditLogs = auditLogs)
                    }
                }
            }

            // MODALS / DIALOGS
            if (showCreateEventModal) {
                CreateEventDialog(
                    onDismiss = { showCreateEventModal = false },
                    onCreate = { name, desc, loc ->
                        viewModel.createEvent(name, desc, loc)
                        showCreateEventModal = false
                    }
                )
            }

            if (showManualCheckInModal) {
                ManualCheckInDialog(
                    students = students,
                    activeEvent = activeEvent,
                    onDismiss = { showManualCheckInModal = false },
                    onCheckIn = { studentId, eventId ->
                        viewModel.manualCheckIn(studentId, eventId)
                        showManualCheckInModal = false
                    }
                )
            }

            if (showImportModal) {
                ImportStudentsDialog(
                    onDismiss = { showImportModal = false },
                    onImport = { text ->
                        viewModel.importStudents(text) { count ->
                            showImportModal = false
                        }
                    }
                )
            }

            if (showExportModal) {
                ExportReportDialog(
                    activeEvent = activeEvent,
                    csvData = viewModel.generateExportCsv(activeEvent?.id),
                    onDismiss = { showExportModal = false }
                )
            }
        }
    }
}

@Composable
fun DashboardContent(
    students: List<StudentEntity>,
    activeEvent: EventEntity?,
    checkIns: List<CheckInEntity>,
    onOpenManualCheckIn: () -> Unit,
    onOpenExport: () -> Unit
) {
    val activeEventCheckIns = checkIns.filter { it.eventId == activeEvent?.id }
    val totalStudents = students.size
    val checkedInCount = activeEventCheckIns.size
    val absentCount = (totalStudents - checkedInCount).coerceAtLeast(0)
    val lateCount = activeEventCheckIns.count { it.status == "LATE" }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("System Overview", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = "Realtime attendance analytics for ${activeEvent?.name ?: "All Events"}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onOpenManualCheckIn, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Manual Check-in", fontSize = 12.sp)
                    }

                    OutlinedButton(onClick = onOpenExport, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export CSV", fontSize = 12.sp)
                    }
                }
            }
        }

        // Stats Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Total Roster",
                        value = "$totalStudents",
                        subtitle = "Registered Students",
                        icon = Icons.Default.Groups,
                        iconTint = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Checked In",
                        value = "$checkedInCount",
                        subtitle = "${if (totalStudents > 0) (checkedInCount * 100 / totalStudents) else 0}% Attendance",
                        icon = Icons.Default.CheckCircle,
                        iconTint = Color(0xFF10B981),
                        containerColor = Color(0xFFECFDF5)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Absent",
                        value = "$absentCount",
                        subtitle = "Not Yet Scanned",
                        icon = Icons.Default.PersonOff,
                        iconTint = Color(0xFFEF4444),
                        containerColor = Color(0xFFFEF2F2)
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Late Arrivals",
                        value = "$lateCount",
                        subtitle = "After 15 min buffer",
                        icon = Icons.Default.Schedule,
                        iconTint = Color(0xFFF59E0B),
                        containerColor = Color(0xFFFFFBEB)
                    )
                }
            }
        }

        // Live Attendance Progress Bar
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Attendance Rate", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    val ratio = if (totalStudents > 0) checkedInCount.toFloat() / totalStudents else 0f
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = Color(0xFF10B981),
                        trackColor = Color.LightGray.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$checkedInCount of $totalStudents students present (${(ratio * 100).toInt()}%)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Recent Activity Feed
        item {
            Text("Recent Check-in Logs", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        items(checkIns.take(10)) { checkIn ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(checkIn.studentName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${checkIn.studentId} • ${checkIn.verificationMethod}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val sdf = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
                    Text(sdf.format(java.util.Date(checkIn.checkinTime)), fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun StudentsContent(
    viewModel: AdminViewModel,
    students: List<StudentEntity>,
    onOpenImportModal: () -> Unit
) {
    val searchQuery by viewModel.studentSearchQuery.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateStudentSearchQuery(it) },
                placeholder = { Text("Search by Student ID or Name") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Button(onClick = onOpenImportModal, shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Import Roster", fontSize = 12.sp)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(students) { student ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(student.fullname, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("ID: ${student.studentId} • Dept: ${student.department}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(student.email, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }

                        IconButton(onClick = { viewModel.deleteStudent(student.studentId) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventsContent(
    events: List<EventEntity>,
    activeEvent: EventEntity?,
    onActivateEvent: (String) -> Unit,
    onDeleteEvent: (EventEntity) -> Unit,
    onOpenCreateModal: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Event Management", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            Button(onClick = onOpenCreateModal, shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create Event", fontSize = 12.sp)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(events) { event ->
                val isActive = event.id == activeEvent?.id
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isActive) Color(0xFFF0F9FF) else MaterialTheme.colorScheme.surface,
                    border = if (isActive) androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF0284C7)) else null,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(event.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Surface(
                                shape = CircleShape,
                                color = if (isActive) Color(0xFFD1FAE5) else Color.LightGray.copy(alpha = 0.3f)
                            ) {
                                Text(
                                    text = if (isActive) "ACTIVE" else event.status,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) Color(0xFF047857) else Color.DarkGray,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(event.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("📍 Location: ${event.locationName}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!isActive) {
                                OutlinedButton(
                                    onClick = { onActivateEvent(event.id) },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Set as Active Event", fontSize = 12.sp)
                                }
                            }
                            IconButton(onClick = { onDeleteEvent(event) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CheckInsContent(
    checkIns: List<CheckInEntity>,
    onUndoCheckIn: (String) -> Unit,
    onOpenManualCheckIn: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Check-in Records", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            Button(onClick = onOpenManualCheckIn, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Manual Override", fontSize = 12.sp)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(checkIns) { checkIn ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(checkIn.studentName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("ID: ${checkIn.studentId} • Event: ${checkIn.eventName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Method: ${checkIn.verificationMethod} • Device: ${checkIn.device}", fontSize = 11.sp, color = Color.Gray)
                        }

                        IconButton(onClick = { onUndoCheckIn(checkIn.id) }) {
                            Icon(Icons.Default.Undo, contentDescription = "Undo", tint = Color(0xFFEF4444))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuditLogsContent(auditLogs: List<com.example.data.entity.AuditLogEntity>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(auditLogs) { log ->
            val sdf = remember { java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()) }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(log.action, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        Text(sdf.format(java.util.Date(log.timestamp)), fontSize = 11.sp, color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(log.details, fontSize = 12.sp)
                    Text("Actor: ${log.actor} • IP: ${log.ipAddress}", fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }
}

// DIALOGS

@Composable
fun CreateEventDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var loc by remember { mutableStateOf("Main Auditorium Room 101") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Event") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Event Name") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("Location / Room") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name, desc, loc) }
            ) {
                Text("Create Event")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ManualCheckInDialog(
    students: List<StudentEntity>,
    activeEvent: EventEntity?,
    onDismiss: () -> Unit,
    onCheckIn: (String, String) -> Unit
) {
    var selectedStudentId by remember { mutableStateOf(students.firstOrNull()?.studentId ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manual Admin Check-in") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Event: ${activeEvent?.name ?: "None"}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Select Student from Roster:")

                LazyColumn(modifier = Modifier.height(200.dp)) {
                    items(students) { student ->
                        Surface(
                            onClick = { selectedStudentId = student.studentId },
                            color = if (student.studentId == selectedStudentId) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${student.fullname} (${student.studentId})",
                                modifier = Modifier.padding(10.dp),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedStudentId.isNotBlank() && activeEvent != null) {
                        onCheckIn(selectedStudentId, activeEvent.id)
                    }
                }
            ) {
                Text("Check In Student")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ImportStudentsDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var textData by remember { mutableStateOf("660204152001, Alex Rivers, alex.r@univ.edu, Software Engineering\n660204152022, Saran Techakul, saran.t@univ.edu, Computer Science\n660204152025, Elena Rostova, elena.r@univ.edu, Data Science") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import Student Roster (CSV / Text)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Paste CSV lines or extracted PDF text (Format: StudentID, FullName, Email, Dept):", fontSize = 12.sp)
                OutlinedTextField(
                    value = textData,
                    onValueChange = { textData = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = { onImport(textData) }) {
                Text("Import Roster")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ExportReportDialog(
    activeEvent: EventEntity?,
    csvData: String,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export Check-in CSV Report") },
        text = {
            Column {
                Text("CSV Data generated for ${activeEvent?.name ?: "All Events"}:", fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = csvData,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(csvData))
                    copied = true
                }
            ) {
                Text(if (copied) "✓ Copied to Clipboard!" else "Copy CSV")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
