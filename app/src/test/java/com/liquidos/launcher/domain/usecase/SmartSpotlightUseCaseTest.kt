package com.liquidos.launcher.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SmartSpotlightUseCaseTest {

    @Test
    fun `evaluates basic arithmetic`() {
        val result = SmartSpotlightUseCase.evaluate("45000*3") as SpotlightInstantResult.Calculation
        assertEquals("135000", result.result)
    }

    @Test
    fun `converts units accurately`() {
        val cmToFt = SmartSpotlightUseCase.evaluate("156 cm to ft") as SpotlightInstantResult.UnitConversion
        assertEquals("5.12 ft", cmToFt.result)

        val cToF = SmartSpotlightUseCase.evaluate("100 c to f") as SpotlightInstantResult.UnitConversion
        assertEquals("212.0 °F", cToF.result)
    }

    @Test
    fun `matches quick system toggles`() {
        val toggle = SmartSpotlightUseCase.evaluate("standby") as SpotlightInstantResult.QuickToggle
        assertEquals("standby", toggle.actionKey)
        assertNull(SmartSpotlightUseCase.evaluate("10 / 0"))
    }
}
