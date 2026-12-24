package atm.ui;
import java.awt.*;
import javax.swing.*;

public class WelcomeFrame extends JFrame {

    public WelcomeFrame() {

        // Window settings
        setTitle("ATM Simulator");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel
        JPanel panel = new JPanel();

        panel.setBackground(new Color(15, 23, 42));
        panel.setLayout(new GridBagLayout());

        // Content panel
        JPanel content = new JPanel();

        content.setOpaque(false);
        content.setLayout(new GridLayout(5, 1, 0, 18));

        // Title
        JLabel title = new JLabel(
            "ATM SIMULATOR",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(Color.WHITE);

        // Subtitle
        JLabel subtitle = new JLabel(
            "Welcome to Digital Banking",
            SwingConstants.CENTER
        );

        subtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 18)
        );

        subtitle.setForeground(new Color(148, 163, 184));

        // Buttons
        JButton loginButton =
    UiTheme.createButton("Login", UiTheme.PRIMARY);

        JButton registerButton = createButton(
            "Create New Account",
            new Color(5, 120, 87)
        );

        JButton exitButton = createButton(
            "Exit",
            new Color(185, 28, 28)
        );

        // Button actions
        loginButton.addActionListener(e -> {

    new LoginFrame().setVisible(true);

    dispose();
});

        registerButton.addActionListener(e -> {

    new RegistrationFrame().setVisible(true);

    dispose();
});

        exitButton.addActionListener(e -> {
            System.exit(0);
        });

        // Add components
        content.add(title);
        content.add(subtitle);
        content.add(loginButton);
        content.add(registerButton);
        content.add(exitButton);

        panel.add(content);

        add(panel);
    }

    // Reusable button method
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("Segoe UI", Font.BOLD, 17)
        );

        button.setBackground(color);
        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setPreferredSize(new Dimension(320, 50));

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new WelcomeFrame().setVisible(true);
        });
    }
}