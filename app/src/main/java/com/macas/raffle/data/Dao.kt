package com.macas.raffle.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface ClassroomDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(classroom: Classroom): Long

    @Query("SELECT * FROM classrooms ORDER BY name")
    suspend fun getAll(): List<Classroom>

    @Query("DELETE FROM classrooms WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface StudentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(students: List<Student>): List<Long>

    @Query("SELECT * FROM students WHERE classroomId = :classroomId ORDER BY name")
    suspend fun getByClassroom(classroomId: Long): List<Student>

    @Query("DELETE FROM students WHERE classroomId = :classroomId")
    suspend fun deleteByClassroom(classroomId: Long)
}

@Dao
interface RaffleDao {
    @Insert
    suspend fun insertSession(session: RaffleSession): Long

    @Insert
    suspend fun insertDrawn(drawn: List<DrawnStudent>)

    @Query("SELECT * FROM raffle_sessions WHERE classroomId = :classroomId AND active = 1 LIMIT 1")
    suspend fun getActiveSession(classroomId: Long): RaffleSession?

    @Query("UPDATE raffle_sessions SET active = 0 WHERE id = :sessionId")
    suspend fun closeSession(sessionId: Long)

    @Query("SELECT s.* FROM students s LEFT JOIN drawn_students d ON s.id = d.studentId AND d.sessionId = :sessionId WHERE s.classroomId = :classroomId AND d.studentId IS NULL")
    suspend fun getRemainingStudents(classroomId: Long, sessionId: Long): List<Student>

    @Query("SELECT COUNT(*) FROM students WHERE classroomId = :classroomId")
    suspend fun countStudents(classroomId: Long): Int

    @Query("SELECT COUNT(*) FROM drawn_students WHERE sessionId = :sessionId")
    suspend fun countDrawn(sessionId: Long): Int
}
