package data;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class PointSet {
    private static final double SAME_X = 1e-9;

    private final List<Point2D.Double> points = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private Point2D.Double selected;
    private int version;

    public void addChangeListener(Runnable listener) {
        listeners.add(listener);
    }

    public List<Point2D.Double> getAll() {
        return Collections.unmodifiableList(points);
    }

    public int size() {
        return points.size();
    }

    public int getVersion() {
        return version;
    }

    public Point2D.Double get(int index) {
        return points.get(index);
    }

    public Point2D.Double getSelected() {
        return selected;
    }

    public int getSelectedIndex() {
        return points.indexOf(selected);
    }

    public boolean hasX(double x) {
        return findByX(x) != null;
    }

    public Point2D.Double add(double x, double y) {
        Point2D.Double p = findByX(x);
        if (p != null) {
            p.y = y;
        } else {
            p = new Point2D.Double(x, y);
            points.add(p);
            sort();
        }
        selected = p;
        changed(true);
        return p;
    }
    public boolean move(Point2D.Double p, double x, double y) {
        Point2D.Double other = findByX(x);
        if (other != null && other != p) {
            return false;
        }
        p.setLocation(x, y);
        sort();
        changed(true);
        return true;
    }

    public void remove(Point2D.Double p) {
        points.remove(p);
        if (selected == p) {
            selected = null;
        }
        changed(true);
    }

    public void clear() {
        points.clear();
        selected = null;
        changed(true);
    }

    public void select(Point2D.Double p) {
        selected = p;
        changed(false);
    }

    public void selectShift(int shift) {
        if (points.isEmpty()) {
            return;
        }
        int index = getSelectedIndex() + shift;
        index = Math.max(0, Math.min(points.size() - 1, index));
        select(points.get(index));
    }

    private Point2D.Double findByX(double x) {
        for (Point2D.Double p : points) {
            if (Math.abs(p.x - x) < SAME_X) {
                return p;
            }
        }
        return null;
    }

    private void sort() {
        points.sort(Comparator.comparingDouble(p -> p.x));
    }

    private void changed(boolean pointsChanged) {
        if (pointsChanged) {
            version++;
        }
        for (Runnable listener : listeners) {
            listener.run();
        }
    }
}
