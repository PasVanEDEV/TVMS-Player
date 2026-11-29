package com.ipvio.stream

/**
 * B-033: the category preview (Movies/Series > Categories, grid on the right) shows only the newest titles of a category.
 * When the category holds more, a last tile "Show all" opens the whole list (maintainer, 29 Nov 2026: the preview looked
 * like the whole category).
 */
object CatPreviewLogic {
    fun showAllTile(total: Int, shown: Int): Boolean = total > shown
}
