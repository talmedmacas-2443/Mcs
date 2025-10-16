package com.macas.raffle.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "classrooms")
data class Classroom(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = Classroom::class,
            parentColumns = ["id"],
            childColumns = ["classroomId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("classroomId")]
)
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classroomId: Long,
    val name: String
)

@Entity(
    tableName = "raffle_sessions",
    foreignKeys = [
        ForeignKey(
            entity = Classroom::class,
            parentColumns = ["id"],
            childColumns = ["classroomId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("classroomId")]
)
data class RaffleSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classroomId: Long,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val active: Boolean = true
)

@Entity(
    tableName = "drawn_students",
    primaryKeys = ["sessionId", "studentId"],
    foreignKeys = [
        ForeignKey(
            entity = RaffleSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("sessionId")]
)
data class DrawnStudent(
    val sessionId: Long,
    val studentId: Long
)
