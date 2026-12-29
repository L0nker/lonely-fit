package com.lonelyfit.app

import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseOfflineMediaStoreTest {
    @Test
    fun slugUsesTheSameAccentFreeFileKeyAsOfflinePack() {
        assertEquals(
            "abducao-de-quadril-com-miniband",
            ExerciseOfflineMediaStore.slug("Abdução de quadril com miniband")
        )
        assertEquals("triceps-coice", ExerciseOfflineMediaStore.slug("Tríceps coice"))
    }

    @Test
    fun slugRemovesUnsafePathCharacters() {
        assertEquals("remada-unilateral-2", ExerciseOfflineMediaStore.slug("Remada unilateral #2"))
    }
}
