package ui;

import data.PointSet;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.geom.Point2D;
import java.util.Locale;
public class PointsPanel extends JPanel {
    private static final double LIMIT = 1000;

    private final PointSet points;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> list = new JList<>(listModel);
    private final JTextField xField = new JTextField(5);
    private final JTextField yField = new JTextField(5);
    private final JLabel countLabel = new JLabel();
    private final JLabel message = new JLabel(" ");
    private boolean updating;

    public PointsPanel(PointSet points) {
        this.points = points;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setPreferredSize(new Dimension(260, 0));

        add(countLabel, BorderLayout.NORTH);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(0, 1, 4, 4));
        JPanel fields = new JPanel(new GridLayout(1, 4, 4, 0));
        fields.add(new JLabel("x:", SwingConstants.RIGHT));
        fields.add(xField);
        fields.add(new JLabel("y:", SwingConstants.RIGHT));
        fields.add(yField);
        bottom.add(fields);

        JButton addButton = new JButton("Добавить / заменить");
        JButton removeButton = new JButton("Удалить выбранную");
        JButton prevButton = new JButton("◄ Назад");
        JButton nextButton = new JButton("Вперёд ►");
        JButton clearButton = new JButton("Очистить всё");
        JPanel walk = new JPanel(new GridLayout(1, 2, 4, 0));
        walk.add(prevButton);
        walk.add(nextButton);
        bottom.add(addButton);
        bottom.add(removeButton);
        bottom.add(walk);
        bottom.add(clearButton);
        bottom.add(message);
        add(bottom, BorderLayout.SOUTH);

        addButton.addActionListener(e -> onAdd());
        xField.addActionListener(e -> onAdd());   // Enter в поле тоже добавляет
        yField.addActionListener(e -> onAdd());
        removeButton.addActionListener(e -> {
            if (points.getSelected() != null) {
                points.remove(points.getSelected());
            }
        });
        prevButton.addActionListener(e -> points.selectShift(-1));
        nextButton.addActionListener(e -> points.selectShift(1));
        clearButton.addActionListener(e -> points.clear());

        // Выбрали строку в списке (мышью или стрелками) - выбираем точку
        list.addListSelectionListener(e -> {
            if (updating || e.getValueIsAdjusting()) {
                return;
            }
            int index = list.getSelectedIndex();
            if (index >= 0) {
                points.select(points.get(index));
            }
        });

        points.addChangeListener(this::refresh);
        refresh();
    }

    private void onAdd() {
        try {
            double x = Double.parseDouble(xField.getText().trim().replace(',', '.'));
            double y = Double.parseDouble(yField.getText().trim().replace(',', '.'));
            if (!Double.isFinite(x) || !Double.isFinite(y) || Math.abs(x) > LIMIT || Math.abs(y) > LIMIT) {
                setMessage("Нужны числа не больше " + (int) LIMIT + " по модулю");
                return;
            }
            boolean replaced = points.hasX(x);
            points.add(x, y);
            setMessage(replaced ? "Такой x уже был - y заменён" : " ");
        } catch (NumberFormatException ex) {
            setMessage("Введите числа в поля x и y");
        }
    }

    /** Перерисовываем список под текущий набор точек. */
    private void refresh() {
        updating = true;
        listModel.clear();
        for (Point2D.Double p : points.getAll()) {
            listModel.addElement(String.format(Locale.US, "x = %.2f    y = %.2f", p.x, p.y));
        }
        countLabel.setText("Точек: " + points.size() + " (степень полинома: " + Math.max(points.size() - 1, 0) + ")");

        int index = points.getSelectedIndex();
        list.setSelectedIndex(index);
        if (index >= 0) {
            list.ensureIndexIsVisible(index);
            Point2D.Double p = points.getSelected();
            xField.setText(String.format(Locale.US, "%.2f", p.x));
            yField.setText(String.format(Locale.US, "%.2f", p.y));
        }
        updating = false;
    }

    private void setMessage(String text) {
        message.setText("<html><div style='width:220px'>" + text + "</div></html>");
    }
}
