package atm;

import atm.ui.WelcomeFrame;
import javax.swing.SwingUtilities;

public class App {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            WelcomeFrame welcomeFrame = new WelcomeFrame();

            welcomeFrame.setVisible(true);
        });
    }
}