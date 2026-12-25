import ui.CurveWindow;

import javax.swing.*;

public class Main {
    private static final String TITLE = "Полином Лагранжа y = L(x)";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CurveWindow(TITLE, 800, 600).setVisible(true));
    }
}
