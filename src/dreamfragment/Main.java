package dreamfragment;
import javax.swing.*;
import java.awt.*;

// Main class - จุดเริ่มต้นของโปรแกรม
public class    Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Dream Fragment: Emotion Candy World");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            GamePanel gamePanel = new GamePanel();
            frame.add(gamePanel);
            frame.pack();

            // Center on screen
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            frame.setLocation(
                    (screen.width  - frame.getWidth())  / 2,
                    (screen.height - frame.getHeight()) / 2
            );

            frame.setVisible(true);
            gamePanel.requestFocusInWindow();
        });
    }
}
