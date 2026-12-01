package com.elroi.lemurloop.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.elroi.lemurloop.data.local.entity.StopwatchSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StopwatchSessionDao {
    @Query("SELECT * FROM stopwatch_session ORDER BY id ASC")
    fun observeAll(): Flow<List<StopwatchSessionEntity>>

    @Query("SELECT * FROM stopwatch_session ORDER BY id ASC")
    suspend fun getAll(): List<StopwatchSessionEntity>

    @Query("SELECT * FROM stopwatch_session WHERE id = :id LIMIT 1")
    suspend fun get(id: Long): StopwatchSessionEntity?

    @Query("SELECT COUNT(*) FROM stopwatch_session")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: StopwatchSessionEntity)

    @Insert
    suspend fun insert(entity: StopwatchSessionEntity): Long

    @Query("DELETE FROM stopwatch_session WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM stopwatch_session")
    suspend fun clear()

    @Transaction
    suspend fun ensureSeeded() {
        if (count() == 0) {
            insert(idleSeed())
        }
    }

    @Transaction
    suspend fun deleteAndReseedIfLast(id: Long) {
        delete(id)
        if (count() == 0) {
            insert(idleSeed())
        }
    }

    @Transaction
    suspend fun replaceAllWithIdleSeed() {
        clear()
        insert(idleSeed())
    }

    private fun idleSeed(): StopwatchSessionEntity = StopwatchSessionEntity(
        id = 0L,
        label = null,
        phase = "Idle",
        accumulatedMillis = 0L,
        runStartedElapsedRealtime = null,
        lapsText = ""
    )
}
