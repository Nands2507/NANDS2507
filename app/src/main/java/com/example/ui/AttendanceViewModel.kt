package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceDatabase
import com.example.data.AttendanceRecordEntity
import com.example.data.AttendanceRepository
import com.example.data.ClassEntity
import com.example.data.StudentEntity
import com.example.data.ShiftEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ClassStats(
    val totalStudents: Int,
    val totalSessions: Int,
    val averageAttendanceRate: Double,
    val presentCount: Int,
    val absentCount: Int,
    val halfDayCount: Int,
    val lowAttendanceStudents: List<Pair<StudentEntity, Double>> // Students with < 75% attendance
)

class AttendanceViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AttendanceDatabase.getDatabase(application)
    private val repository = AttendanceRepository(
        database.classDao(),
        database.studentDao(),
        database.attendanceRecordDao(),
        database.shiftDao()
    )

    private val sharedPrefs = application.getSharedPreferences("google_sheets_pref", Context.MODE_PRIVATE)

    private val _googleSheetId = MutableStateFlow(sharedPrefs.getString("google_sheet_id", "") ?: "")
    val googleSheetId: StateFlow<String> = _googleSheetId.asStateFlow()

    private val _googleWebAppUrl = MutableStateFlow(sharedPrefs.getString("google_webapp_url", "") ?: "")
    val googleWebAppUrl: StateFlow<String> = _googleWebAppUrl.asStateFlow()

    private val _googleAccessToken = MutableStateFlow(sharedPrefs.getString("google_access_token", "") ?: "")
    val googleAccessToken: StateFlow<String> = _googleAccessToken.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncResult = MutableStateFlow<String?>(null)
    val syncResult: StateFlow<String?> = _syncResult.asStateFlow()

    private val _lastSyncTime = MutableStateFlow(sharedPrefs.getLong("last_sync_time", 0L))
    val lastSyncTime: StateFlow<Long> = _lastSyncTime.asStateFlow()

    val allClasses: StateFlow<List<ClassEntity>> = repository.allClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allShifts: StateFlow<List<ShiftEntity>> = repository.allShifts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedClass = MutableStateFlow<ClassEntity?>(null)
    val selectedClass: StateFlow<ClassEntity?> = _selectedClass.asStateFlow()

    private val _selectedDate = MutableStateFlow(getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Students in the selected class
    val currentStudents: StateFlow<List<StudentEntity>> = _selectedClass
        .flatMapLatest { clazz ->
            if (clazz == null) flowOf(emptyList())
            else repository.getStudentsByClass(clazz.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Attendance records for the selected class and selected date
    val currentAttendanceRecords: StateFlow<List<AttendanceRecordEntity>> = combine(
        _selectedClass, _selectedDate
    ) { clazz, date ->
        clazz to date
    }.flatMapLatest { (clazz, date) ->
        if (clazz == null) flowOf(emptyList())
        else repository.getRecordsByDate(clazz.id, date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All attendance records for the selected class (for stats)
    val allRecordsForSelectedClass: StateFlow<List<AttendanceRecordEntity>> = _selectedClass
        .flatMapLatest { clazz ->
            if (clazz == null) flowOf(emptyList())
            else repository.getAllRecordsByClass(clazz.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Attendance rates for each student in the selected class
    val studentAttendanceRates: StateFlow<Map<Long, Double>> = combine(
        currentStudents, allRecordsForSelectedClass
    ) { students, records ->
        val rates = mutableMapOf<Long, Double>()
        students.forEach { student ->
            val studentRecords = records.filter { it.studentId == student.id }
            if (studentRecords.isEmpty()) {
                rates[student.id] = -1.0 // No records yet
            } else {
                val presentOrHalfDay = studentRecords.count { it.status == "PRESENT" || it.status == "HALF-DAY" }
                rates[student.id] = (presentOrHalfDay.toDouble() / studentRecords.size.toDouble()) * 100.0
            }
        }
        rates
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Statistics summary for the selected class
    val classStats: StateFlow<ClassStats> = combine(
        currentStudents, allRecordsForSelectedClass
    ) { students, records ->
        if (students.isEmpty()) {
            return@combine ClassStats(0, 0, 0.0, 0, 0, 0, emptyList())
        }

        val totalStudents = students.size
        // Unique dates in records represent the total sessions held
        val totalSessions = records.map { it.dateString }.distinct().size

        val totalRecordsCount = records.size
        val presentCount = records.count { it.status == "PRESENT" }
        val absentCount = records.count { it.status == "ABSENT" }
        val halfDayCount = records.count { it.status == "HALF-DAY" }

        val averageAttendanceRate = if (totalRecordsCount == 0) 100.0 else {
            val presentOrHalfDay = presentCount + halfDayCount
            (presentOrHalfDay.toDouble() / totalRecordsCount.toDouble()) * 100.0
        }

        // Calculate rates per student to find those needing critical attention (< 75%)
        val lowAttendance = mutableListOf<Pair<StudentEntity, Double>>()
        students.forEach { student ->
            val studentRecords = records.filter { it.studentId == student.id }
            if (studentRecords.isNotEmpty()) {
                val presentOrHalfDay = studentRecords.count { it.status == "PRESENT" || it.status == "HALF-DAY" }
                val rate = (presentOrHalfDay.toDouble() / studentRecords.size.toDouble()) * 100.0
                if (rate < 75.0) {
                    lowAttendance.add(student to rate)
                }
            }
        }

        ClassStats(
            totalStudents = totalStudents,
            totalSessions = totalSessions,
            averageAttendanceRate = averageAttendanceRate,
            presentCount = presentCount,
            absentCount = absentCount,
            halfDayCount = halfDayCount,
            lowAttendanceStudents = lowAttendance.sortedBy { it.second }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ClassStats(0, 0, 0.0, 0, 0, 0, emptyList()))

    init {
        viewModelScope.launch {
            // Observe allClasses to handle empty state populate and auto-selection
            repository.allClasses.collect { classes ->
                if (classes.isEmpty()) {
                    prepopulateDatabase()
                } else if (_selectedClass.value == null) {
                    _selectedClass.value = classes.firstOrNull()
                }
            }
        }
    }

    fun selectClass(classEntity: ClassEntity) {
        _selectedClass.value = classEntity
    }

    fun selectDate(dateString: String) {
        _selectedDate.value = dateString
    }

    fun createClass(name: String, colorHex: String) {
        viewModelScope.launch {
            val newClass = ClassEntity(name = name, colorHex = colorHex)
            val newId = repository.insertClass(newClass)
            _selectedClass.value = newClass.copy(id = newId)
        }
    }

    fun updateClass(classEntity: ClassEntity, newName: String, newColorHex: String) {
        viewModelScope.launch {
            val updatedClass = classEntity.copy(name = newName, colorHex = newColorHex)
            repository.insertClass(updatedClass)
            if (_selectedClass.value?.id == classEntity.id) {
                _selectedClass.value = updatedClass
            }
        }
    }

    fun deleteClass(classEntity: ClassEntity) {
        viewModelScope.launch {
            repository.deleteClass(classEntity)
            _selectedClass.value = repository.allClasses.stateIn(this).value.firstOrNull()
        }
    }

    fun addStudent(name: String, rollNumber: String, email: String, shiftId: Long? = null) {
        val activeClass = _selectedClass.value ?: return
        viewModelScope.launch {
            val newStudent = StudentEntity(
                classId = activeClass.id,
                name = name,
                rollNumber = rollNumber,
                email = email,
                shiftId = shiftId
            )
            repository.insertStudent(newStudent)
        }
    }

    fun deleteStudent(studentEntity: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(studentEntity)
        }
    }

    fun addShift(name: String, timings: String) {
        viewModelScope.launch {
            repository.insertShift(ShiftEntity(name = name, timings = timings))
        }
    }

    fun updateShift(shift: ShiftEntity) {
        viewModelScope.launch {
            repository.insertShift(shift)
        }
    }

    fun deleteShift(shift: ShiftEntity) {
        viewModelScope.launch {
            repository.deleteShift(shift)
        }
    }

    fun updateStudentShift(student: StudentEntity, shiftId: Long?) {
        viewModelScope.launch {
            repository.insertStudent(student.copy(shiftId = shiftId))
        }
    }

    fun markAttendance(studentId: Long, status: String, checkInTime: String = "", checkOutTime: String = "", notes: String = "") {
        val activeClass = _selectedClass.value ?: return
        val activeDate = _selectedDate.value
        viewModelScope.launch {
            val existing = repository.getRecordsByDateList(activeClass.id, activeDate)
            val record = existing.find { it.studentId == studentId }
            val newRecord = if (record != null) {
                record.copy(
                    status = status,
                    checkInTime = if (status == "ABSENT") "" else if (checkInTime.isNotEmpty()) checkInTime else record.checkInTime,
                    checkOutTime = if (status == "ABSENT") "" else if (checkOutTime.isNotEmpty()) checkOutTime else record.checkOutTime,
                    notes = notes,
                    timestamp = System.currentTimeMillis()
                )
            } else {
                AttendanceRecordEntity(
                    studentId = studentId,
                    classId = activeClass.id,
                    dateString = activeDate,
                    status = status,
                    checkInTime = if (status == "ABSENT") "" else checkInTime,
                    checkOutTime = if (status == "ABSENT") "" else checkOutTime,
                    notes = notes
                )
            }
            repository.insertRecord(newRecord)
        }
    }

    fun updateCheckInTime(studentId: Long, checkIn: String) {
        val activeClass = _selectedClass.value ?: return
        val activeDate = _selectedDate.value
        viewModelScope.launch {
            val existing = repository.getRecordsByDateList(activeClass.id, activeDate)
            val record = existing.find { it.studentId == studentId }
            val newRecord = if (record != null) {
                record.copy(
                    status = if (record.status == "ABSENT" || record.status == "UNMARKED") "PRESENT" else record.status,
                    checkInTime = checkIn,
                    timestamp = System.currentTimeMillis()
                )
            } else {
                AttendanceRecordEntity(
                    studentId = studentId,
                    classId = activeClass.id,
                    dateString = activeDate,
                    status = "PRESENT",
                    checkInTime = checkIn
                )
            }
            repository.insertRecord(newRecord)
        }
    }

    fun updateCheckOutTime(studentId: Long, checkOut: String) {
        val activeClass = _selectedClass.value ?: return
        val activeDate = _selectedDate.value
        viewModelScope.launch {
            val existing = repository.getRecordsByDateList(activeClass.id, activeDate)
            val record = existing.find { it.studentId == studentId }
            val newRecord = if (record != null) {
                record.copy(
                    status = if (record.status == "ABSENT" || record.status == "UNMARKED") "PRESENT" else record.status,
                    checkOutTime = checkOut,
                    timestamp = System.currentTimeMillis()
                )
            } else {
                AttendanceRecordEntity(
                    studentId = studentId,
                    classId = activeClass.id,
                    dateString = activeDate,
                    status = "PRESENT",
                    checkOutTime = checkOut
                )
            }
            repository.insertRecord(newRecord)
        }
    }

    fun updateNotes(studentId: Long, notes: String) {
        val activeClass = _selectedClass.value ?: return
        val activeDate = _selectedDate.value
        viewModelScope.launch {
            val existing = repository.getRecordsByDateList(activeClass.id, activeDate)
            val record = existing.find { it.studentId == studentId }
            val newRecord = if (record != null) {
                record.copy(
                    notes = notes,
                    timestamp = System.currentTimeMillis()
                )
            } else {
                AttendanceRecordEntity(
                    studentId = studentId,
                    classId = activeClass.id,
                    dateString = activeDate,
                    status = "PRESENT",
                    notes = notes
                )
            }
            repository.insertRecord(newRecord)
        }
    }

    fun bulkMark(status: String) {
        val activeClass = _selectedClass.value ?: return
        val activeDate = _selectedDate.value
        viewModelScope.launch {
            val studentsList = repository.getStudentsByClassList(activeClass.id)
            val existing = repository.getRecordsByDateList(activeClass.id, activeDate)
            val newRecords = studentsList.map { student ->
                val record = existing.find { it.studentId == student.id }
                if (record != null) {
                    record.copy(
                        status = status,
                        checkInTime = if (status == "PRESENT") "09:00 AM" else if (status == "HALF-DAY") "09:30 AM" else "",
                        checkOutTime = if (status == "PRESENT" || status == "HALF-DAY") "06:00 PM" else "",
                        timestamp = System.currentTimeMillis()
                    )
                } else {
                    AttendanceRecordEntity(
                        studentId = student.id,
                        classId = activeClass.id,
                        dateString = activeDate,
                        status = status,
                        checkInTime = if (status == "PRESENT") "09:00 AM" else if (status == "HALF-DAY") "09:30 AM" else "",
                        checkOutTime = if (status == "PRESENT" || status == "HALF-DAY") "06:00 PM" else ""
                    )
                }
            }
            repository.insertRecords(newRecords)
        }
    }

    private suspend fun prepopulateDatabase() {
        // Create standard shifts
        val morningShiftId = repository.insertShift(ShiftEntity(name = "Morning Shift", timings = "08:00 AM - 04:00 PM"))
        val dayShiftId = repository.insertShift(ShiftEntity(name = "Day Shift", timings = "09:00 AM - 05:00 PM"))
        val eveningShiftId = repository.insertShift(ShiftEntity(name = "Evening Shift", timings = "04:00 PM - 12:00 AM"))
        val nightShiftId = repository.insertShift(ShiftEntity(name = "Night Shift", timings = "12:00 AM - 08:00 AM"))

        // Create templates shop departments
        val salesId = repository.insertClass(ClassEntity(name = "Sales & Customer Counter", colorHex = "#4F46E5"))
        val cashierId = repository.insertClass(ClassEntity(name = "Billing & Accounts", colorHex = "#EF4444"))
        val warehouseId = repository.insertClass(ClassEntity(name = "Inventory & Stockroom", colorHex = "#10B981"))

        // Add staff members (previously students)
        val salesStaff = listOf(
            StudentEntity(classId = salesId, name = "Alice Smith", rollNumber = "EMP-01", email = "alice@shop.com", shiftId = dayShiftId),
            StudentEntity(classId = salesId, name = "Bob Johnson", rollNumber = "EMP-02", email = "bob@shop.com", shiftId = dayShiftId),
            StudentEntity(classId = salesId, name = "Clara Oswald", rollNumber = "EMP-03", email = "clara@shop.com", shiftId = morningShiftId),
            StudentEntity(classId = salesId, name = "David Miller", rollNumber = "EMP-04", email = "david@shop.com", shiftId = morningShiftId),
            StudentEntity(classId = salesId, name = "Emma Watson", rollNumber = "EMP-05", email = "emma@shop.com", shiftId = eveningShiftId),
            StudentEntity(classId = salesId, name = "Frank Wright", rollNumber = "EMP-06", email = "frank@shop.com", shiftId = eveningShiftId)
        )
        for (staff in salesStaff) repository.insertStudent(staff)

        val cashierStaff = listOf(
            StudentEntity(classId = cashierId, name = "Grace Hopper", rollNumber = "EMP-07", email = "grace@shop.com", shiftId = dayShiftId),
            StudentEntity(classId = cashierId, name = "Henry Cavill", rollNumber = "EMP-08", email = "henry@shop.com", shiftId = dayShiftId),
            StudentEntity(classId = cashierId, name = "Irene Adler", rollNumber = "EMP-09", email = "irene@shop.com", shiftId = nightShiftId),
            StudentEntity(classId = cashierId, name = "Jack Reacher", rollNumber = "EMP-10", email = "jack@shop.com", shiftId = nightShiftId)
        )
        for (staff in cashierStaff) repository.insertStudent(staff)

        val warehouseStaff = listOf(
            StudentEntity(classId = warehouseId, name = "Karen Blixen", rollNumber = "EMP-11", email = "karen@shop.com", shiftId = morningShiftId),
            StudentEntity(classId = warehouseId, name = "Leo Tolstoy", rollNumber = "EMP-12", email = "leo@shop.com", shiftId = dayShiftId),
            StudentEntity(classId = warehouseId, name = "Mark Twain", rollNumber = "EMP-13", email = "mark@shop.com", shiftId = eveningShiftId)
        )
        for (staff in warehouseStaff) repository.insertStudent(staff)

        // Seed history for Sales Counter
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayMs = 24 * 60 * 60 * 1000L
        val today = Date()
        val yesterday = Date(today.time - dayMs)
        val dayBefore = Date(today.time - 2 * dayMs)

        // Yesterday
        val staffList = repository.getStudentsByClassList(salesId)
        val yesterdayDateStr = sdf.format(yesterday)
        val seedRecords = mutableListOf<AttendanceRecordEntity>()
        staffList.forEachIndexed { idx, staff ->
            val status = if (idx % 4 == 0) "ABSENT" else if (idx % 5 == 0) "HALF-DAY" else "PRESENT"
            val checkIn = if (status == "PRESENT") "08:55 AM" else if (status == "HALF-DAY") "09:20 AM" else ""
            val checkOut = if (status == "PRESENT" || status == "HALF-DAY") "06:05 PM" else ""
            seedRecords.add(
                AttendanceRecordEntity(
                    studentId = staff.id,
                    classId = salesId,
                    dateString = yesterdayDateStr,
                    status = status,
                    checkInTime = checkIn,
                    checkOutTime = checkOut
                )
            )
        }

        // Day Before Yesterday
        val dayBeforeDateStr = sdf.format(dayBefore)
        staffList.forEachIndexed { idx, staff ->
            val status = if (idx % 3 == 0) "ABSENT" else "PRESENT"
            val checkIn = if (status == "PRESENT") "09:02 AM" else ""
            val checkOut = if (status == "PRESENT") "06:00 PM" else ""
            seedRecords.add(
                AttendanceRecordEntity(
                    studentId = staff.id,
                    classId = salesId,
                    dateString = dayBeforeDateStr,
                    status = status,
                    checkInTime = checkIn,
                    checkOutTime = checkOut
                )
            )
        }

        repository.insertRecords(seedRecords)
    }

    fun saveGoogleSheetsConfig(sheetId: String, webAppUrl: String, accessToken: String) {
        _googleSheetId.value = sheetId.trim()
        _googleWebAppUrl.value = webAppUrl.trim()
        _googleAccessToken.value = accessToken.trim()
        sharedPrefs.edit().apply {
            putString("google_sheet_id", sheetId.trim())
            putString("google_webapp_url", webAppUrl.trim())
            putString("google_access_token", accessToken.trim())
            apply()
        }
    }

    fun clearSyncResult() {
        _syncResult.value = null
    }

    fun createGoogleSheet(title: String) {
        val token = _googleAccessToken.value
        if (token.isEmpty()) {
            _syncResult.value = "Error: Access Token is required to create a spreadsheet."
            return
        }
        viewModelScope.launch {
            _isSyncing.value = true
            _syncResult.value = "Creating Google Sheet..."
            val result = com.example.sync.GoogleSheetsSyncHelper.createSpreadsheet(token, title)
            result.onSuccess { newSheetId ->
                _googleSheetId.value = newSheetId
                sharedPrefs.edit().putString("google_sheet_id", newSheetId).apply()
                _syncResult.value = "Created spreadsheet successfully!"
            }.onFailure { exception ->
                _syncResult.value = "Error: ${exception.message}"
            }
            _isSyncing.value = false
        }
    }

    fun syncSelectedClassToGoogleSheets(useWebApp: Boolean) {
        val activeClass = _selectedClass.value
        if (activeClass == null) {
            _syncResult.value = "Error: No department selected to sync."
            return
        }

        viewModelScope.launch {
            _isSyncing.value = true
            _syncResult.value = "Fetching local attendance records..."

            val staffList = repository.getStudentsByClassList(activeClass.id)
            val allRecordsFlow = repository.getAllRecordsByClass(activeClass.id)
            
            val recordsList = try {
                allRecordsFlow.first()
            } catch (e: Exception) {
                emptyList()
            }

            if (recordsList.isEmpty()) {
                _syncResult.value = "No records found to sync for this department."
                _isSyncing.value = false
                return@launch
            }

            _syncResult.value = "Syncing ${recordsList.size} records..."
            
            val syncResultObj = if (useWebApp) {
                val webAppUrl = _googleWebAppUrl.value
                com.example.sync.GoogleSheetsSyncHelper.syncViaWebApp(webAppUrl, activeClass, staffList, recordsList)
            } else {
                val sheetId = _googleSheetId.value
                val token = _googleAccessToken.value
                com.example.sync.GoogleSheetsSyncHelper.syncViaRestApi(sheetId, token, activeClass, staffList, recordsList)
            }

            syncResultObj.onSuccess { message ->
                _syncResult.value = message
                val currentTime = System.currentTimeMillis()
                _lastSyncTime.value = currentTime
                sharedPrefs.edit().putLong("last_sync_time", currentTime).apply()
            }.onFailure { exception ->
                _syncResult.value = "Sync Failed: ${exception.message}"
            }
            _isSyncing.value = false
        }
    }

    companion object {
        fun getTodayDateString(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date())
        }

        fun formatDisplayDate(dateString: String): String {
            return try {
                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val formatter = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
                val date = parser.parse(dateString)
                if (date != null) {
                    formatter.format(date)
                } else {
                    dateString
                }
            } catch (e: Exception) {
                dateString
            }
        }
    }
}
