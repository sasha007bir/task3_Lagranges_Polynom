package ui;

import canvas.Coordinates;
import canvas.ImageCanvas;
import data.PointSet;
import interpolation.LagrangePolynomial;
import shapes.Axes;
import shapes.FunctionGraph;
import shapes.PointMarker;

import javax.swing.*;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.List;
import java.util.Locale;

public class CurvePanel extends JPanel {
    private static final int GRAB_RADIUS = 8;
    private static final String HINT = "чтобы создать новую точку, надо кликнуть, чтобы тянуть точку - двигать, показать ближайшую точку кривой - надо навести курсор на график";

    private final PointSet points;
    private final JLabel status;
    private final int width;
    private final int height;
    private final Coordinates coords;
    private final ImageCanvas canvas;

    private FunctionGraph graph;
    private int builtVersion = -1;
    private double[] nearest;
    private Point2D.Double dragged;

    public CurvePanel(PointSet points, JLabel status, int width, int height) {
        this.points = points;
        this.status = status;
        this.width = width;
        this.height = height;
        this.coords = new Coordinates(width / 2.0, height / 2.0, 40);
        this.canvas = new ImageCanvas(width, height, Color.WHITE);
        setPreferredSize(new Dimension(width, height));
        status.setText(HINT);

        points.addChangeListener(() -> {
            rebuildGraphIfNeeded();
            repaint();
        });
        rebuildGraphIfNeeded();

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragged = findNear(e.getX(), e.getY());
                if (dragged != null) {
                    points.select(dragged);
                } else {
                    points.add(round2(coords.toMathX(e.getX())), round2(coords.toMathY(e.getY())));
                }
                showNearest(e.getX(), e.getY());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragged != null) {
                    points.move(dragged, round2(coords.toMathX(e.getX())), round2(coords.toMathY(e.getY())));
                }
                showNearest(e.getX(), e.getY());
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                showNearest(e.getX(), e.getY());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragged = null;
            }

            @Override
            public void mouseExited(MouseEvent e) {
                nearest = null;
                status.setText(HINT);
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        canvas.clear();

        new Axes(coords, width, height, Color.GRAY).draw(canvas);
        if (graph != null) {
            graph.draw(canvas);
        }

        for (Point2D.Double p : points.getAll()) {
            int sx = (int) Math.round(coords.toScreenX(p.x));
            int sy = (int) Math.round(coords.toScreenY(p.y));
            if (p == points.getSelected()) {
                new PointMarker(sx, sy, Color.ORANGE, 6).draw(canvas);
            }
            new PointMarker(sx, sy, Color.RED).draw(canvas);
        }

        if (nearest != null) {
            new PointMarker((int) Math.round(nearest[0]), (int) Math.round(nearest[1]),
                    new Color(0, 160, 0), 2).draw(canvas);
        }

        g.drawImage(canvas.toImage(), 0, 0, null);
        drawLabels(g);
    }
    private void drawLabels(Graphics g) {
        g.setColor(Color.DARK_GRAY);
        FontMetrics fm = g.getFontMetrics();
        int ox = (int) Math.round(coords.toScreenX(0));
        int oy = (int) Math.round(coords.toScreenY(0));

        for (int k = (int) Math.ceil(coords.toMathX(0)); k <= (int) Math.floor(coords.toMathX(width)); k++) {
            String s = String.valueOf(k);
            int left = (int) Math.round(coords.toScreenX(k)) - fm.stringWidth(s) / 2;
            if (k != 0 && left >= 0 && left + fm.stringWidth(s) <= width) {
                g.drawString(s, left, oy + 17);
            }
        }
        for (int k = (int) Math.ceil(coords.toMathY(height)); k <= (int) Math.floor(coords.toMathY(0)); k++) {
            if (k != 0) {
                g.drawString(String.valueOf(k), ox + 7, (int) Math.round(coords.toScreenY(k)) + 4);
            }
        }
        g.drawString("0", ox + 7, oy + 17);
    }
    private void rebuildGraphIfNeeded() {
        if (builtVersion == points.getVersion()) {
            return;
        }
        builtVersion = points.getVersion();
        nearest = null;

        List<Point2D.Double> list = points.getAll();
        if (list.isEmpty()) {
            graph = null;
            return;
        }
        double[] xs = new double[list.size()];
        double[] ys = new double[list.size()];
        for (int i = 0; i < list.size(); i++) {
            xs[i] = list.get(i).x;
            ys[i] = list.get(i).y;
        }
        graph = new FunctionGraph(new LagrangePolynomial(xs, ys), coords, width, Color.BLUE);
    }
    private void showNearest(int mouseX, int mouseY) {
        nearest = (graph == null) ? null : graph.findNearest(mouseX, mouseY);
        if (nearest == null) {
            status.setText(HINT);
        } else {
            double distance = Math.hypot(nearest[0] - mouseX, nearest[1] - mouseY);
            status.setText(String.format(Locale.US,
                    "ближайшая точка кривой: x = %.2f, y = %.2f (до курсора %.0f px)",
                    coords.toMathX(nearest[0]), coords.toMathY(nearest[1]), distance));
        }
        repaint();
    }
    private Point2D.Double findNear(int mouseX, int mouseY) {
        Point2D.Double best = null;
        double bestDist = GRAB_RADIUS;
        for (Point2D.Double p : points.getAll()) {
            double dist = Math.hypot(coords.toScreenX(p.x) - mouseX, coords.toScreenY(p.y) - mouseY);
            if (dist <= bestDist) {
                bestDist = dist;
                best = p;
            }
        }
        return best;
    }

    private static double round2(double v) {
        return Math.round(v * 100) / 100.0;
    }
}
