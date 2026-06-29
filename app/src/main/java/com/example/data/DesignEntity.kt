package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "designs")
data class DesignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val aspectRatio: String, // "16_9" (YouTube), "1_1" (Square), "3_4" (Poster)
    val backgroundType: String, // "GRADIENT_SERENE", "GRADIENT_PRAISE", "GRADIENT_SACRED", "SOLID"
    val backgroundColorHex: String = "#1A1A24",
    val layersJson: String, // Serialized list of CanvasLayer using JSON format
    val updatedAt: Long = System.currentTimeMillis()
)
