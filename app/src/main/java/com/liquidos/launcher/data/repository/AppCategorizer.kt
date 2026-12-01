package com.liquidos.launcher.data.repository

import android.content.pm.ApplicationInfo
import com.liquidos.launcher.domain.model.AppCategory

object AppCategorizer {
    fun categorize(androidCategory: Int, packageName: String, label: String): AppCategory {
        return when (androidCategory) {
            ApplicationInfo.CATEGORY_GAME -> AppCategory.GAME
            ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOSIAL
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUKTIVITAS
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO,
            ApplicationInfo.CATEGORY_IMAGE,
            ApplicationInfo.CATEGORY_NEWS -> AppCategory.HIBURAN
            ApplicationInfo.CATEGORY_MAPS,
            ApplicationInfo.CATEGORY_ACCESSIBILITY -> AppCategory.UTILITAS
            else -> categorizeByKeyword(packageName.lowercase(), label.lowercase())
        }
    }

    private fun categorizeByKeyword(pkg: String, label: String): AppCategory {
        val text = "$pkg $label"
        return when {
            listOf("whatsapp", "telegram", "instagram", "facebook", "twitter", "tiktok", "chat", "messenger", "discord", "line")
                .any { it in text } -> AppCategory.SOSIAL
            listOf("game", "pubg", "mobile.legends", "genshin", "roblox", "minecraft", "freefire")
                .any { it in text } -> AppCategory.GAME
            listOf("spotify", "youtube", "netflix", "music", "video", "gallery", "photos", "camera", "twitch")
                .any { it in text } -> AppCategory.HIBURAN
            listOf("docs", "sheets", "mail", "gmail", "calendar", "notes", "office", "notion", "drive", "slack")
                .any { it in text } -> AppCategory.PRODUKTIVITAS
            else -> AppCategory.UTILITAS
        }
    }
}
