package com.example.fypcompanion.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// @Upsert inserts a new row, or updates it if the primary key already exists.
// Functions returning Flow update the UI automatically when the data changes.

@Dao
interface ProjectDao {
    @Query("SELECT * FROM project WHERE id = 1")
    fun observeProject(): Flow<Project?>

    @Upsert
    suspend fun upsert(project: Project)
}

@Dao
interface ObjectiveDao {
    @Query("SELECT * FROM objective ORDER BY id")
    fun observeAll(): Flow<List<Objective>>

    @Upsert
    suspend fun upsert(objective: Objective)

    @Delete
    suspend fun delete(objective: Objective)
}

@Dao
interface MilestoneDao {
    @Query("SELECT * FROM milestone ORDER BY dueDate")
    fun observeAll(): Flow<List<Milestone>>

    @Query("SELECT * FROM milestone WHERE id = :id")
    suspend fun getById(id: Int): Milestone?

    // Used by the dashboard and unit tests
    @Query("SELECT COUNT(*) FROM milestone")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM milestone WHERE isComplete = 1")
    fun observeCompletedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM milestone WHERE isComplete = 0 AND dueDate < :now")
    fun observeOverdueCount(now: Long): Flow<Int>

    @Upsert
    suspend fun upsert(milestone: Milestone): Long

    @Delete
    suspend fun delete(milestone: Milestone)
}

@Dao
interface MeetingDao {
    @Query("SELECT * FROM meeting ORDER BY date DESC")
    fun observeAll(): Flow<List<Meeting>>

    @Query("SELECT * FROM meeting WHERE id = :id")
    suspend fun getById(id: Int): Meeting?

    @Upsert
    suspend fun upsert(meeting: Meeting): Long

    @Delete
    suspend fun delete(meeting: Meeting)
}

@Dao
interface ActionPointDao {
    @Query("SELECT * FROM action_point WHERE meetingId = :meetingId ORDER BY id")
    fun observeForMeeting(meetingId: Int): Flow<List<ActionPoint>>

    @Upsert
    suspend fun upsert(actionPoint: ActionPoint)

    @Delete
    suspend fun delete(actionPoint: ActionPoint)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM note ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM note WHERE type = :type ORDER BY createdAt DESC")
    fun observeByType(type: NoteType): Flow<List<Note>>

    @Query("SELECT * FROM note WHERE id = :id")
    suspend fun getById(id: Int): Note?

    @Upsert
    suspend fun upsert(note: Note)

    @Delete
    suspend fun delete(note: Note)
}

@Dao
interface RiskDao {
    // Highest score (likelihood x impact) first
    @Query("SELECT * FROM risk ORDER BY likelihood * impact DESC")
    fun observeAll(): Flow<List<Risk>>

    @Query("SELECT * FROM risk WHERE id = :id")
    suspend fun getById(id: Int): Risk?

    @Upsert
    suspend fun upsert(risk: Risk)

    @Delete
    suspend fun delete(risk: Risk)
}

@Dao
interface ResourceDao {
    @Query("SELECT * FROM resource ORDER BY title")
    fun observeAll(): Flow<List<Resource>>

    @Upsert
    suspend fun upsert(resource: Resource)

    @Delete
    suspend fun delete(resource: Resource)
}
