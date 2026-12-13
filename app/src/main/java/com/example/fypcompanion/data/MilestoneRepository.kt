package com.example.fypcompanion.data

import kotlinx.coroutines.flow.Flow

/** Single access point for milestone data, so the UI never talks to the DAO directly. */
class MilestoneRepository(private val dao: MilestoneDao) {

    val milestones: Flow<List<Milestone>> = dao.observeAll()
    val totalCount: Flow<Int> = dao.observeTotalCount()
    val completedCount: Flow<Int> = dao.observeCompletedCount()

    suspend fun save(milestone: Milestone) = dao.upsert(milestone)

    suspend fun delete(milestone: Milestone) = dao.delete(milestone)

    suspend fun setComplete(milestone: Milestone, done: Boolean) =
        dao.upsert(milestone.copy(isComplete = done))
}
