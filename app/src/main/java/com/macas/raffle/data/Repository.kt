package com.macas.raffle.data

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.xssf.usermodel.XSSFWorkbook

class RaffleRepository(private val context: Context) {
    private val db = AppDatabase.get(context)
    private val classroomDao = db.classroomDao()
    private val studentDao = db.studentDao()
    private val raffleDao = db.raffleDao()

    suspend fun createClassroom(name: String, students: List<String>): Long = withContext(Dispatchers.IO) {
        val id = classroomDao.insert(Classroom(name = name.trim()))
        if (students.isNotEmpty()) {
            val toInsert = students.filter { it.isNotBlank() }.map { Student(classroomId = id, name = it.trim()) }
            studentDao.insertAll(toInsert)
        }
        id
    }

    suspend fun getClassrooms(): List<Classroom> = withContext(Dispatchers.IO) { classroomDao.getAll() }

    suspend fun getStudents(classroomId: Long): List<Student> = withContext(Dispatchers.IO) { studentDao.getByClassroom(classroomId) }

    suspend fun resetSession(classroomId: Long) = withContext(Dispatchers.IO) {
        raffleDao.getActiveSession(classroomId)?.let { raffleDao.closeSession(it.id) }
    }

    suspend fun drawStudents(classroomId: Long, count: Int): Pair<List<Student>, Boolean> = withContext(Dispatchers.IO) {
        val session = raffleDao.getActiveSession(classroomId) ?: RaffleSession(classroomId = classroomId).let { RaffleSession(id = raffleDao.insertSession(it), classroomId = classroomId) }
        val remaining = raffleDao.getRemainingStudents(classroomId, session.id).shuffled()
        val winners = remaining.take(count)
        if (winners.isNotEmpty()) {
            raffleDao.insertDrawn(winners.map { DrawnStudent(sessionId = session.id, studentId = it.id) })
        }
        val total = raffleDao.countStudents(classroomId)
        val drawn = raffleDao.countDrawn(session.id)
        val finished = drawn >= total
        if (finished) raffleDao.closeSession(session.id)
        winners to finished
    }

    // Excel import: expects sheet named "Students" with columns: Class | Student
    suspend fun importFromExcel(uri: Uri) = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val wb = WorkbookFactory.create(input)
            val sheet = wb.getSheet("Students") ?: wb.getSheetAt(0)
            val map = mutableMapOf<String, MutableList<String>>()
            for (row in sheet) {
                if (row.rowNum == 0) continue // assume header
                val className = row.getCell(0)?.stringCellValue?.trim().orEmpty()
                val studentName = row.getCell(1)?.stringCellValue?.trim().orEmpty()
                if (className.isNotEmpty() && studentName.isNotEmpty()) {
                    map.getOrPut(className) { mutableListOf() }.add(studentName)
                }
            }
            for ((clazz, names) in map) {
                createClassroom(clazz, names)
            }
            wb.close()
        }
    }

    // Excel export with same format
    suspend fun exportToExcel(uri: Uri) = withContext(Dispatchers.IO) {
        val classes = classroomDao.getAll()
        val wb = XSSFWorkbook()
        val sheet = wb.createSheet("Students")
        var r = 0
        val header = sheet.createRow(r++)
        header.createCell(0).setCellValue("Class")
        header.createCell(1).setCellValue("Student")
        for (c in classes) {
            val students = studentDao.getByClassroom(c.id)
            for (s in students) {
                val row = sheet.createRow(r++)
                row.createCell(0).setCellValue(c.name)
                row.createCell(1).setCellValue(s.name)
            }
        }
        context.contentResolver.openOutputStream(uri, "w")?.use { out ->
            wb.write(out)
        }
        wb.close()
    }
}
