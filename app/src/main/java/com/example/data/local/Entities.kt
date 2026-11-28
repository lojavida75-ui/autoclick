package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "macro_profiles")
data class MacroProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val categoryName: String,
    val modeName: String,
    val targetCycles: Int,
    val isFavorite: Boolean,
    val screenWidthPx: Int,
    val screenHeightPx: Int,
    val updatedAt: Long
)

@Entity(
    tableName = "gesture_steps",
    foreignKeys = [
        ForeignKey(
            entity = MacroProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class GestureStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long,
    val orderIndex: Int,
    val typeName: String,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val durationMs: Long,
    val delayAfterMs: Long,
    val label: String
)

data class MacroProfileWithSteps(
    @Embedded val profile: MacroProfileEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "profileId"
    )
    val steps: List<GestureStepEntity>
)
