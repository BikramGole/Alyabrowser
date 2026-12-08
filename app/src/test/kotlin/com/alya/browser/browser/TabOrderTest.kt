package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TabOrderTest {
    @Test
    fun closePrefersMostRecentlyUsedRemainingTab() {
        val remaining = listOf(1L, 2L, 3L)
        val recent = listOf(3L, 1L, 2L)

        assertEquals(3L, chooseTabAfterClose(remaining, recent, closingIndex = 1))
    }

    @Test
    fun closeFallsBackToAdjacentTab() {
        val remaining = listOf(1L, 3L)

        assertEquals(3L, chooseTabAfterClose(remaining, recentIds = emptyList(), closingIndex = 1))
        assertEquals(3L, chooseTabAfterClose(remaining, recentIds = emptyList(), closingIndex = 9))
    }

    @Test
    fun closeIgnoresStaleRecentIds() {
        val remaining = listOf(4L, 5L)
        val recent = listOf(99L, 5L, 4L)

        assertEquals(5L, chooseTabAfterClose(remaining, recent, closingIndex = 0))
        assertNull(chooseTabAfterClose(emptyList(), recent, closingIndex = 0))
    }

    @Test
    fun reordersTabsBeforeAndAfterTarget() {
        assertEquals(listOf(2L, 1L, 3L), reorderTabIds(listOf(1L, 2L, 3L), 1L, 2L))
        assertEquals(listOf(1L, 3L, 2L), reorderTabIds(listOf(1L, 2L, 3L), 2L, 3L))
        assertEquals(listOf(1L, 3L, 2L), reorderTabIds(listOf(1L, 2L, 3L), 3L, 2L))
        assertEquals(listOf(2L, 3L, 1L), reorderTabIds(listOf(1L, 2L, 3L), 1L, 3L))
    }

    @Test
    fun rejectsInvalidReorders() {
        assertNull(reorderTabIds(listOf(1L, 2L), 1L, 1L))
        assertNull(reorderTabIds(listOf(1L, 2L), 9L, 1L))
        assertNull(reorderTabIds(listOf(1L, 2L), 1L, 9L))
        assertNull(reorderTabIds(emptyList(), 1L, 2L))
    }

    @Test
    fun cyclingWrapsInBothDirections() {
        val ids = listOf(1L, 2L, 3L)

        assertEquals(2L, adjacentTabId(ids, activeId = 1L, step = 1))
        assertEquals(1L, adjacentTabId(ids, activeId = 3L, step = 1))
        assertEquals(3L, adjacentTabId(ids, activeId = 1L, step = -1))
        assertEquals(1L, adjacentTabId(ids, activeId = 2L, step = -1))
        assertEquals(1L, adjacentTabId(ids, activeId = 42L, step = 1))
        assertNull(adjacentTabId(emptyList(), activeId = 1L, step = 1))
    }
}
