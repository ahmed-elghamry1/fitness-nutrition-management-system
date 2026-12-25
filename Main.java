// Entry point: installs the look and feel, then opens the login window.

import javax.swing.SwingUtilities;

public class Main
{

    public static void main(String[] args) {
        Ui.installLookAndFeel();
        // DBConnection.testConnection();   // uncomment to check the database first

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));

}}
