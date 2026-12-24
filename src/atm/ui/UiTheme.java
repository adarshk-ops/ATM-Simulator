package atm.ui;

import java.awt.*;
import javax.swing.JButton;

public final class UiTheme {

    private UiTheme() {}

    public static final Color BACKGROUND =
            new Color(15, 23, 42);

    public static final Color MUTED =
            new Color(148, 163, 184);

    public static final Color PRIMARY =
            new Color(37, 99, 235);

    public static final Color SUCCESS =
            new Color(5, 120, 87);

    public static final Color DANGER =
            new Color(185, 28, 28);

    public static JButton createButton(
            String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 17)
        );

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);

        button.setPreferredSize(
            new Dimension(320, 50)
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }
}