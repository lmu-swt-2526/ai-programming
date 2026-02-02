// SPDX-FileCopyrightText: 2026 Dirk Beyer <https://www.sosy-lab.org>
//
// SPDX-License-Identifier: Apache-2.0

package org.mensa.domain;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

/**
 * Domain service for querying cafeteria opening hours.
 */
public class OpeningHoursService {

    private final Clock clock;

    public OpeningHoursService(Clock clock) {
        this.clock = clock;
    }

    public OpeningHoursService() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Checks if the cafeteria is open at a specific day and time.
     */
    public boolean isOpenAt(Cafeteria cafeteria, DayOfWeek day, LocalTime time) {
        return cafeteria.getHoursForDay(day)
                .map(hours -> hours.containsTime(time))
                .orElse(false);
    }

    /**
     * Checks if the cafeteria is currently open.
     */
    public boolean isOpenNow(Cafeteria cafeteria) {
        LocalDateTime now = LocalDateTime.now(clock);
        return isOpenAt(cafeteria, now.getDayOfWeek(), now.toLocalTime());
    }

    /**
     * Finds the next time the cafeteria opens, starting from now.
     * Returns empty if the cafeteria has no opening hours scheduled.
     */
    public Optional<LocalDateTime> getNextOpenTime(Cafeteria cafeteria) {
        if (cafeteria.schedule().isEmpty()) {
            return Optional.empty();
        }

        LocalDateTime now = LocalDateTime.now(clock);
        DayOfWeek today = now.getDayOfWeek();
        LocalTime currentTime = now.toLocalTime();

        // Check if still open later today
        Optional<OpeningHours> todayHours = cafeteria.getHoursForDay(today);
        if (todayHours.isPresent() && currentTime.isBefore(todayHours.get().opens())) {
            return Optional.of(now.toLocalDate().atTime(todayHours.get().opens()));
        }

        // Check the next 7 days
        for (int daysAhead = 1; daysAhead <= 7; daysAhead++) {
            DayOfWeek checkDay = today.plus(daysAhead);
            Optional<OpeningHours> hours = cafeteria.getHoursForDay(checkDay);
            if (hours.isPresent()) {
                return Optional.of(now.toLocalDate().plusDays(daysAhead).atTime(hours.get().opens()));
            }
        }

        return Optional.empty();
    }
}
