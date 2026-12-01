package com.liquidos.launcher.domain.usecase

import com.liquidos.launcher.domain.model.AppItem

/**
 * Pure grid physics operations: auto-reflow reorder, drag-to-merge folder,
 * folder rename, item removal, and multi-select batch move.
 */
object GridReflowUseCase {

    fun reorder(items: List<AppItem>, fromIndex: Int, toIndex: Int): List<AppItem> {
        if (fromIndex == toIndex || fromIndex !in items.indices || toIndex !in items.indices) {
            return items
        }
        val mutable = items.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        return mutable
    }

    fun mergeIntoFolder(
        items: List<AppItem>,
        draggedId: String,
        targetId: String,
        defaultFolderName: String = "Folder"
    ): List<AppItem> {
        if (draggedId == targetId) return items
        val dragged = items.firstOrNull { it.id == draggedId } as? AppItem.SingleApp ?: return items
        val targetIndex = items.indexOfFirst { it.id == targetId }
        if (targetIndex == -1) return items

        val updatedTarget = when (val target = items[targetIndex]) {
            is AppItem.SingleApp -> AppItem.AppFolder(
                id = "folder_${target.packageName}_${dragged.packageName}",
                label = defaultFolderName,
                apps = listOf(target, dragged)
            )
            is AppItem.AppFolder -> {
                if (target.apps.any { it.id == dragged.id }) return items
                target.copy(apps = target.apps + dragged)
            }
        }

        return items.mapNotNull { item ->
            when (item.id) {
                draggedId -> null
                targetId -> updatedTarget
                else -> item
            }
        }
    }

    fun renameFolder(items: List<AppItem>, folderId: String, newName: String): List<AppItem> {
        val trimmed = newName.trim().ifBlank { return items }
        return items.map { item ->
            if (item is AppItem.AppFolder && item.id == folderId) item.copy(label = trimmed) else item
        }
    }

    fun removeItem(items: List<AppItem>, itemId: String): List<AppItem> {
        return items.filterNot { it.id == itemId }
    }

    fun moveMultiSelect(
        items: List<AppItem>,
        selectedIds: Set<String>,
        targetIndex: Int
    ): List<AppItem> {
        if (selectedIds.isEmpty()) return items
        val selected = items.filter { it.id in selectedIds }
        if (selected.isEmpty()) return items
        val remaining = items.filterNot { it.id in selectedIds }.toMutableList()
        val safeIndex = targetIndex.coerceIn(0, remaining.size)
        remaining.addAll(safeIndex, selected)
        return remaining
    }
}
