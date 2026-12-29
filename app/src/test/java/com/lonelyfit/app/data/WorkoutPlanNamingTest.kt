package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutPlanNamingTest {
    @Test
    fun removesOnlyTheRedundantGeneratedPrefix() {
        assertEquals("Superior A", WorkoutPlanNaming.displayName("Treino A · Superior A"))
        assertEquals("Inferior B", WorkoutPlanNaming.displayName("Treino B - Inferior B"))
        assertEquals("Corpo inteiro A", WorkoutPlanNaming.displayName("Treino A: Corpo inteiro A"))
    }

    @Test
    fun keepsNamesThatDoNotHaveTheGeneratedPrefix() {
        assertEquals("Minha ficha de pernas", WorkoutPlanNaming.displayName("Minha ficha de pernas"))
        assertEquals("Treino em casa", WorkoutPlanNaming.displayName("Treino em casa"))
    }
}
