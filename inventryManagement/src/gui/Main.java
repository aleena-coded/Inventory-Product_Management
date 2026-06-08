package gui;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        UIUtils.setupLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
