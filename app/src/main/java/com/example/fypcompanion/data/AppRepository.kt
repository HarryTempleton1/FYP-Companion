package com.example.fypcompanion.data

import kotlinx.coroutines.flow.Flow

/** Repository for meetings, action points, notes and risks. */
class AppRepository(db: AppDatabase) {
    private val meetingDao = db.meetingDao()
    private val actionPointDao = db.actionPointDao()
    private val noteDao = db.noteDao()
    private val riskDao = db.riskDao()

    // Meetings and action points
    val meetings: Flow<List<Meeting>> = meetingDao.observeAll()
    fun actionPoints(meetingId: Int): Flow<List<ActionPoint>> = actionPointDao.observeForMeeting(meetingId)
    suspend fun saveMeeting(meeting: Meeting) = meetingDao.upsert(meeting)
    suspend fun deleteMeeting(meeting: Meeting) = meetingDao.delete(meeting)
    suspend fun saveActionPoint(actionPoint: ActionPoint) = actionPointDao.upsert(actionPoint)
    suspend fun deleteActionPoint(actionPoint: ActionPoint) = actionPointDao.delete(actionPoint)

    // Notes
    fun notes(): Flow<List<Note>> = noteDao.observeAll()
    fun notesByType(type: NoteType): Flow<List<Note>> = noteDao.observeByType(type)
    suspend fun saveNote(note: Note) = noteDao.upsert(note)
    suspend fun deleteNote(note: Note) = noteDao.delete(note)

    // Risks
    val risks: Flow<List<Risk>> = riskDao.observeAll()
    suspend fun saveRisk(risk: Risk) = riskDao.upsert(risk)
    suspend fun deleteRisk(risk: Risk) = riskDao.delete(risk)
}
