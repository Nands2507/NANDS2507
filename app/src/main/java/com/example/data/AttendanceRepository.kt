package com.example.data

import kotlinx.coroutines.flow.Flow

class AttendanceRepository(
    private val classDao: ClassDao,
    private val studentDao: StudentDao,
    private val recordDao: AttendanceRecordDao,
    private val shiftDao: ShiftDao
) {
    val allClasses: Flow<List<ClassEntity>> = classDao.getAllClasses()
    val allShifts: Flow<List<ShiftEntity>> = shiftDao.getAllShifts()

    suspend fun insertShift(shift: ShiftEntity): Long =
        shiftDao.insertShift(shift)

    suspend fun deleteShift(shift: ShiftEntity) =
        shiftDao.deleteShift(shift)

    suspend fun getShiftById(shiftId: Long): ShiftEntity? =
        shiftDao.getShiftById(shiftId)

    fun getStudentsByClass(classId: Long): Flow<List<StudentEntity>> = 
        studentDao.getStudentsByClass(classId)

    suspend fun getStudentsByClassList(classId: Long): List<StudentEntity> = 
        studentDao.getStudentsByClassList(classId)

    fun getStudentCountByClass(classId: Long): Flow<Int> = 
        studentDao.getStudentCountByClass(classId)

    fun getRecordsByDate(classId: Long, dateString: String): Flow<List<AttendanceRecordEntity>> = 
        recordDao.getRecordsByDate(classId, dateString)

    suspend fun getRecordsByDateList(classId: Long, dateString: String): List<AttendanceRecordEntity> = 
        recordDao.getRecordsByDateList(classId, dateString)

    fun getAllRecordsByClass(classId: Long): Flow<List<AttendanceRecordEntity>> = 
        recordDao.getAllRecordsByClass(classId)

    fun getRecordsByStudent(studentId: Long): Flow<List<AttendanceRecordEntity>> = 
        recordDao.getRecordsByStudent(studentId)

    suspend fun insertClass(classEntity: ClassEntity): Long = 
        classDao.insertClass(classEntity)

    suspend fun deleteClass(classEntity: ClassEntity) = 
        classDao.deleteClass(classEntity)

    suspend fun insertStudent(studentEntity: StudentEntity): Long = 
        studentDao.insertStudent(studentEntity)

    suspend fun deleteStudent(studentEntity: StudentEntity) = 
        studentDao.deleteStudent(studentEntity)

    suspend fun insertRecord(record: AttendanceRecordEntity): Long = 
        recordDao.insertRecord(record)

    suspend fun insertRecords(records: List<AttendanceRecordEntity>) = 
        recordDao.insertRecords(records)

    suspend fun deleteRecordsByDate(classId: Long, dateString: String) = 
        recordDao.deleteRecordsByDate(classId, dateString)
}
