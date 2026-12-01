package com.liquidos.launcher.data.repository

import android.content.pm.ApplicationInfo
import com.liquidos.launcher.domain.model.AppCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class AppCategorizerTest {

    @Test
    fun `maps android category constants first`() {
        assertEquals(
            AppCategory.GAME,
            AppCategorizer.categorize(ApplicationInfo.CATEGORY_GAME, "com.example.foo", "Foo")
        )
        assertEquals(
            AppCategory.SOSIAL,
            AppCategorizer.categorize(ApplicationInfo.CATEGORY_SOCIAL, "com.example.bar", "Bar")
        )
        assertEquals(
            AppCategory.PRODUKTIVITAS,
            AppCategorizer.categorize(ApplicationInfo.CATEGORY_PRODUCTIVITY, "com.example.baz", "Baz")
        )
    }

    @Test
    fun `falls back to keyword matching when category is undefined`() {
        assertEquals(
            AppCategory.SOSIAL,
            AppCategorizer.categorize(ApplicationInfo.CATEGORY_UNDEFINED, "com.whatsapp", "WhatsApp")
        )
        assertEquals(
            AppCategory.HIBURAN,
            AppCategorizer.categorize(ApplicationInfo.CATEGORY_UNDEFINED, "com.spotify.music", "Spotify")
        )
        assertEquals(
            AppCategory.UTILITAS,
            AppCategorizer.categorize(ApplicationInfo.CATEGORY_UNDEFINED, "com.android.calculator2", "Calculator")
        )
    }
}
