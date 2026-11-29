package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** B-033: the category preview gets a "Show all" tile when the category holds more than the preview shows. */
class CatPreviewLogicTest {
    @Test fun moreTitlesThanThePreviewShowsTheTile() {
        assertTrue(CatPreviewLogic.showAllTile(1389, 25))
        assertTrue(CatPreviewLogic.showAllTile(41, 40))
    }

    @Test fun smallCategoryNeedsNoTile() {
        assertFalse(CatPreviewLogic.showAllTile(12, 12))
        assertFalse(CatPreviewLogic.showAllTile(0, 0))
    }
}
