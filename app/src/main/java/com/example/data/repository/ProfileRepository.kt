package com.example.data.repository

import com.example.data.local.GestureStepEntity
import com.example.data.local.MacroProfileEntity
import com.example.data.local.MacroProfileWithSteps
import com.example.data.local.ProfileDao
import com.example.data.model.AutomationMode
import com.example.data.model.GestureStep
import com.example.data.model.GestureType
import com.example.data.model.MacroProfile
import com.example.data.model.ProfileCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProfileRepository(private val profileDao: ProfileDao) {

    val allProfiles: Flow<List<MacroProfile>> = profileDao.observeAllProfiles()
        .map { list -> list.map { it.toDomain() } }

    suspend fun getProfileById(id: Long): MacroProfile? {
        return profileDao.getProfileWithSteps(id)?.toDomain()
    }

    suspend fun saveProfile(profile: MacroProfile): Long {
        val now = System.currentTimeMillis()
        val entity = MacroProfileEntity(
            id = profile.id,
            name = profile.name.trim().ifEmpty { "Perfil sem nome" },
            categoryName = profile.category.name,
            modeName = profile.mode.name,
            targetCycles = profile.targetCycles.coerceAtLeast(0),
            isFavorite = profile.isFavorite,
            screenWidthPx = profile.screenWidthPx,
            screenHeightPx = profile.screenHeightPx,
            updatedAt = now
        )
        val stepEntities = profile.steps.mapIndexed { index, step ->
            GestureStepEntity(
                id = 0L,
                profileId = profile.id,
                orderIndex = index,
                typeName = step.type.name,
                startX = step.startX.coerceIn(0.03f, 0.97f),
                startY = step.startY.coerceIn(0.03f, 0.97f),
                endX = step.endX.coerceIn(0.03f, 0.97f),
                endY = step.endY.coerceIn(0.03f, 0.97f),
                durationMs = step.durationMs.coerceAtLeast(25L),
                delayAfterMs = step.delayAfterMs.coerceAtLeast(20L),
                label = step.label
            )
        }
        return profileDao.saveProfileWithSteps(entity, stepEntities)
    }

    suspend fun duplicateProfile(source: MacroProfile): Long {
        val copy = source.copy(
            id = 0L,
            name = "${source.name} (Cópia)",
            isFavorite = false,
            updatedAt = System.currentTimeMillis()
        )
        return saveProfile(copy)
    }

    suspend fun toggleFavorite(profileId: Long, isFavorite: Boolean) {
        profileDao.setFavorite(profileId, isFavorite, System.currentTimeMillis())
    }

    suspend fun deleteProfile(profileId: Long) {
        profileDao.deleteProfileById(profileId)
    }

    private fun MacroProfileWithSteps.toDomain(): MacroProfile {
        val category = runCatching { ProfileCategory.valueOf(profile.categoryName) }
            .getOrDefault(ProfileCategory.CUSTOM)
        val mode = runCatching { AutomationMode.valueOf(profile.modeName) }
            .getOrDefault(AutomationMode.SINGLE_TARGET)
        return MacroProfile(
            id = profile.id,
            name = profile.name,
            category = category,
            mode = mode,
            targetCycles = profile.targetCycles,
            isFavorite = profile.isFavorite,
            screenWidthPx = profile.screenWidthPx,
            screenHeightPx = profile.screenHeightPx,
            updatedAt = profile.updatedAt,
            steps = steps.sortedBy { it.orderIndex }.map { it.toDomain() }
        )
    }

    private fun GestureStepEntity.toDomain(): GestureStep {
        val type = runCatching { GestureType.valueOf(typeName) }
            .getOrDefault(GestureType.TAP)
        return GestureStep(
            id = id,
            orderIndex = orderIndex,
            type = type,
            startX = startX,
            startY = startY,
            endX = endX,
            endY = endY,
            durationMs = durationMs,
            delayAfterMs = delayAfterMs,
            label = label
        )
    }
}
