package com.example.fypcompanion.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Dates are stored as epoch milliseconds (Long) so no TypeConverters are needed.
// Enums are stored by Room as Strings automatically.

enum class NoteType { RESEARCH, REFLECTION }
enum class RiskStatus { OPEN, MITIGATED }
enum class ResourceType { LINK, FILE }

@Entity(tableName = "project")
data class Project(
    @PrimaryKey val id: Int = 1, // single-project app
    val title: String,
    val description: String = "",
    val aims: String = "",
    val supervisorName: String = "",
    val startDate: Long,
    val submissionDate: Long
)

@Entity(tableName = "objective")
data class Objective(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val isAchieved: Boolean = false
)

@Entity(tableName = "milestone")
data class Milestone(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val dueDate: Long,
    val isComplete: Boolean = false,
    val reminderEnabled: Boolean = true
)

@Entity(tableName = "meeting")
data class Meeting(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long,
    val location: String = "",
    val summary: String = ""
)

@Entity(
    tableName = "action_point",
    foreignKeys = [
        ForeignKey(
            entity = Meeting::class,
            parentColumns = ["id"],
            childColumns = ["meetingId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("meetingId")]
)
data class ActionPoint(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val meetingId: Int,
    val text: String,
    val dueDate: Long? = null,
    val isDone: Boolean = false
)

@Entity(tableName = "note")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String = "",
    val type: NoteType = NoteType.RESEARCH,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "risk")
data class Risk(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val likelihood: Int, // 1-5
    val impact: Int,     // 1-5
    val mitigation: String = "",
    val status: RiskStatus = RiskStatus.OPEN
) {
    val score: Int get() = likelihood * impact
}

@Entity(tableName = "resource")
data class Resource(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val link: String, // URL or file URI
    val type: ResourceType = ResourceType.LINK
)
