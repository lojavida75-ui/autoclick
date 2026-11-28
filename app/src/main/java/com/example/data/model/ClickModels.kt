package com.example.data.model

enum class AutomationMode(val displayName: String, val shortCode: String) {
    SINGLE_TARGET("Alvo Único", "SINGLE"),
    MULTI_POINT("Multiponto", "MULTI"),
    SWIPE("Deslize", "SWIPE")
}

enum class GestureType(val displayName: String) {
    TAP("Toque"),
    LONG_PRESS("Toque Longo"),
    SWIPE("Deslize")
}

enum class ProfileCategory(val displayName: String) {
    RPG("RPG"),
    IDLE("Jogos"),
    ACTION("Ação"),
    PRODUCTIVITY("Produtividade"),
    CUSTOM("Personalizado")
}

data class GestureStep(
    val id: Long = 0L,
    val orderIndex: Int,
    val type: GestureType,
    val startX: Float,
    val startY: Float,
    val endX: Float = startX,
    val endY: Float = startY,
    val durationMs: Long = 45L,
    val delayAfterMs: Long = 350L,
    val label: String = ""
)

data class MacroProfile(
    val id: Long = 0L,
    val name: String,
    val category: ProfileCategory = ProfileCategory.CUSTOM,
    val mode: AutomationMode = AutomationMode.SINGLE_TARGET,
    val targetCycles: Int = 0, // 0 = infinite
    val isFavorite: Boolean = false,
    val screenWidthPx: Int = 1920,
    val screenHeightPx: Int = 1200,
    val updatedAt: Long = System.currentTimeMillis(),
    val steps: List<GestureStep> = emptyList()
)

data class OverlayPreferences(
    val orbSizeDp: Int = 64,
    val targetOpacity: Float = 0.88f,
    val snapOrbToEdge: Boolean = true,
    val lockOrbPosition: Boolean = false,
    val showNeonTrails: Boolean = true,
    val vibrationFeedback: Boolean = true,
    val defaultTapIntervalMs: Long = 300L,
    val defaultSwipeDurationMs: Long = 380L
)
