// SPDX-FileCopyrightText: 2026 Dirk Beyer <https://www.sosy-lab.org>
//
// SPDX-License-Identifier: Apache-2.0

package org.mensa.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class OpeningHoursServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Europe/Berlin");

    private Clock fixedClock(LocalDateTime dateTime) {
        return Clock.fixed(dateTime.atZone(ZONE).toInstant(), ZONE);
    }

    private Cafeteria createWeekdayCafeteria() {
        return new Cafeteria("mensa-1", "Hauptmensa", List.of(
                new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)),
                new OpeningHours(DayOfWeek.TUESDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)),
                new OpeningHours(DayOfWeek.WEDNESDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)),
                new OpeningHours(DayOfWeek.THURSDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)),
                new OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(11, 0), LocalTime.of(14, 0))
        ));
    }

    @Test
    void isOpenAtReturnsTrueWhenOpen() {
        var cafeteria = createWeekdayCafeteria();
        var service = new OpeningHoursService();

        assertTrue(service.isOpenAt(cafeteria, DayOfWeek.MONDAY, LocalTime.of(12, 0)));
    }

    @Test
    void isOpenAtReturnsFalseWhenClosed() {
        var cafeteria = createWeekdayCafeteria();
        var service = new OpeningHoursService();

        assertFalse(service.isOpenAt(cafeteria, DayOfWeek.MONDAY, LocalTime.of(15, 0)));
    }

    @Test
    void isOpenAtReturnsFalseOnClosedDay() {
        var cafeteria = createWeekdayCafeteria();
        var service = new OpeningHoursService();

        assertFalse(service.isOpenAt(cafeteria, DayOfWeek.SATURDAY, LocalTime.of(12, 0)));
    }

    @Test
    void isOpenNowReturnsTrueWhenCurrentlyOpen() {
        var cafeteria = createWeekdayCafeteria();
        // Monday at 12:00
        var clock = fixedClock(LocalDateTime.of(2026, 2, 2, 12, 0)); // 2026-02-02 is a Monday
        var service = new OpeningHoursService(clock);

        assertTrue(service.isOpenNow(cafeteria));
    }

    @Test
    void isOpenNowReturnsFalseWhenCurrentlyClosed() {
        var cafeteria = createWeekdayCafeteria();
        // Monday at 16:00
        var clock = fixedClock(LocalDateTime.of(2026, 2, 2, 16, 0));
        var service = new OpeningHoursService(clock);

        assertFalse(service.isOpenNow(cafeteria));
    }

    @Test
    void isOpenNowReturnsFalseOnClosedDay() {
        var cafeteria = createWeekdayCafeteria();
        // Saturday at 12:00 (2026-02-07)
        var clock = fixedClock(LocalDateTime.of(2026, 2, 7, 12, 0));
        var service = new OpeningHoursService(clock);

        assertFalse(service.isOpenNow(cafeteria));
    }

    @Test
    void getNextOpenTimeReturnsLaterTodayIfBeforeOpening() {
        var cafeteria = createWeekdayCafeteria();
        // Monday at 09:00 (before opening)
        var clock = fixedClock(LocalDateTime.of(2026, 2, 2, 9, 0));
        var service = new OpeningHoursService(clock);

        Optional<LocalDateTime> next = service.getNextOpenTime(cafeteria);

        assertTrue(next.isPresent());
        assertEquals(LocalDateTime.of(2026, 2, 2, 11, 0), next.get());
    }

    @Test
    void getNextOpenTimeReturnsNextDayIfAfterClosing() {
        var cafeteria = createWeekdayCafeteria();
        // Monday at 16:00 (after closing)
        var clock = fixedClock(LocalDateTime.of(2026, 2, 2, 16, 0));
        var service = new OpeningHoursService(clock);

        Optional<LocalDateTime> next = service.getNextOpenTime(cafeteria);

        assertTrue(next.isPresent());
        assertEquals(LocalDateTime.of(2026, 2, 3, 11, 0), next.get());
    }

    @Test
    void getNextOpenTimeSkipsClosedDays() {
        var cafeteria = createWeekdayCafeteria();
        // Saturday at 12:00 - next open day is Monday
        var clock = fixedClock(LocalDateTime.of(2026, 2, 7, 12, 0));
        var service = new OpeningHoursService(clock);

        Optional<LocalDateTime> next = service.getNextOpenTime(cafeteria);

        assertTrue(next.isPresent());
        assertEquals(LocalDateTime.of(2026, 2, 9, 11, 0), next.get());
    }

    @Test
    void getNextOpenTimeReturnsEmptyForEmptySchedule() {
        var cafeteria = new Cafeteria("mensa-1", "Hauptmensa", List.of());
        var service = new OpeningHoursService();

        Optional<LocalDateTime> next = service.getNextOpenTime(cafeteria);

        assertTrue(next.isEmpty());
    }
}
