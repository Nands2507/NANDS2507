package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Divider
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ClassEntity
import com.example.data.StudentEntity
import com.example.data.ShiftEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AttendanceViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val allClasses by viewModel.allClasses.collectAsState()
    val selectedClass by viewModel.selectedClass.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val currentStudents by viewModel.currentStudents.collectAsState()
    val currentAttendanceRecords by viewModel.currentAttendanceRecords.collectAsState()
    val studentAttendanceRates by viewModel.studentAttendanceRates.collectAsState()
    val classStats by viewModel.classStats.collectAsState()
    val allShifts by viewModel.allShifts.collectAsState()
    val allRecordsForSelectedClass by viewModel.allRecordsForSelectedClass.collectAsState()
    var showAssignShiftForStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showEmployeeReportForStudent by remember { mutableStateOf<StudentEntity?>(null) }

    // Dialog flags
    var showAddClassDialog by remember { mutableStateOf(false) }
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Active Tab State (0 = Mark Attendance, 1 = Classes & Students, 2 = Analytics)
    var selectedTab by remember { mutableIntStateOf(0) }

    val googleSheetId by viewModel.googleSheetId.collectAsState()
    val googleWebAppUrl by viewModel.googleWebAppUrl.collectAsState()
    val googleAccessToken by viewModel.googleAccessToken.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncResult by viewModel.syncResult.collectAsState()
    val lastSyncTime by viewModel.lastSyncTime.collectAsState()

    var showGoogleSyncDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    .padding(top = 16.dp, bottom = 12.dp)
            ) {
                // App Title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HowToReg,
                            contentDescription = "App Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Shop Attendance",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }

                    // Google Sheets Sync Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { showGoogleSyncDialog = true }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("sheets_sync_top_bar_trigger")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Backup,
                            contentDescription = "Google Sheets Sync",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sync Sheets",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Class selector label and horizontal list
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SELECT DEPARTMENT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = "+ New Department",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier
                            .clickable { showAddClassDialog = true }
                            .testTag("add_class_trigger")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (allClasses.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .background(
                                MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No departments found. Add a department to begin!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp)
                    ) {
                        items(allClasses) { clazz ->
                            val isSelected = selectedClass?.id == clazz.id
                            val borderThemeColor = parseColor(clazz.colorHex)
                            val containerColor = if (isSelected) borderThemeColor else MaterialTheme.colorScheme.surface
                            val textColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

                            Card(
                                onClick = { viewModel.selectClass(clazz) },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = containerColor),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("class_card_${clazz.id}"),
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) Color.White else borderThemeColor)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = clazz.name,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = textColor
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Dashboard Navigation Bar Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Take Attendance", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.HowToReg, contentDescription = null) },
                    modifier = Modifier.testTag("tab_take_attendance")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Depts & Staff", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.People, contentDescription = null) },
                    modifier = Modifier.testTag("tab_classes_students")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Shifts", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.AccessTime, contentDescription = null) },
                    modifier = Modifier.testTag("tab_shifts")
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Analytics", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Analytics, contentDescription = null) },
                    modifier = Modifier.testTag("tab_analytics")
                )
            }

            // Central tab body container
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (selectedClass == null) {
                    // Empty state warning
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Department Selected",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please select or create a department above to start tracking attendance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { showAddClassDialog = true },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Create My First Department")
                        }
                    }
                } else {
                    val activeClass = selectedClass!!
                    when (selectedTab) {
                        0 -> MarkAttendanceView(
                            activeClass = activeClass,
                            dateStr = selectedDate,
                            students = currentStudents,
                            records = currentAttendanceRecords,
                            allShifts = allShifts,
                            onOpenCalendar = { showDatePicker = true },
                            onMark = { studentId, status -> viewModel.markAttendance(studentId, status) },
                            onUpdateCheckIn = { studentId, checkIn -> viewModel.updateCheckInTime(studentId, checkIn) },
                            onUpdateCheckOut = { studentId, checkOut -> viewModel.updateCheckOutTime(studentId, checkOut) },
                            onUpdateNotes = { studentId, notes -> viewModel.updateNotes(studentId, notes) },
                            onBulkMark = { status -> viewModel.bulkMark(status) },
                            onAddStudentTrigger = { showAddStudentDialog = true },
                            onViewReport = { showEmployeeReportForStudent = it }
                        )
                        1 -> ClassesStudentsView(
                            activeClass = activeClass,
                            students = currentStudents,
                            rates = studentAttendanceRates,
                            allShifts = allShifts,
                            onAddStudent = { showAddStudentDialog = true },
                            onDeleteStudent = { viewModel.deleteStudent(it) },
                            onDeleteClass = { viewModel.deleteClass(activeClass) },
                            onEditClass = { name, color -> viewModel.updateClass(activeClass, name, color) },
                            onAssignShift = { showAssignShiftForStudent = it },
                            onViewReport = { showEmployeeReportForStudent = it }
                        )
                        2 -> ShiftsView(
                            shifts = allShifts,
                            onAddShift = { name, timings -> viewModel.addShift(name, timings) },
                            onUpdateShift = { viewModel.updateShift(it) },
                            onDeleteShift = { viewModel.deleteShift(it) }
                        )
                        3 -> AnalyticsView(
                            activeClass = activeClass,
                            stats = classStats,
                            students = currentStudents,
                            onViewReport = { showEmployeeReportForStudent = it }
                        )
                    }
                }
            }
        }
    }

    // DatePicker Dialog
    if (showDatePicker) {
        val calendar = Calendar.getInstance()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = calendar.timeInMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            val dateStr = sdf.format(Date(selectedMillis))
                            viewModel.selectDate(dateStr)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Google Sheets Sync Dialog Trigger
    if (showGoogleSyncDialog) {
        GoogleSheetsSyncDialog(
            sheetId = googleSheetId,
            webAppUrl = googleWebAppUrl,
            accessToken = googleAccessToken,
            isSyncing = isSyncing,
            syncResult = syncResult,
            lastSyncTime = lastSyncTime,
            departmentName = selectedClass?.name ?: "Selected Department",
            onDismiss = { showGoogleSyncDialog = false },
            onSaveConfig = { sheetId, webAppUrl, token ->
                viewModel.saveGoogleSheetsConfig(sheetId, webAppUrl, token)
            },
            onSync = { useWebApp ->
                viewModel.syncSelectedClassToGoogleSheets(useWebApp)
            },
            onCreateSheet = { title ->
                viewModel.createGoogleSheet(title)
            },
            onClearResult = {
                viewModel.clearSyncResult()
            }
        )
    }

    // Add Class Dialog
    if (showAddClassDialog) {
        var className by remember { mutableStateOf("") }
        val colors = listOf("#4F46E5", "#10B981", "#EF4444", "#F59E0B", "#06B6D4", "#8B5CF6", "#F43F5E")
        var selectedColor by remember { mutableStateOf(colors[0]) }

        AlertDialog(
            onDismissRequest = { showAddClassDialog = false },
            title = { Text("Create New Department", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = className,
                        onValueChange = { className = it },
                        label = { Text("Department Name") },
                        placeholder = { Text("e.g. Sales Counter") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_class_name")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Pick Department Accent Color",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        colors.forEach { hex ->
                            val color = parseColor(hex)
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { selectedColor = hex }
                                    .padding(2.dp)
                            ) {
                                if (selectedColor == hex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.5f))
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
                        if (className.isNotBlank()) {
                            viewModel.createClass(className.trim(), selectedColor)
                            showAddClassDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_create_class")
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddClassDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add Student Dialog
    if (showAddStudentDialog) {
        var studentName by remember { mutableStateOf("") }
        var rollNumber by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var selectedShiftId by remember { mutableStateOf<Long?>(null) }
        var showShiftSelectorDialog by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddStudentDialog = false },
            title = { Text("Add New Staff Member", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        label = { Text("Staff Full Name") },
                        placeholder = { Text("e.g. Charlie Brown") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_student_name")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = rollNumber,
                        onValueChange = { rollNumber = it },
                        label = { Text("Employee ID") },
                        placeholder = { Text("e.g. EMP-01") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_student_roll")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address (Optional)") },
                        placeholder = { Text("e.g. staff@shop.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_student_email")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val chosenShift = allShifts.find { it.id == selectedShiftId }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showShiftSelectorDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Assigned Shift",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = chosenShift?.let { "${it.name} (${it.timings})" } ?: "No Shift (Unassigned)",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (chosenShift == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "Select Shift",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (studentName.isNotBlank() && rollNumber.isNotBlank()) {
                            viewModel.addStudent(studentName.trim(), rollNumber.trim(), email.trim(), selectedShiftId)
                            showAddStudentDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_add_student")
                ) {
                    Text("Add Staff Member")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddStudentDialog = false }) {
                    Text("Cancel")
                }
            }
        )

        if (showShiftSelectorDialog) {
            AlertDialog(
                onDismissRequest = { showShiftSelectorDialog = false },
                title = { Text("Select Employee Shift", fontWeight = FontWeight.Bold) },
                text = {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedShiftId = null
                                        showShiftSelectorDialog = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedShiftId == null, onClick = {
                                    selectedShiftId = null
                                    showShiftSelectorDialog = false
                                })
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("No Shift (Unassigned)", style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        items(allShifts) { shift ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedShiftId = shift.id
                                        showShiftSelectorDialog = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedShiftId == shift.id, onClick = {
                                    selectedShiftId = shift.id
                                    showShiftSelectorDialog = false
                                })
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(shift.name, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                                    Text(shift.timings, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showShiftSelectorDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }
    }

    // Direct Assign Shift Dialog
    if (showAssignShiftForStudent != null) {
        val student = showAssignShiftForStudent!!
        var tempShiftId by remember(student) { mutableStateOf(student.shiftId) }

        AlertDialog(
            onDismissRequest = { showAssignShiftForStudent = null },
            title = { Text("Assign Shift for ${student.name}", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { tempShiftId = null }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = tempShiftId == null, onClick = { tempShiftId = null })
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("No Shift (Unassigned)", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    items(allShifts) { shift ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { tempShiftId = shift.id }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = tempShiftId == shift.id, onClick = { tempShiftId = shift.id })
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(shift.name, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                                Text(shift.timings, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateStudentShift(student, tempShiftId)
                        showAssignShiftForStudent = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAssignShiftForStudent = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showEmployeeReportForStudent != null && selectedClass != null) {
        EmployeeMonthlyReportDialog(
            student = showEmployeeReportForStudent!!,
            activeClass = selectedClass!!,
            allStudents = currentStudents,
            records = allRecordsForSelectedClass,
            allShifts = allShifts,
            onDismiss = { showEmployeeReportForStudent = null },
            onSelectStudent = { showEmployeeReportForStudent = it }
        )
    }
}

@Composable
fun MarkAttendanceView(
    activeClass: ClassEntity,
    dateStr: String,
    students: List<StudentEntity>,
    records: List<com.example.data.AttendanceRecordEntity> = emptyList(),
    allShifts: List<ShiftEntity> = emptyList(),
    onOpenCalendar: () -> Unit,
    onMark: (Long, String) -> Unit,
    onUpdateCheckIn: (Long, String) -> Unit,
    onUpdateCheckOut: (Long, String) -> Unit,
    onUpdateNotes: (Long, String) -> Unit,
    onBulkMark: (String) -> Unit,
    onAddStudentTrigger: () -> Unit,
    onViewReport: (StudentEntity) -> Unit = {}
) {
    val recordsList = records

    // State for Time Edit Dialog
    var showTimeDialogForStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var editIsCheckIn by remember { mutableStateOf(true) } // true: Check-In, false: Check-Out
    var customTimeValue by remember { mutableStateOf("") }

    // State for Remarks Dialog
    var showRemarksDialogForStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var customRemarksValue by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Active Date Selector Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Select Date",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Attendance Date",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = AttendanceViewModel.formatDisplayDate(dateStr),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                IconButton(
                    onClick = onOpenCalendar,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                        .size(40.dp)
                        .testTag("calendar_trigger")
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Pick Calendar Date",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (students.isEmpty()) {
            // Empty state placeholder
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No Staff Members Added",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Add staff members to this department first so you can track their daily attendance and work hours.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onAddStudentTrigger, shape = RoundedCornerShape(8.dp)) {
                    Text("+ Add Staff Member")
                }
            }
        } else {
            // Bulk quick selectors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onBulkMark("PRESENT") },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2E7D32)),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("bulk_present_btn"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("All Present", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { onBulkMark("ABSENT") },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("bulk_absent_btn"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("All Absent", fontWeight = FontWeight.Bold)
                }
            }

            // Student daily marking list
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(students) { student ->
                    val record = recordsList.find { it.studentId == student.id }
                    val status = record?.status ?: "UNMARKED"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Dynamic letter badge representing initials
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(parseColor(activeClass.colorHex).copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = student.name.take(1).uppercase(Locale.getDefault()),
                                            color = parseColor(activeClass.colorHex),
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Emp ID: ${student.rollNumber}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            val studentShift = allShifts.find { it.id == student.shiftId }
                                            if (studentShift != null) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "•  ⏰ ${studentShift.name}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }

                                    IconButton(
                                        onClick = { onViewReport(student) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .testTag("employee_report_mark_${student.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Assessment,
                                            contentDescription = "Full Employee Monthly Report",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // Present, Absent, Half-Day Selector row
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    AttendanceButton(
                                        label = "P",
                                        activeColor = Color(0xFF2E7D32),
                                        isActive = status == "PRESENT",
                                        onClick = { onMark(student.id, "PRESENT") },
                                        modifier = Modifier.testTag("mark_p_${student.id}")
                                    )

                                    AttendanceButton(
                                        label = "A",
                                        activeColor = Color(0xFFC62828),
                                        isActive = status == "ABSENT",
                                        onClick = { onMark(student.id, "ABSENT") },
                                        modifier = Modifier.testTag("mark_a_${student.id}")
                                    )

                                    AttendanceButton(
                                        label = "HD",
                                        activeColor = Color(0xFFEF6C00),
                                        isActive = status == "HALF-DAY",
                                        onClick = { onMark(student.id, "HALF-DAY") },
                                        modifier = Modifier.testTag("mark_hd_${student.id}")
                                    )
                                }
                            }

                            // Show Incoming and Outgoing Times if marked Present/Half-Day
                            if (status == "PRESENT" || status == "HALF-DAY") {
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Check-In (Incoming) Box
                                    val checkInVal = record?.checkInTime ?: ""
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                            .clickable {
                                                showTimeDialogForStudent = student
                                                editIsCheckIn = true
                                                customTimeValue = checkInVal.ifBlank { getCurrentTimeString() }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Login,
                                            contentDescription = "Incoming Time",
                                            tint = Color(0xFF2E7D32),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text("Incoming", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = checkInVal.ifBlank { "Tap to log" },
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (checkInVal.isBlank()) FontWeight.Normal else FontWeight.Bold),
                                                color = if (checkInVal.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    // Check-Out (Outgoing) Box
                                    val checkOutVal = record?.checkOutTime ?: ""
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                            .clickable {
                                                showTimeDialogForStudent = student
                                                editIsCheckIn = false
                                                customTimeValue = checkOutVal.ifBlank { getCurrentTimeString() }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Logout,
                                            contentDescription = "Outgoing Time",
                                            tint = Color(0xFFC62828),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text("Outgoing", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = checkOutVal.ifBlank { "Tap to log" },
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (checkOutVal.isBlank()) FontWeight.Normal else FontWeight.Bold),
                                                color = if (checkOutVal.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    // Display Hours Worked
                                    val workDuration = calculateHours(checkInVal, checkOutVal)
                                    if (workDuration.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer)
                                                .padding(horizontal = 8.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(Icons.Default.AccessTime, contentDescription = "Work hours", modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                                Text(
                                                    text = workDuration,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (status != "UNMARKED") {
                                val notesVal = record?.notes ?: ""
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                        .clickable {
                                            showRemarksDialogForStudent = student
                                            customRemarksValue = notesVal
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EditNote,
                                        contentDescription = "Remarks",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Remarks / Notes",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = notesVal.ifBlank { "Tap to add remarks..." },
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (notesVal.isBlank()) FontWeight.Normal else FontWeight.Bold
                                            ),
                                            color = if (notesVal.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (notesVal.isNotEmpty()) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Remarks",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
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
    }

    // Time Edit Dialog
    if (showTimeDialogForStudent != null) {
        val student = showTimeDialogForStudent!!
        val context = LocalContext.current
        AlertDialog(
            onDismissRequest = { showTimeDialogForStudent = null },
            title = {
                Text(
                    text = if (editIsCheckIn) "Log Incoming Time" else "Log Outgoing Time",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Set time for ${student.name} (${student.rollNumber})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showTimePickerDialog(context, customTimeValue) { selectedTime ->
                                    customTimeValue = selectedTime
                                }
                            }
                    ) {
                        OutlinedTextField(
                            value = customTimeValue,
                            onValueChange = {},
                            label = { Text("Time (e.g. 09:00 AM)") },
                            placeholder = { Text("hh:mm AM/PM") },
                            singleLine = true,
                            readOnly = true,
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledTrailingIconColor = MaterialTheme.colorScheme.primary
                            ),
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = "Pick time",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Quick Presets",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick buttons row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = if (editIsCheckIn) {
                            listOf("09:00 AM", "09:30 AM", "10:00 AM")
                        } else {
                            listOf("05:00 PM", "06:00 PM", "07:00 PM")
                        }

                        // Preset: "Now" button
                        Button(
                            onClick = { customTimeValue = getCurrentTimeString() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text("Now", fontSize = 11.sp, maxLines = 1)
                        }

                        presets.forEach { preset ->
                            Button(
                                onClick = { customTimeValue = preset },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(preset.replace(" ", "\n"), fontSize = 11.sp, maxLines = 2, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editIsCheckIn) {
                            onUpdateCheckIn(student.id, customTimeValue.trim())
                        } else {
                            onUpdateCheckOut(student.id, customTimeValue.trim())
                        }
                        showTimeDialogForStudent = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showTimeDialogForStudent = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Remarks Edit Dialog
    if (showRemarksDialogForStudent != null) {
        val student = showRemarksDialogForStudent!!
        AlertDialog(
            onDismissRequest = { showRemarksDialogForStudent = null },
            title = {
                Text(
                    text = "Add/Edit Remarks",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Remarks/Notes for ${student.name} (${student.rollNumber})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = customRemarksValue,
                        onValueChange = { customRemarksValue = it },
                        label = { Text("Remarks / Notes") },
                        placeholder = { Text("e.g. Late by 15 mins, on medical leave, etc.") },
                        singleLine = false,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_remarks_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateNotes(student.id, customRemarksValue.trim())
                        showRemarksDialogForStudent = null
                    },
                    modifier = Modifier.testTag("submit_remarks")
                ) {
                    Text("Save Remarks")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemarksDialogForStudent = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AttendanceButton(
    label: String,
    activeColor: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isActive) activeColor else MaterialTheme.colorScheme.surfaceVariant,
        label = "bgColorAnimation"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "contentColorAnimation"
    )

    Box(
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = contentColor,
            fontWeight = FontWeight.Black,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ClassesStudentsView(
    activeClass: ClassEntity,
    students: List<StudentEntity>,
    rates: Map<Long, Double>,
    allShifts: List<ShiftEntity>,
    onAddStudent: () -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onDeleteClass: () -> Unit,
    onEditClass: (newName: String, newColorHex: String) -> Unit,
    onAssignShift: (StudentEntity) -> Unit,
    onViewReport: (StudentEntity) -> Unit = {}
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Class Control Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active Department Group",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = activeClass.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = parseColor(activeClass.colorHex)
                        )
                    }

                    Row {
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("edit_class_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Department",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_class_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Department",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Student Enrollment Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DEPARTMENT STAFF (${students.size})",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onAddStudent,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = parseColor(activeClass.colorHex)),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("add_student_trigger")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Staff", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (students.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No staff members added to this department yet.\nTap 'Add Staff' to begin.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(students) { student ->
                    val rate = rates[student.id] ?: -1.0
                    val rateColor = when {
                        rate == -1.0 -> MaterialTheme.colorScheme.onSurfaceVariant
                        rate < 75.0 -> Color(0xFFC62828) // Warning red
                        else -> Color(0xFF2E7D32) // Healthy green
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = parseColor(activeClass.colorHex).copy(alpha = 0.7f),
                                    modifier = Modifier.size(24.dp)
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Column {
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row {
                                        Text(
                                            text = "Emp ID: ${student.rollNumber}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (student.email.isNotBlank()) {
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Icon(
                                                imageVector = Icons.Default.Email,
                                                contentDescription = null,
                                                modifier = Modifier.size(12.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = student.email,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val studentShift = allShifts.find { it.id == student.shiftId }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                            .clickable { onAssignShift(student) }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = "Shift",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = studentShift?.let { "${it.name} (${it.timings})" } ?: "No Shift (Tap to assign)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                 // Attendance rate badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(rateColor.copy(alpha = 0.12f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (rate == -1.0) "No Record" else "${rate.toInt()}% Avg",
                                        color = rateColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                IconButton(
                                    onClick = { onViewReport(student) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("employee_report_btn_${student.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Assessment,
                                        contentDescription = "Full Monthly Report",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { onDeleteStudent(student) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove Staff",
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Class delete confirmation dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Department?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to permanently delete '${activeClass.name}'? This will erase all staff members and historical attendance records under this department. This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteClass()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Class edit dialog
    if (showEditDialog) {
        var editName by remember { mutableStateOf(activeClass.name) }
        val colors = listOf("#4F46E5", "#10B981", "#EF4444", "#F59E0B", "#06B6D4", "#8B5CF6", "#F43F5E")
        var selectedColor by remember { mutableStateOf(if (colors.contains(activeClass.colorHex)) activeClass.colorHex else colors.firstOrNull() ?: "#4F46E5") }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Department", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Department Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_edit_class_name")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Department Accent Color",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        colors.forEach { hex ->
                            val color = parseColor(hex)
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { selectedColor = hex }
                                    .padding(2.dp)
                            ) {
                                if (selectedColor.equals(hex, ignoreCase = true)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.5f))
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
                        if (editName.isNotBlank()) {
                            onEditClass(editName.trim(), selectedColor)
                            showEditDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_edit_class")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AnalyticsView(
    activeClass: ClassEntity,
    stats: ClassStats,
    students: List<StudentEntity>,
    onViewReport: (StudentEntity) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Individual Staff Monthly Detail Reports Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Assessment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Individual Staff Monthly Reports",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "View full day-by-day attendance log, in/out timings, and late time calculations for any employee in a month.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (students.isEmpty()) {
                        Text(
                            text = "No staff members in this department.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        students.forEach { student ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Emp ID: ${student.rollNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = { onViewReport(student) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .testTag("analytics_view_report_${student.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Assessment,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Full Report",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        // High level overview rate card with custom radial draw canvas
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Custom Canvas radial ring
                    Box(
                        modifier = Modifier.size(90.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val color = parseColor(activeClass.colorHex)
                        Canvas(modifier = Modifier.size(80.dp)) {
                            // Backing Track
                            drawCircle(
                                color = color.copy(alpha = 0.12f),
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                            // Filled percentage sweep arc
                            drawArc(
                                color = color,
                                startAngle = -90f,
                                sweepAngle = (stats.averageAttendanceRate / 100f * 360f).toFloat(),
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${stats.averageAttendanceRate.toInt()}%",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Rate",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Department Summary",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = activeClass.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Column {
                                Text(text = "${stats.totalStudents}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Staff", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column {
                                Text(text = "${stats.totalSessions}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(text = "Sessions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Custom horizontal state ledger bars
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Aggregated Record Metrics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val total = (stats.presentCount + stats.absentCount + stats.halfDayCount).toDouble()
                    val pPercent = if (total == 0.0) 0.0 else (stats.presentCount / total) * 100
                    val aPercent = if (total == 0.0) 0.0 else (stats.absentCount / total) * 100
                    val lPercent = if (total == 0.0) 0.0 else (stats.halfDayCount / total) * 100

                    StatBar(label = "Present", count = stats.presentCount, percentage = pPercent, color = Color(0xFF2E7D32))
                    Spacer(modifier = Modifier.height(10.dp))
                    StatBar(label = "Absent", count = stats.absentCount, percentage = aPercent, color = Color(0xFFC62828))
                    Spacer(modifier = Modifier.height(10.dp))
                    StatBar(label = "Half-Day", count = stats.halfDayCount, percentage = lPercent, color = Color(0xFFEF6C00))
                }
            }
        }

        // Low attendance risk warning banner
        if (stats.lowAttendanceStudents.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ATTENTION REQUIRED (<75% Attendance)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        stats.lowAttendanceStudents.forEach { (student, rate) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${student.name} (${student.rollNumber})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Text(
                                    text = "${rate.toInt()}%",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Excellent! No staff members have attendance below 75% at the moment.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF1B5E20)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatBar(
    label: String,
    count: Int,
    percentage: Double,
    color: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                text = "$count records (${percentage.toInt()}%)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        // Progress bar track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((percentage / 100f).toFloat())
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

// Utility function to safely parse a HEX string color
fun parseColor(colorHex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(colorHex))
    } catch (e: Exception) {
        Color(0xFF4F46E5) // Default Indigo color
    }
}

fun getCurrentTimeString(): String {
    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return sdf.format(Date())
}

fun showTimePickerDialog(
    context: android.content.Context,
    initialTimeStr: String,
    onTimeSelected: (String) -> Unit
) {
    val calendar = Calendar.getInstance()
    var hour = calendar.get(Calendar.HOUR_OF_DAY)
    var minute = calendar.get(Calendar.MINUTE)

    if (initialTimeStr.isNotBlank()) {
        try {
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val date = sdf.parse(initialTimeStr)
            if (date != null) {
                val cal = Calendar.getInstance()
                cal.time = date
                hour = cal.get(Calendar.HOUR_OF_DAY)
                minute = cal.get(Calendar.MINUTE)
            }
        } catch (e: Exception) {
            // Try fallback formats if any
            val fallbacks = listOf(
                SimpleDateFormat("h:mm a", Locale.getDefault()),
                SimpleDateFormat("HH:mm", Locale.getDefault()),
                SimpleDateFormat("H:mm", Locale.getDefault())
            )
            for (f in fallbacks) {
                try {
                    val date = f.parse(initialTimeStr)
                    if (date != null) {
                        val cal = Calendar.getInstance()
                        cal.time = date
                        hour = cal.get(Calendar.HOUR_OF_DAY)
                        minute = cal.get(Calendar.MINUTE)
                        break
                    }
                } catch (ex: Exception) {}
            }
        }
    }

    android.app.TimePickerDialog(
        context,
        { _, selectedHour, selectedMinute ->
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, selectedHour)
            cal.set(Calendar.MINUTE, selectedMinute)
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            onTimeSelected(sdf.format(cal.time))
        },
        hour,
        minute,
        false // 12-hour format
    ).show()
}

fun calculateHours(checkIn: String, checkOut: String): String {
    if (checkIn.isBlank() || checkOut.isBlank()) return ""
    val formats = listOf(
        SimpleDateFormat("hh:mm a", Locale.getDefault()),
        SimpleDateFormat("h:mm a", Locale.getDefault()),
        SimpleDateFormat("HH:mm", Locale.getDefault()),
        SimpleDateFormat("H:mm", Locale.getDefault())
    )
    
    var dateIn: Date? = null
    var dateOut: Date? = null
    
    for (f in formats) {
        try {
            if (dateIn == null) dateIn = f.parse(checkIn)
        } catch (e: Exception) {}
    }
    
    for (f in formats) {
        try {
            if (dateOut == null) dateOut = f.parse(checkOut)
        } catch (e: Exception) {}
    }
    
    if (dateIn != null && dateOut != null) {
        var diffMs = dateOut.time - dateIn.time
        if (diffMs < 0) {
            diffMs += 24 * 60 * 60 * 1000L
        }
        val hours = diffMs.toDouble() / (1000 * 60 * 60)
        return String.format(Locale.getDefault(), "%.1f hrs", hours)
    }
    return ""
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleSheetsSyncDialog(
    sheetId: String,
    webAppUrl: String,
    accessToken: String,
    isSyncing: Boolean,
    syncResult: String?,
    lastSyncTime: Long,
    departmentName: String,
    onDismiss: () -> Unit,
    onSaveConfig: (String, String, String) -> Unit,
    onSync: (useWebApp: Boolean) -> Unit,
    onCreateSheet: (title: String) -> Unit,
    onClearResult: () -> Unit
) {
    var localSheetId by remember { mutableStateOf(sheetId) }
    var localWebAppUrl by remember { mutableStateOf(webAppUrl) }
    var localAccessToken by remember { mutableStateOf(accessToken) }
    var useWebApp by remember { mutableStateOf(webAppUrl.isNotEmpty() || sheetId.isEmpty()) }

    val clipboardManager = LocalClipboardManager.current

    val appsScriptCode = """
function doPost(e) {
  var data = JSON.parse(e.postData.contents);
  var sheet = SpreadsheetApp.getActiveSpreadsheet().getActiveSheet();
  
  if (data.action === "sync_attendance") {
    if (sheet.getLastRow() === 0) {
      sheet.appendRow(["Date", "Staff Name", "Employee ID", "Status", "Check In", "Check Out", "Notes"]);
      var headerRange = sheet.getRange("A1:G1");
      headerRange.setBackground("#4F46E5");
      headerRange.setFontColor("#FFFFFF");
      headerRange.setFontWeight("bold");
    }
    
    data.records.forEach(function(r) {
      sheet.appendRow([r.date, r.staffName, r.rollNumber, r.status, r.checkIn, r.checkOut, r.notes]);
    });
    
    for (var col = 1; col <= 7; col++) {
      sheet.autoResizeColumn(col);
    }
    
    return ContentService.createTextOutput(JSON.stringify({
      status: "success",
      message: "Synced " + data.records.length + " records successfully!"
    })).setMimeType(ContentService.MimeType.JSON);
  }
}
    """.trimIndent()

    AlertDialog(
        onDismissRequest = { 
            onClearResult()
            onDismiss() 
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Backup,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Google Sheets Sync", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Synchronize local attendance logs of $departmentName directly to your Google Sheets.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    Column {
                        Text(
                            text = "SYNC METHOD",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { useWebApp = true }
                        ) {
                            RadioButton(selected = useWebApp, onClick = { useWebApp = true })
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Apps Script Web App", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text("Most robust, custom styled layout", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { useWebApp = false }
                        ) {
                            RadioButton(selected = !useWebApp, onClick = { useWebApp = false })
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Direct Google Sheets REST API", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text("Uses developer access token", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (useWebApp) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Web App URL",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            OutlinedTextField(
                                value = localWebAppUrl,
                                onValueChange = { 
                                    localWebAppUrl = it
                                    onSaveConfig(localSheetId, it, localAccessToken)
                                },
                                placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "How to set up Apps Script:",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "1. Create a blank sheet on Google Sheets.\n" +
                                           "2. Click Extensions > Apps Script.\n" +
                                           "3. Paste the provided code below.\n" +
                                           "4. Deploy > New Deployment (Type: Web App, Access: Anyone).\n" +
                                           "5. Copy and paste the Web App URL above.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "APPS SCRIPT CODE:",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                         .fillMaxWidth()
                                         .height(120.dp)
                                         .background(Color.Black.copy(alpha = 0.05f), shape = RoundedCornerShape(8.dp))
                                         .padding(8.dp)
                                ) {
                                    Text(
                                        text = appsScriptCode,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { clipboardManager.setText(AnnotatedString(appsScriptCode)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy Script", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Spreadsheet ID",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                OutlinedTextField(
                                    value = localSheetId,
                                    onValueChange = { 
                                        localSheetId = it
                                        onSaveConfig(it, localWebAppUrl, localAccessToken)
                                    },
                                    placeholder = { Text("Enter Spreadsheet ID") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "OAuth Access Token",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                OutlinedTextField(
                                    value = localAccessToken,
                                    onValueChange = { 
                                        localAccessToken = it
                                        onSaveConfig(localSheetId, localWebAppUrl, it)
                                    },
                                    placeholder = { Text("Paste Google OAuth access token") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true
                                )
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { onCreateSheet("Shop Attendance Logs") },
                                    enabled = localAccessToken.isNotEmpty() && !isSyncing,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Auto-Create Spreadsheet")
                                }
                            }
                        }
                    }
                }

                if (syncResult != null) {
                    item {
                        val isError = syncResult.contains("Error", ignoreCase = true) || syncResult.contains("Fail", ignoreCase = true)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isError) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f) 
                                                 else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isError) Icons.Default.Warning else Icons.Default.CloudDone,
                                    contentDescription = null,
                                    tint = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = syncResult,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                if (lastSyncTime > 0) {
                    item {
                        Text(
                            text = "Last synced: " + SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(lastSyncTime)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSync(useWebApp) },
                enabled = !isSyncing && (if (useWebApp) localWebAppUrl.isNotEmpty() else localSheetId.isNotEmpty() && localAccessToken.isNotEmpty()),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("sheets_sync_now_button")
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Syncing...")
                } else {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sync Now")
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = { 
                    onClearResult()
                    onDismiss() 
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Close")
            }
        }
    )
}

@Composable
fun ShiftsView(
    shifts: List<ShiftEntity>,
    onAddShift: (name: String, timings: String) -> Unit,
    onUpdateShift: (ShiftEntity) -> Unit,
    onDeleteShift: (ShiftEntity) -> Unit
) {
    var showAddShiftDialog by remember { mutableStateOf(false) }
    var editingShift by remember { mutableStateOf<ShiftEntity?>(null) }
    var shiftName by remember { mutableStateOf("") }
    var shiftTimings by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Shift Info Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Shift Configuration",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Work Shifts & Hours",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(
                        onClick = {
                            shiftName = ""
                            shiftTimings = ""
                            showAddShiftDialog = true
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("add_shift_trigger")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Shift", fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Configure work timings to assign to your department staff. These help keep track of staff rotas and scheduling.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "AVAILABLE SHIFTS (${shifts.size})",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (shifts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No custom shifts created yet.\nTap 'Add Shift' to define one.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shifts) { shift ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = shift.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Timings: ${shift.timings}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = { editingShift = shift },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Shift",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { onDeleteShift(shift) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Shift",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddShiftDialog) {
        var shiftStartTime by remember { mutableStateOf("09:00 AM") }
        var shiftEndTime by remember { mutableStateOf("05:00 PM") }
        val context = LocalContext.current

        LaunchedEffect(shiftStartTime, shiftEndTime) {
            shiftTimings = "$shiftStartTime - $shiftEndTime"
        }

        AlertDialog(
            onDismissRequest = { showAddShiftDialog = false },
            title = { Text("Add Custom Shift", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = shiftName,
                        onValueChange = { shiftName = it },
                        label = { Text("Shift Name") },
                        placeholder = { Text("e.g. Night Shift, Weekend Shift") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_shift_name")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Shift Hours (Use clock to select)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Start Time Field (Clickable)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    showTimePickerDialog(context, shiftStartTime) { selectedTime ->
                                        shiftStartTime = selectedTime
                                    }
                                }
                        ) {
                            OutlinedTextField(
                                value = shiftStartTime,
                                onValueChange = {},
                                label = { Text("Start Time") },
                                singleLine = true,
                                readOnly = true,
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledTrailingIconColor = MaterialTheme.colorScheme.primary
                                ),
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = "Pick start time",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // End Time Field (Clickable)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    showTimePickerDialog(context, shiftEndTime) { selectedTime ->
                                        shiftEndTime = selectedTime
                                    }
                                }
                        ) {
                            OutlinedTextField(
                                value = shiftEndTime,
                                onValueChange = {},
                                label = { Text("End Time") },
                                singleLine = true,
                                readOnly = true,
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledTrailingIconColor = MaterialTheme.colorScheme.primary
                                ),
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = "Pick end time",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Total Shift Timings: $shiftTimings",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (shiftName.isNotBlank() && shiftTimings.isNotBlank()) {
                            onAddShift(shiftName.trim(), shiftTimings.trim())
                            showAddShiftDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_add_shift")
                ) {
                    Text("Add Shift")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddShiftDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (editingShift != null) {
        val shift = editingShift!!
        var editName by remember(shift) { mutableStateOf(shift.name) }
        val timingsParts = shift.timings.split(" - ")
        var editStartTime by remember(shift) { mutableStateOf(timingsParts.getOrNull(0) ?: "09:00 AM") }
        var editEndTime by remember(shift) { mutableStateOf(timingsParts.getOrNull(1) ?: "05:00 PM") }
        var editTimings by remember(shift) { mutableStateOf(shift.timings) }
        val context = LocalContext.current

        LaunchedEffect(editStartTime, editEndTime) {
            editTimings = "$editStartTime - $editEndTime"
        }

        AlertDialog(
            onDismissRequest = { editingShift = null },
            title = { Text("Edit Custom Shift", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Shift Name") },
                        placeholder = { Text("e.g. Night Shift, Weekend Shift") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_shift_name")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Shift Hours (Use clock to select)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Start Time Field (Clickable)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    showTimePickerDialog(context, editStartTime) { selectedTime ->
                                        editStartTime = selectedTime
                                    }
                                }
                        ) {
                            OutlinedTextField(
                                value = editStartTime,
                                onValueChange = {},
                                label = { Text("Start Time") },
                                singleLine = true,
                                readOnly = true,
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledTrailingIconColor = MaterialTheme.colorScheme.primary
                                ),
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = "Pick start time",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // End Time Field (Clickable)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    showTimePickerDialog(context, editEndTime) { selectedTime ->
                                        editEndTime = selectedTime
                                    }
                                }
                        ) {
                            OutlinedTextField(
                                value = editEndTime,
                                onValueChange = {},
                                label = { Text("End Time") },
                                singleLine = true,
                                readOnly = true,
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledTrailingIconColor = MaterialTheme.colorScheme.primary
                                ),
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = "Pick end time",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Total Shift Timings: $editTimings",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotBlank() && editTimings.isNotBlank()) {
                            onUpdateShift(shift.copy(name = editName.trim(), timings = editTimings.trim()))
                            editingShift = null
                        }
                    },
                    modifier = Modifier.testTag("submit_edit_shift")
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingShift = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Data holder for monthly report rows
data class DailyReportRow(
    val dayNumber: Int,
    val dateString: String,
    val dayOfWeek: String,
    val displayDate: String,
    val isWeekend: Boolean,
    val status: String,
    val checkInTime: String,
    val checkOutTime: String,
    val lateMinutes: Int,
    val lateTimeString: String,
    val notes: String
)

fun parseTimeToMinutes(timeStr: String): Int? {
    if (timeStr.isBlank()) return null
    return try {
        val cleanStr = timeStr.trim().uppercase(Locale.US)
        val sdf12 = SimpleDateFormat("hh:mm a", Locale.US)
        val date = try {
            sdf12.parse(cleanStr)
        } catch (e: Exception) {
            val sdf24 = SimpleDateFormat("HH:mm", Locale.US)
            try { sdf24.parse(cleanStr) } catch (e2: Exception) { null }
        }
        if (date != null) {
            val cal = Calendar.getInstance()
            cal.time = date
            cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        } else null
    } catch (e: Exception) {
        null
    }
}

fun calculateLateTime(checkInTime: String, status: String, cutoffHour: Int = 9, cutoffMinute: Int = 30): Pair<Int, String> {
    if (status == "ABSENT" || checkInTime.isBlank()) {
        return Pair(0, "-")
    }
    val checkInMins = parseTimeToMinutes(checkInTime) ?: return Pair(0, "-")
    val cutoffMins = cutoffHour * 60 + cutoffMinute // 9:30 AM = 570 mins

    if (checkInMins > cutoffMins) {
        val diffMins = checkInMins - cutoffMins
        val hrs = diffMins / 60
        val mins = diffMins % 60
        val lateStr = when {
            hrs > 0 && mins > 0 -> "${hrs}h ${mins}m late"
            hrs > 0 -> "${hrs}h late"
            else -> "${mins}m late"
        }
        return Pair(diffMins, lateStr)
    }
    return Pair(0, "-")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeMonthlyReportDialog(
    student: StudentEntity,
    activeClass: ClassEntity,
    allStudents: List<StudentEntity>,
    records: List<com.example.data.AttendanceRecordEntity>,
    allShifts: List<ShiftEntity>,
    onDismiss: () -> Unit,
    onSelectStudent: (StudentEntity) -> Unit
) {
    var selectedStudent by remember(student) { mutableStateOf(student) }
    val calendar = remember { Calendar.getInstance() }
    var currentYear by remember { mutableIntStateOf(calendar.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableIntStateOf(calendar.get(Calendar.MONTH) + 1) }

    var showStudentDropdown by remember { mutableStateOf(false) }
    var copyNoticeMessage by remember { mutableStateOf<String?>(null) }
    val clipboardManager = LocalClipboardManager.current

    val monthNames = remember {
        listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    }

    val daysInMonth = remember(currentYear, currentMonth, selectedStudent, records) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, currentYear)
        cal.set(Calendar.MONTH, currentMonth - 1)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val sdfDateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val sdfDayName = SimpleDateFormat("EEE", Locale.US)

        val list = mutableListOf<DailyReportRow>()
        val studentRecs = records.filter { it.studentId == selectedStudent.id }

        for (day in 1..maxDays) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val dateStr = sdfDateKey.format(cal.time)
            val dayName = sdfDayName.format(cal.time)
            val displayDate = String.format(Locale.US, "%02d %s (%s)", day, monthNames[currentMonth - 1].take(3), dayName)
            val isWeekend = dayName == "Sat" || dayName == "Sun"

            val record = studentRecs.find { it.dateString == dateStr }
            val status = record?.status ?: if (isWeekend) "OFF (WEEKEND)" else "NO RECORD"
            val inTime = record?.checkInTime ?: ""
            val outTime = record?.checkOutTime ?: ""
            val notes = record?.notes ?: ""

            val (lateMins, lateStr) = calculateLateTime(inTime, status)

            list.add(
                DailyReportRow(
                    dayNumber = day,
                    dateString = dateStr,
                    dayOfWeek = dayName,
                    displayDate = displayDate,
                    isWeekend = isWeekend,
                    status = status,
                    checkInTime = inTime,
                    checkOutTime = outTime,
                    lateMinutes = lateMins,
                    lateTimeString = lateStr,
                    notes = notes
                )
            )
        }
        list
    }

    val totalDays = daysInMonth.size
    val presentCount = daysInMonth.count { it.status == "PRESENT" }
    val halfDayCount = daysInMonth.count { it.status == "HALF-DAY" }
    val absentCount = daysInMonth.count { it.status == "ABSENT" }
    val offCount = daysInMonth.count { it.status == "OFF (WEEKEND)" || it.status == "NO RECORD" }
    val lateDaysCount = daysInMonth.count { it.lateMinutes > 0 }
    val totalLateMinutes = daysInMonth.sumOf { it.lateMinutes }

    val lateHrs = totalLateMinutes / 60
    val lateMins = totalLateMinutes % 60
    val formattedTotalLate = when {
        lateHrs > 0 && lateMins > 0 -> "${lateHrs}h ${lateMins}m"
        lateHrs > 0 -> "${lateHrs}h"
        lateMins > 0 -> "${lateMins}m"
        else -> "0m"
    }

    val studentShift = allShifts.find { it.id == selectedStudent.shiftId }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth(0.98f)
            .heightIn(max = 720.dp),
        title = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MONTHLY ATTENDANCE REPORT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showStudentDropdown = true }
                                    .padding(vertical = 2.dp)
                            ) {
                                Text(
                                    text = selectedStudent.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Select Staff",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            DropdownMenu(
                                expanded = showStudentDropdown,
                                onDismissRequest = { showStudentDropdown = false }
                            ) {
                                allStudents.forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text("${st.name} (${st.rollNumber})") },
                                        onClick = {
                                            selectedStudent = st
                                            onSelectStudent(st)
                                            showStudentDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Emp ID: ${selectedStudent.rollNumber} • Dept: ${activeClass.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (studentShift != null) {
                    Text(
                        text = "Shift: ${studentShift.name} (${studentShift.timings})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Month & Year Navigator
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (currentMonth == 1) {
                                    currentMonth = 12
                                    currentYear--
                                } else {
                                    currentMonth--
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                        }

                        Text(
                            text = "${monthNames[currentMonth - 1]} $currentYear",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        IconButton(
                            onClick = {
                                if (currentMonth == 12) {
                                    currentMonth = 1
                                    currentYear++
                                } else {
                                    currentMonth++
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next Month")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Monthly Summary Stat Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReportStatChip(
                        label = "Present",
                        value = "$presentCount",
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.weight(1f)
                    )
                    ReportStatChip(
                        label = "Half-Day",
                        value = "$halfDayCount",
                        color = Color(0xFFEF6C00),
                        modifier = Modifier.weight(1f)
                    )
                    ReportStatChip(
                        label = "Absent",
                        value = "$absentCount",
                        color = Color(0xFFC62828),
                        modifier = Modifier.weight(1f)
                    )
                    ReportStatChip(
                        label = "Late Days",
                        value = if (lateDaysCount > 0) "$lateDaysCount ($formattedTotalLate)" else "0",
                        color = Color(0xFF6A1B9A),
                        modifier = Modifier.weight(1.3f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (copyNoticeMessage != null) {
                    Text(
                        text = copyNoticeMessage!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                // Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("DATE", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1.2f))
                    Text("STATUS", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    Text("IN TIME", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    Text("OUT TIME", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    Text("LATE TIME", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1.1f))
                }

                Divider()

                // Daily Breakdown Ledger List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(daysInMonth) { row ->
                        val rowBg = when {
                            row.status == "PRESENT" -> Color(0xFFE8F5E9)
                            row.status == "HALF-DAY" -> Color(0xFFFFF3E0)
                            row.status == "ABSENT" -> Color(0xFFFFEBEE)
                            row.isWeekend -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            else -> MaterialTheme.colorScheme.surface
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg, shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Date
                            Text(
                                text = row.displayDate,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1.2f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Status badge
                            Box(modifier = Modifier.weight(1f)) {
                                val (statusColor, statusBg) = when (row.status) {
                                    "PRESENT" -> Pair(Color(0xFF2E7D32), Color(0xFFC8E6C9))
                                    "HALF-DAY" -> Pair(Color(0xFFE65100), Color(0xFFFFE0B2))
                                    "ABSENT" -> Pair(Color(0xFFC62828), Color(0xFFFFCDD2))
                                    else -> Pair(MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(statusBg)
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = row.status,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    )
                                }
                            }

                            // In Time
                            Text(
                                text = row.checkInTime.ifEmpty { "-" },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (row.checkInTime.isNotEmpty()) FontWeight.Bold else FontWeight.Normal
                                ),
                                fontSize = 10.sp,
                                modifier = Modifier.weight(1f)
                            )

                            // Out Time
                            Text(
                                text = row.checkOutTime.ifEmpty { "-" },
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 10.sp,
                                modifier = Modifier.weight(1f)
                            )

                            // Late Time Column (Rule: InTime - 09:30 AM if check in > 09:30 AM)
                            Box(modifier = Modifier.weight(1.1f)) {
                                if (row.lateMinutes > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFFCE4EC))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = row.lateTimeString,
                                            color = Color(0xFFC2185B),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "-",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val reportText = buildString {
                        appendLine("========================================")
                        appendLine("EMPLOYEE MONTHLY ATTENDANCE REPORT")
                        appendLine("========================================")
                        appendLine("Employee Name : ${selectedStudent.name}")
                        appendLine("Emp ID / Roll : ${selectedStudent.rollNumber}")
                        appendLine("Department    : ${activeClass.name}")
                        if (studentShift != null) {
                            appendLine("Shift         : ${studentShift.name} (${studentShift.timings})")
                        }
                        appendLine("Month / Year  : ${monthNames[currentMonth - 1]} $currentYear")
                        appendLine("----------------------------------------")
                        appendLine("SUMMARY:")
                        appendLine("- Total Days  : $totalDays")
                        appendLine("- Present     : $presentCount")
                        appendLine("- Half-Days   : $halfDayCount")
                        appendLine("- Absent      : $absentCount")
                        appendLine("- Off/Unmarked: $offCount")
                        appendLine("- Late Days   : $lateDaysCount ($formattedTotalLate total late)")
                        appendLine("========================================")
                        appendLine(String.format(Locale.US, "%-15s | %-10s | %-9s | %-9s | %-10s", "DATE", "STATUS", "IN TIME", "OUT TIME", "LATE TIME"))
                        appendLine("------------------------------------------------------------------------")
                        daysInMonth.forEach { r ->
                            appendLine(String.format(Locale.US, "%-15s | %-10s | %-9s | %-9s | %-10s", r.displayDate, r.status, r.checkInTime.ifEmpty { "-" }, r.checkOutTime.ifEmpty { "-" }, r.lateTimeString))
                        }
                        appendLine("========================================")
                    }

                    clipboardManager.setText(AnnotatedString(reportText))
                    copyNoticeMessage = "Report copied to clipboard!"
                },
                modifier = Modifier.testTag("copy_monthly_report_btn")
            ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy Full Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun ReportStatChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontWeight = FontWeight.Black, fontSize = 12.sp, color = color)
            Text(text = label, fontSize = 9.sp, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
