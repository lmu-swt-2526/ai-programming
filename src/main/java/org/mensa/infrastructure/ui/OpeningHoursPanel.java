// SPDX-FileCopyrightText: 2026 Dirk Beyer <https://www.sosy-lab.org>
//
// SPDX-License-Identifier: Apache-2.0

package org.mensa.infrastructure.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.TextStyle;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import org.mensa.domain.Cafeteria;
import org.mensa.domain.OpeningHours;
import org.mensa.domain.OpeningHoursService;

/**
 * Panel displaying cafeteria opening hours and current status.
 */
public class OpeningHoursPanel extends JPanel {

    private final Cafeteria cafeteria;
    private final OpeningHoursService service;
    private final JLabel statusLabel;

    public OpeningHoursPanel(Cafeteria cafeteria, OpeningHoursService service) {
        this.cafeteria = cafeteria;
        this.service = service;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createTitlePanel(), BorderLayout.NORTH);
        add(createSchedulePanel(), BorderLayout.CENTER);
        statusLabel = createStatusLabel();
        add(statusLabel, BorderLayout.SOUTH);

        updateStatus();
    }

    private JPanel createTitlePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel(cafeteria.name());
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(titleLabel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSchedulePanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Opening Hours"));

        for (OpeningHours hours : cafeteria.schedule()) {
            String dayName = hours.day().getDisplayName(TextStyle.FULL, Locale.GERMAN);
            JLabel dayLabel = new JLabel(dayName + ":");
            dayLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

            String timeRange = hours.opens() + " - " + hours.closes();
            JLabel timeLabel = new JLabel(timeRange);
            timeLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

            panel.add(dayLabel);
            panel.add(timeLabel);
        }

        return panel;
    }

    private JLabel createStatusLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return label;
    }

    public void updateStatus() {
        if (service.isOpenNow(cafeteria)) {
            statusLabel.setText("OPEN");
            statusLabel.setBackground(new Color(144, 238, 144));
            statusLabel.setForeground(new Color(0, 100, 0));
        } else {
            String text = "CLOSED";
            service.getNextOpenTime(cafeteria).ifPresent(nextOpen ->
                    statusLabel.setToolTipText("Next opening: " + nextOpen));
            statusLabel.setText(text);
            statusLabel.setBackground(new Color(255, 182, 193));
            statusLabel.setForeground(new Color(139, 0, 0));
        }
    }
}
