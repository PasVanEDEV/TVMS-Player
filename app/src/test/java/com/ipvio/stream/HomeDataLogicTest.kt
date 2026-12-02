package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeDataLogicTest {
    @Test fun emptyResultIsStaleOnceTheListIsThere() {
        assertFalse(HomeDataLogic.usable(resultEmpty = true, listEmpty = false))
    }

    @Test fun emptyResultForAnEmptyListIsValid() {
        assertTrue(HomeDataLogic.usable(resultEmpty = true, listEmpty = true))
    }

    @Test fun filledResultIsUsable() {
        assertTrue(HomeDataLogic.usable(resultEmpty = false, listEmpty = false))
        assertTrue(HomeDataLogic.usable(resultEmpty = false, listEmpty = true))
    }
}
