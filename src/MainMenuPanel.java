import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class MainMenuPanel extends JPanel {
    private final JFrame frame;
    private BufferedImage bgImage;
    private Player selectedPlayer = new Chishiya(); // default

    public MainMenuPanel(JFrame frame) {
        this.frame = frame;
        setLayout(null); //set button position

        // load img resource
        try {
            bgImage = ImageIO.read(getClass().getResource("/assets/bg/main.jpg"));
        } catch (Exception e) {
            System.err.println("Load bg failed: " + e.getMessage());
        }

        // button Start Game
        JButton startBtn = styled("Start Game");
        startBtn.setBounds(370, 250, 220, 44);
        startBtn.addActionListener(e -> startGame());
        add(startBtn);

        // button Select Character
        JButton charBtn = styled("Character Select");
        charBtn.setBounds(370, 310, 220, 44);
        charBtn.addActionListener(e -> selectCharacter());
        add(charBtn);

        // button Exit
        JButton exitBtn = styled("Exit");
        exitBtn.setBounds(370, 370, 220, 44);
        exitBtn.addActionListener(e -> System.exit(0));
        add(exitBtn);
    }

    private JButton styled(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 16f));
        return b;
    }

    private void selectCharacter() {
        String[] options = {"Chishiya (immortal 0-50)", "Doctor An (revive 1 free)", "Usagi (score x1.5)"};
        int pick = JOptionPane.showOptionDialog(
                frame,
                "Select Character",
                "Character Select",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (pick == 1) selectedPlayer = new DoctorAn();
        else if (pick == 2) selectedPlayer = new Usagi();
        else if (pick == 0) selectedPlayer = new Chishiya();

        if (pick != JOptionPane.CLOSED_OPTION) {
            JOptionPane.showMessageDialog(frame, "Selected: " + selectedPlayer.getName());
        }
    }

    private void startGame() {
        GamePanel panel = new GamePanel(selectedPlayer);
        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();
        panel.requestFocusInWindow();
        panel.startGame();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) {
            g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(Color.DARK_GRAY);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        g.setColor(Color.WHITE);
        g.setFont(g.getFont().deriveFont(Font.BOLD, 28f));
        g.drawString("TheWayToRichProject", 320, 180);
    }
}
