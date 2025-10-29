import javax.swing.*;

public class Game {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("TheWayToRich");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setSize(960, 540);
            f.setLocationRelativeTo(null);

            //mainMenu
            MainMenuPanel menu = new MainMenuPanel(f);
            f.setContentPane(menu);
            f.setVisible(true);
        });
    }
}
