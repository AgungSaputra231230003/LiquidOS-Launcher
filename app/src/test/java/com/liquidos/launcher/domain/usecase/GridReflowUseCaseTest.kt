package com.liquidos.launcher.domain.usecase

import com.liquidos.launcher.domain.model.AppCategory
import com.liquidos.launcher.domain.model.AppItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GridReflowUseCaseTest {

    private fun app(n: Int) = AppItem.SingleApp(
        packageName = "com.test.app$n",
        activityName = "Main$n",
        label = "App $n",
        category = AppCategory.UTILITAS
    )

    @Test
    fun `reorder auto-reflows items without gaps`() {
        val list = listOf(app(1), app(2), app(3), app(4))
        val reordered = GridReflowUseCase.reorder(list, fromIndex = 0, toIndex = 2)
        assertEquals(listOf("App 2", "App 3", "App 1", "App 4"), reordered.map { it.label })
    }

    @Test
    fun `mergeIntoFolder combines two apps into a folder`() {
        val a1 = app(1)
        val a2 = app(2)
        val result = GridReflowUseCase.mergeIntoFolder(listOf(a1, a2, app(3)), a1.id, a2.id, "Sosial")
        assertEquals(2, result.size)
        val folder = result.first() as AppItem.AppFolder
        assertEquals("Sosial", folder.label)
        assertEquals(listOf(a2, a1), folder.apps)
    }

    @Test
    fun `moveMultiSelect moves bundled apps together to target index`() {
        val a1 = app(1)
        val a2 = app(2)
        val a3 = app(3)
        val a4 = app(4)
        val result = GridReflowUseCase.moveMultiSelect(listOf(a1, a2, a3, a4), setOf(a1.id, a3.id), targetIndex = 2)
        assertEquals(listOf("App 2", "App 4", "App 1", "App 3"), result.map { it.label })
    }

    @Test
    fun `renameFolder updates folder name and ignores blank`() {
        val folder = AppItem.AppFolder("f1", "Old", listOf(app(1), app(2)))
        val renamed = GridReflowUseCase.renameFolder(listOf(folder), "f1", "Kerja")
        assertEquals("Kerja", renamed.first().label)
        val unchanged = GridReflowUseCase.renameFolder(renamed, "f1", "   ")
        assertTrue(unchanged.first().label == "Kerja")
    }
}
