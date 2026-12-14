package com.example.fypcompanion.data

import kotlinx.coroutines.flow.Flow

/** Repository for project profile, objectives, meetings, notes, risks and resources. */
class AppRepository(db: AppDatabase) {
    private val projectDao = db.projectDao()
    private val objectiveDao = db.objectiveDao()
    private val meetingDao = db.meetingDao()
    private val actionPointDao = db.actionPointDao()
    private val noteDao = db.noteDao()
    private val riskDao = db.riskDao()
    private val resourceDao = db.resourceDao()

    // Project profile and objectives
    val project: Flow<Project?> = projectDao.observeProject()
    suspend fun saveProject(project: Project) = projectDao.upsert(project)
    val objectives: Flow<List<Objective>> = objectiveDao.observeAll()
    suspend fun saveObjective(objective: Objective) = objectiveDao.upsert(objective)
    suspend fun deleteObjective(objective: Objective) = objectiveDao.delete(objective)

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

    // Resources
    val resources: Flow<List<Resource>> = resourceDao.observeAll()
    suspend fun saveResource(resource: Resource) = resourceDao.upsert(resource)
    suspend fun deleteResource(resource: Resource) = resourceDao.delete(resource)
}
