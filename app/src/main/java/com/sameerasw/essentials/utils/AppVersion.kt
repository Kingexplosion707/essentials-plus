package com.sameerasw.essentials.utils

import com.sameerasw.essentials.BuildConfig

data class AppVersion(
    val numbers: List<Int>,
    val preRelease: List<String>,
) : Comparable<AppVersion> {
    override fun compareTo(other: AppVersion): Int {
        for (index in 0 until maxOf(numbers.size, other.numbers.size)) {
            val result = numbers.getOrElse(index) { 0 }.compareTo(other.numbers.getOrElse(index) { 0 })
            if (result != 0) return result
        }
        if (preRelease.isEmpty() || other.preRelease.isEmpty()) {
            return other.preRelease.size.coerceAtMost(1) - preRelease.size.coerceAtMost(1)
        }
        for (index in 0 until minOf(preRelease.size, other.preRelease.size)) {
            val result = compareIdentifier(preRelease[index], other.preRelease[index])
            if (result != 0) return result
        }
        return preRelease.size.compareTo(other.preRelease.size)
    }

    private fun compareIdentifier(
        first: String,
        second: String,
    ): Int {
        val a = first.toIntOrNull()
        val b = second.toIntOrNull()
        return if (a != null && b != null) a.compareTo(b) else first.compareTo(second)
    }

    companion object {
        val alwaysOfferDownload: Boolean
            get() = BuildConfig.DEBUG || isPreRelease(BuildConfig.VERSION_NAME)

        fun parse(value: String): AppVersion {
            val parts = value.trim().removePrefix("v").split("-", limit = 2)
            return AppVersion(
                numbers = parts[0].split(".").map { it.toIntOrNull() ?: 0 },
                preRelease = parts.getOrNull(1)?.split(".").orEmpty(),
            )
        }

        fun isNewer(
            current: String,
            latest: String,
        ): Boolean = versionOrder.compare(latest, current) > 0

        /** Plus: the build number of an Essentials Plus version (…-plus.N), or null for the original's. */
        fun plusBuild(value: String): Int? = value.substringAfterLast("-plus.", "").toIntOrNull()

        /** Plus: "-plus.N" alone doesn't make a version a pre-release. */
        fun isPreRelease(value: String): Boolean = parse(value.substringBeforeLast("-plus.")).preRelease.isNotEmpty()

        /** Plus: Essentials Plus builds go by their build number, and come after any original version. */
        val versionOrder: Comparator<String> =
            compareBy<String> { plusBuild(it) ?: -1 }.thenBy { parse(it) }
    }
}
