package ui;

import data.PointSet;

import javax.swing.*;
import java.awt.BorderLayout;

public class CurveWindow extends JFrame {

    public CurveWindow(String title, int width, int height) {
        super(title);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        PointSet points = new PointSet();
        points.add(-8, -2);
        points.add(-4, 3);
        points.add(0, -1);
        points.add(4, 3);
        points.add(8, -2);
        points.select(null);

        JLabel status = new JLabel();
        add(new CurvePanel(points, status, width, height), BorderLayout.CENTER);
        add(new PointsPanel(points), BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }
}
