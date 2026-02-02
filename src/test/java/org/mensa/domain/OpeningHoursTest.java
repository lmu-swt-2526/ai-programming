// SPDX-FileCopyrightText: 2026 Dirk Beyer <https://www.sosy-lab.org>
//
// SPDX-License-Identifier: Apache-2.0

package org.mensa.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class OpeningHoursTest {

    @Test
    void openingHoursStoresValues() {
        var hours = new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0));

        assertEquals(DayOfWeek.MONDAY, hours.day());
        assertEquals(LocalTime.of(11, 0), hours.opens());
        assertEquals(LocalTime.of(14, 0), hours.closes());
    }

    @Test
    void openingHoursRejectsNullDay() {
        assertThrows(IllegalArgumentException.class, () ->
                new OpeningHours(null, LocalTime.of(11, 0), LocalTime.of(14, 0)));
    }

    @Test
    void openingHoursRejectsNullOpens() {
        assertThrows(IllegalArgumentException.class, () ->
                new OpeningHours(DayOfWeek.MONDAY, null, LocalTime.of(14, 0)));
    }

    @Test
    void openingHoursRejectsNullCloses() {
        assertThrows(IllegalArgumentException.class, () ->
                new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), null));
    }

    @Test
    void openingHoursRejectsClosesBeforeOpens() {
        assertThrows(IllegalArgumentException.class, () ->
                new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(11, 0)));
    }

    @Test
    void openingHoursRejectsClosesEqualsOpens() {
        assertThrows(IllegalArgumentException.class, () ->
                new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(11, 0)));
    }

    @Test
    void containsTimeReturnsTrueForTimeWithinRange() {
        var hours = new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0));

        assertTrue(hours.containsTime(LocalTime.of(12, 0)));
    }

    @Test
    void containsTimeReturnsTrueForOpeningTime() {
        var hours = new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0));

        assertTrue(hours.containsTime(LocalTime.of(11, 0)));
    }

    @Test
    void containsTimeReturnsFalseForClosingTime() {
        var hours = new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0));

        assertFalse(hours.containsTime(LocalTime.of(14, 0)));
    }

    @Test
    void containsTimeReturnsFalseForTimeBeforeOpening() {
        var hours = new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0));

        assertFalse(hours.containsTime(LocalTime.of(10, 0)));
    }

    @Test
    void containsTimeReturnsFalseForTimeAfterClosing() {
        var hours = new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0));

        assertFalse(hours.containsTime(LocalTime.of(15, 0)));
    }

    @Test
    void cafeteriaStoresValues() {
        var schedule = List.of(
                new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)));
        var cafeteria = new Cafeteria("mensa-1", "Hauptmensa", schedule);

        assertEquals("mensa-1", cafeteria.id());
        assertEquals("Hauptmensa", cafeteria.name());
        assertEquals(1, cafeteria.schedule().size());
    }

    @Test
    void cafeteriaRejectsNullId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Cafeteria(null, "Hauptmensa", List.of()));
    }

    @Test
    void cafeteriaRejectsBlankId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Cafeteria("  ", "Hauptmensa", List.of()));
    }

    @Test
    void cafeteriaRejectsNullName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Cafeteria("mensa-1", null, List.of()));
    }

    @Test
    void cafeteriaRejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Cafeteria("mensa-1", "  ", List.of()));
    }

    @Test
    void cafeteriaRejectsNullSchedule() {
        assertThrows(IllegalArgumentException.class, () ->
                new Cafeteria("mensa-1", "Hauptmensa", null));
    }

    @Test
    void cafeteriaScheduleIsImmutable() {
        var schedule = new java.util.ArrayList<OpeningHours>();
        schedule.add(new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)));
        var cafeteria = new Cafeteria("mensa-1", "Hauptmensa", schedule);

        schedule.add(new OpeningHours(DayOfWeek.TUESDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)));

        assertEquals(1, cafeteria.schedule().size());
    }

    @Test
    void getHoursForDayReturnsHoursWhenPresent() {
        var mondayHours = new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0));
        var cafeteria = new Cafeteria("mensa-1", "Hauptmensa", List.of(mondayHours));

        Optional<OpeningHours> result = cafeteria.getHoursForDay(DayOfWeek.MONDAY);

        assertTrue(result.isPresent());
        assertEquals(mondayHours, result.get());
    }

    @Test
    void getHoursForDayReturnsEmptyWhenNotPresent() {
        var cafeteria = new Cafeteria("mensa-1", "Hauptmensa", List.of());

        Optional<OpeningHours> result = cafeteria.getHoursForDay(DayOfWeek.MONDAY);

        assertTrue(result.isEmpty());
    }
}
