// SPDX-FileCopyrightText: 2026 Dirk Beyer <https://www.sosy-lab.org>
//
// SPDX-License-Identifier: Apache-2.0

package org.mensa.domain;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Value object representing the opening hours for a single day.
 *
 * @param day the day of the week
 * @param opens the opening time
 * @param closes the closing time
 */
public record OpeningHours(DayOfWeek day, LocalTime opens, LocalTime closes) {

    public OpeningHours {
        if (day == null) {
            throw new IllegalArgumentException("day must not be null");
        }
        if (opens == null) {
            throw new IllegalArgumentException("opens must not be null");
        }
        if (closes == null) {
            throw new IllegalArgumentException("closes must not be null");
        }
        if (!closes.isAfter(opens)) {
            throw new IllegalArgumentException("closes must be after opens");
        }
    }

    /**
     * Checks if the given time falls within these opening hours.
     *
     * @param time the time to check
     * @return true if the time is between opens (inclusive) and closes (exclusive)
     */
    public boolean containsTime(LocalTime time) {
        return !time.isBefore(opens) && time.isBefore(closes);
    }
}
