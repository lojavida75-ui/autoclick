package com.example

import com.example.data.model.AutomationMode
import com.example.data.model.GestureStep
import com.example.data.model.GestureType
import com.example.data.model.MacroProfile
import com.example.data.model.ProfileCategory
import com.example.engine.OverlayEngineBridge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun engineBridgeSwitchesModesCorrectly() {
        OverlayEngineBridge.initializeDefaults()

        OverlayEngineBridge.setAutomationMode(AutomationMode.SINGLE_TARGET)
        assertEquals(AutomationMode.SINGLE_TARGET, OverlayEngineBridge.automationMode.value)
        assertEquals(1, OverlayEngineBridge.steps.value.size)

        OverlayEngineBridge.setAutomationMode(AutomationMode.MULTI_POINT)
        assertEquals(AutomationMode.MULTI_POINT, OverlayEngineBridge.automationMode.value)
        assertTrue(OverlayEngineBridge.steps.value.size >= 2)

        OverlayEngineBridge.setAutomationMode(AutomationMode.SWIPE)
        assertEquals(AutomationMode.SWIPE, OverlayEngineBridge.automationMode.value)
        assertEquals(1, OverlayEngineBridge.steps.value.size)
        assertEquals(GestureType.SWIPE, OverlayEngineBridge.steps.value.first().type)
    }

    @Test
    fun engineBridgeAddsMovesAndLoadsProfileSteps() {
        OverlayEngineBridge.initializeDefaults()
        OverlayEngineBridge.setAutomationMode(AutomationMode.SINGLE_TARGET)
        OverlayEngineBridge.addTapStep(250L)
        OverlayEngineBridge.addSwipeStep(400L)

        assertEquals(3, OverlayEngineBridge.steps.value.size)
        assertEquals(AutomationMode.MULTI_POINT, OverlayEngineBridge.automationMode.value)

        val firstBefore = OverlayEngineBridge.steps.value[0].id
        val secondBefore = OverlayEngineBridge.steps.value[1].id
        OverlayEngineBridge.moveStep(0, 1)
        assertEquals(secondBefore, OverlayEngineBridge.steps.value[0].id)
        assertEquals(firstBefore, OverlayEngineBridge.steps.value[1].id)

        val profile = MacroProfile(
            id = 42L,
            name = "Farm RPG",
            category = ProfileCategory.RPG,
            mode = AutomationMode.MULTI_POINT,
            targetCycles = 50,
            steps = listOf(
                GestureStep(orderIndex = 0, type = GestureType.TAP, startX = 0.2f, startY = 0.3f),
                GestureStep(orderIndex = 1, type = GestureType.SWIPE, startX = 0.3f, startY = 0.5f, endX = 0.7f, endY = 0.5f)
            )
        )
        OverlayEngineBridge.loadProfile(profile)
        assertEquals(42L, OverlayEngineBridge.activeProfileId.value)
        assertEquals("Farm RPG", OverlayEngineBridge.activeProfileName.value)
        assertEquals(50, OverlayEngineBridge.targetCycles.value)
        assertEquals(2, OverlayEngineBridge.steps.value.size)
    }
}
