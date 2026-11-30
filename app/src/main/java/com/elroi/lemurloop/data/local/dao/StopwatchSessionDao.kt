package com.elroi.lemurloop.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.elroi.lemurloop.data.local.entity.StopwatchSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StopwatchSessionDao {
    @Query("SELECT * FROM stopwatch_session WHERE id = :id LIMIT 1")
    fun observe(id: Int = StopwatchSessionEntity.SINGLETON_ID): Flow<StopwatchSessionEntity?>

    @Query("SELECT * FROM stopwatch_session WHERE id = :id LIMIT 1")
    suspend fun get(id: Int = StopwatchSessionEntity.SINGLETON_ID): StopwatchSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: StopwatchSessionEntity)

    @Query("DELETE FROM stopwatch_session")
    suspend fun clear()
}
