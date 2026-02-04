// SPDX-FileCopyrightText: 2026 Dirk Beyer <https://www.sosy-lab.org>
//
// SPDX-License-Identifier: Apache-2.0

package org.mensa;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.mensa.domain.Cafeteria;
import org.mensa.domain.OpeningHours;
import org.mensa.domain.OpeningHoursService;
import org.mensa.infrastructure.ui.MainFrame;

/** Application entry point that wires together domain and UI components. */
public class Main {

  private final Cafeteria cafeteria;
  private final OpeningHoursService service;

  /** Creates the application with a sample cafeteria. */
  public Main() {
    this.service = new OpeningHoursService();
    this.cafeteria = createSampleCafeteria();
  }

  /** Launches the application. */
  public static void main(String[] args) {
    Main app = new Main();
    app.run();
  }

  /** Opens the main window. */
  public void run() {
    MainFrame frame = new MainFrame(cafeteria, service);
    frame.launch();
  }

  private Cafeteria createSampleCafeteria() {
    List<OpeningHours> schedule =
        List.of(
            new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)),
            new OpeningHours(DayOfWeek.TUESDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)),
            new OpeningHours(DayOfWeek.WEDNESDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)),
            new OpeningHours(DayOfWeek.THURSDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)),
            new OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)));
    return new Cafeteria("mensa-garching", "Mensa Garching", schedule);
  }
}
