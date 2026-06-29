package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DesignDao {
    @Query("SELECT * FROM designs ORDER BY updatedAt DESC")
    fun getAllDesigns(): Flow<List<DesignEntity>>

    @Query("SELECT * FROM designs WHERE id = :id")
    suspend fun getDesignById(id: Long): DesignEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesign(design: DesignEntity): Long

    @Delete
    suspend fun deleteDesign(design: DesignEntity)

    @Query("DELETE FROM designs WHERE id = :id")
    suspend fun deleteDesignById(id: Long)
}
