package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CVDao {
    @Query("SELECT * FROM cv_table WHERE id = 1 LIMIT 1")
    fun getCVFlow(): Flow<CVEntity?>

    @Query("SELECT * FROM cv_table WHERE id = 1 LIMIT 1")
    suspend fun getCV(): CVEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(cv: CVEntity)
}
