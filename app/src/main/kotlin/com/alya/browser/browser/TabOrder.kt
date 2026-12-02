package com.alya.browser.browser

/** Picks the tab to activate after closing [closingId], preferring the most recently used tab. */
internal fun chooseTabAfterClose(
    remainingIds: List<Long>,
    recentIds: List<Long>,
    closingIndex: Int,
): Long? {
    if (remainingIds.isEmpty()) return null
    recentIds.firstOrNull { it in remainingIds }?.let { return it }
    return remainingIds.getOrNull(closingIndex.coerceIn(0, remainingIds.lastIndex))
}

/** Returns the tab [step] positions away from [activeId], wrapping at both ends. */
internal fun adjacentTabId(
    tabIds: List<Long>,
    activeId: Long,
    step: Int,
): Long? {
    if (tabIds.isEmpty()) return null
    val index = tabIds.indexOf(activeId)
    if (index < 0) return tabIds.first()
    return tabIds[Math.floorMod(index + step, tabIds.size)]
}
