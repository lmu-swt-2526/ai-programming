// SPDX-FileCopyrightText: 2026 Dirk Beyer <https://www.sosy-lab.org>
//
// SPDX-License-Identifier: Apache-2.0

package org.mensa.domain;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

/**
 * Entity representing a cafeteria with its weekly schedule.
 *
 * @param id unique identifier
 * @param name display name
 * @param schedule list of opening hours for each open day
 */
public record Cafeteria(String id, String name, List<OpeningHours> schedule) {

    public Cafeteria {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be null or blank");
        }
        if (schedule == null) {
            throw new IllegalArgumentException("schedule must not be null");
        }
        schedule = List.copyOf(schedule);
    }

    /**
     * Finds the opening hours for a specific day.
     *
     * @param day the day to look up
     * @return the opening hours if the cafeteria is open on that day
     */
    public Optional<OpeningHours> getHoursForDay(DayOfWeek day) {
        return schedule.stream()
                .filter(hours -> hours.day() == day)
                .findFirst();
    }
}
