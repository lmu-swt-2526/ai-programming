// SPDX-FileCopyrightText: 2026 Dirk Beyer <https://www.sosy-lab.org>
//
// SPDX-License-Identifier: Apache-2.0

package org.mensa.infrastructure.ui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import org.mensa.domain.Cafeteria;
import org.mensa.domain.OpeningHoursService;

/** Main application window displaying cafeteria information. */
public class MainFrame extends JFrame {

  private static final int STATUS_UPDATE_INTERVAL_MS = 60_000;

  private final OpeningHoursPanel openingHoursPanel;

  /** Creates the main window for the given cafeteria. */
  public MainFrame(Cafeteria cafeteria, OpeningHoursService service) {
    super("MensaApp - " + cafeteria.name());

    openingHoursPanel = new OpeningHoursPanel(cafeteria, service);
    add(openingHoursPanel);

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(400, 350);
    setLocationRelativeTo(null);

    startStatusUpdateTimer();
  }

  private void startStatusUpdateTimer() {
    Timer timer = new Timer(STATUS_UPDATE_INTERVAL_MS, e -> openingHoursPanel.updateStatus());
    timer.start();
  }

  /** Makes the window visible on the EDT. */
  public void launch() {
    SwingUtilities.invokeLater(() -> setVisible(true));
  }
}
