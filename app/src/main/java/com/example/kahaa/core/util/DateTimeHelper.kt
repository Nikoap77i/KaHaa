package com.example.kahaa.core.util

import com.example.kahaa.domain.model.EventStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Utilitas tanggal/waktu yang kompatibel dengan minSdk 24 (ISO-8601 UTC & format tampilan Indonesia).
 */
object DateTimeHelper {
    private val indonesiaLocale = Locale.forLanguageTag("id-ID")
    private val utcZone = TimeZone.getTimeZone("UTC")
    private val localZone = TimeZone.getDefault()

    private val isoFormats = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd'T'HH:mm",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd HH:mm"
    )

    private val fractionalSecondsRegex = Regex("\\.(\\d{3})\\d*")

    fun nowIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = utcZone
        }
        return sdf.format(Date())
    }

    fun fromEpochMillisIso(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = utcZone
        }
        return sdf.format(Date(millis))
    }

    fun parseToMillis(raw: String): Long? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val normalized = trimmed.replace(fractionalSecondsRegex, ".$1")
        for (pattern in isoFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    timeZone = if (pattern.endsWith("'Z'")) utcZone else localZone
                }
                val parsed = sdf.parse(normalized)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // Coba pola berikutnya
            }
        }
        return null
    }

    /**
     * Menghitung status event aktual berdasarkan waktu saat ini terhadap startDate..endDate.
     */
    fun computeEventStatus(
        startDateIso: String,
        endDateIso: String,
        nowMillis: Long = System.currentTimeMillis()
    ): EventStatus {
        val start = parseToMillis(startDateIso)
        val end = parseToMillis(endDateIso)
        if (start == null || end == null) return EventStatus.UPCOMING
        return when {
            nowMillis < start -> EventStatus.UPCOMING
            nowMillis <= end -> EventStatus.ACTIVE
            else -> EventStatus.FINISHED
        }
    }

    fun formatReadableDateTime(raw: String): String {
        val millis = parseToMillis(raw) ?: return raw
        val sdf = SimpleDateFormat("dd MMM yyyy, HH.mm", indonesiaLocale).apply {
            timeZone = localZone
        }
        return sdf.format(Date(millis))
    }

    fun formatInputDateTime(raw: String): String {
        val millis = parseToMillis(raw) ?: return raw
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
            timeZone = localZone
        }
        return sdf.format(Date(millis))
    }

    fun formatShortEventWindow(startDate: String, endDate: String, status: EventStatus): String {
        return when (status) {
            EventStatus.ACTIVE -> "Berakhir ${formatReadableDateTime(endDate)}"
            EventStatus.UPCOMING -> "Mulai ${formatReadableDateTime(startDate)}"
            EventStatus.FINISHED -> "Selesai ${formatReadableDateTime(endDate)}"
        }
    }

    fun formatSecondsAsDuration(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val minutes = safe / 60
        val seconds = safe % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
