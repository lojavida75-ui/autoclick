package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Transaction
    @Query("SELECT * FROM macro_profiles ORDER BY isFavorite DESC, updatedAt DESC")
    fun observeAllProfiles(): Flow<List<MacroProfileWithSteps>>

    @Transaction
    @Query("SELECT * FROM macro_profiles WHERE id = :profileId LIMIT 1")
    suspend fun getProfileWithSteps(profileId: Long): MacroProfileWithSteps?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: MacroProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: MacroProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<GestureStepEntity>)

    @Query("DELETE FROM gesture_steps WHERE profileId = :profileId")
    suspend fun deleteStepsForProfile(profileId: Long)

    @Query("DELETE FROM macro_profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: Long)

    @Query("UPDATE macro_profiles SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :profileId")
    suspend fun setFavorite(profileId: Long, isFavorite: Boolean, updatedAt: Long)

    @Transaction
    suspend fun saveProfileWithSteps(
        profile: MacroProfileEntity,
        steps: List<GestureStepEntity>
    ): Long {
        val profileId = if (profile.id == 0L) {
            insertProfile(profile)
        } else {
            updateProfile(profile)
            deleteStepsForProfile(profile.id)
            profile.id
        }
        val boundSteps = steps.mapIndexed { idx, step ->
            step.copy(id = 0L, profileId = profileId, orderIndex = idx)
        }
        if (boundSteps.isNotEmpty()) {
            insertSteps(boundSteps)
        }
        return profileId
    }
}
