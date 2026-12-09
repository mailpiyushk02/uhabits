/*
 * Copyright (C) 2016-2025 Álinson Santos Xavier <git@axavier.org>
 *
 * This file is part of Loop Habit Tracker.
 *
 * Loop Habit Tracker is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Loop Habit Tracker is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.isoron.uhabits.core.models

data class Reminder(
    val hour: Int,
    val minute: Int,
    val days: WeekdayList,
    /** Additional reminder times, in minutes since midnight. Share [days] with the main time. */
    val extraTimes: List<Int> = emptyList()
) {
    /** All reminder times (main + extra), as minutes since midnight, sorted and de-duplicated. */
    val allTimes: List<Int>
        get() = (listOf(hour * 60 + minute) + extraTimes).distinct().sorted()

    fun isActiveOn(weekday: Int): Boolean = days.toArray()[weekday]

    companion object {
        fun fromTimes(times: List<Int>, days: WeekdayList): Reminder? {
            val sorted = times.distinct().sorted()
            if (sorted.isEmpty()) return null
            val first = sorted.first()
            return Reminder(first / 60, first % 60, days, sorted.drop(1))
        }

        fun encodeExtraTimes(times: List<Int>): String = times.joinToString(",")

        fun decodeExtraTimes(s: String?): List<Int> =
            s.orEmpty().split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 0 until 24 * 60 }
    }
}
