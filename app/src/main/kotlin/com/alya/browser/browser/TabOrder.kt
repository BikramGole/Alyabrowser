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

/** Moves [draggedId] to the position of [targetId], returning null when the move is invalid. */
internal fun reorderTabIds(
    tabIds: List<Long>,
    draggedId: Long,
    targetId: Long,
): List<Long>? {
    if (draggedId == targetId) return null
    val from = tabIds.indexOf(draggedId)
    val to = tabIds.indexOf(targetId)
    if (from < 0 || to < 0) return null
    val reordered = tabIds.toMutableList()
    reordered.removeAt(from)
    val targetIndex = reordered.indexOf(targetId)
    if (targetIndex < 0) return null
    reordered.add(if (from < to) targetIndex + 1 else targetIndex, draggedId)
    return reordered
}
