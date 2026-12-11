package com.example.acebook

import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

fun formatRelativeTime(dateTimeString: String): String {
    val instant = try {
        Instant.parse(dateTimeString)
    } catch (e: Exception) {
        return ""
    }

    val diff = Clock.System.now() - instant
    val isFuture = diff.isNegative()
    val absDiff = diff.absoluteValue

    if (absDiff < 1.minutes) {
        return if (isFuture) "in <1m" else "just now"
    }

    val amount = when {
        absDiff < 1.hours -> "${absDiff.inWholeMinutes}m"
        absDiff < 1.days -> "${absDiff.inWholeHours}h"
        absDiff < 7.days -> "${absDiff.inWholeDays}d"
        absDiff < 30.days -> "${absDiff.inWholeDays / 7}w"
        absDiff < 365.days -> "${absDiff.inWholeDays / 30}mo"
        else -> "${absDiff.inWholeDays / 365}y"
    }

    return if (isFuture) "in $amount" else "$amount ago"
}