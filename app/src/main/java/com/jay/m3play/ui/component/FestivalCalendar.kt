/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import java.util.Calendar
import java.util.Locale

/**
 * Small offline calendar of popular Indian festivals.
 * The greeting card uses it to show today's festival or the next upcoming one.
 */
object FestivalCalendar {
    private val festivals: Map<String, String> = mapOf(
        // 2026
        "2026-01-01" to "New Year",
        "2026-01-13" to "Lohri",
        "2026-01-14" to "Makar Sankranti",
        "2026-01-26" to "Republic Day",
        "2026-02-15" to "Maha Shivratri",
        "2026-03-03" to "Holi",
        "2026-03-20" to "Eid-ul-Fitr",
        "2026-03-26" to "Ram Navami",
        "2026-04-03" to "Good Friday",
        "2026-04-13" to "Baisakhi",
        "2026-05-01" to "Buddha Purnima",
        "2026-05-27" to "Bakrid",
        "2026-06-26" to "Muharram",
        "2026-08-15" to "Independence Day",
        "2026-08-28" to "Raksha Bandhan",
        "2026-09-04" to "Janmashtami",
        "2026-09-14" to "Ganesh Chaturthi",
        "2026-10-02" to "Gandhi Jayanti",
        "2026-10-20" to "Dussehra",
        "2026-10-29" to "Karwa Chauth",
        "2026-11-08" to "Diwali",
        "2026-11-10" to "Bhai Dooj",
        "2026-11-15" to "Chhath Puja",
        "2026-11-24" to "Guru Nanak Jayanti",
        "2026-12-25" to "Christmas",
        // 2027
        "2027-01-01" to "New Year",
        "2027-01-13" to "Lohri",
        "2027-01-14" to "Makar Sankranti",
        "2027-01-26" to "Republic Day",
        "2027-03-06" to "Maha Shivratri",
        "2027-03-22" to "Holi",
        "2027-03-26" to "Good Friday",
        "2027-04-14" to "Baisakhi",
        "2027-08-15" to "Independence Day",
        "2027-08-17" to "Raksha Bandhan",
        "2027-09-15" to "Ganesh Chaturthi",
        "2027-10-02" to "Gandhi Jayanti",
        "2027-10-29" to "Diwali",
        "2027-11-14" to "Guru Nanak Jayanti",
        "2027-12-25" to "Christmas",
    )

    /**
     * Returns the today's festival or the next one within [days] days as
     * name to days-from-today.
     */
    fun upcoming(days: Int = 14, from: Calendar = Calendar.getInstance()): Pair<String, Int>? {
        val calendar = from.clone() as Calendar
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        for (offset in 0..days) {
            val key = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH),
            )
            festivals[key]?.let { return it to offset }
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        return null
    }
}
