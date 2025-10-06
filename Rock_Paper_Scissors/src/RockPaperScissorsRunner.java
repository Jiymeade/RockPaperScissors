import javax.swing.*;
import java.awt.*;

public class RockPaperScissorsRunner {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
           RockPaperScissorsFrame frame = new RockPaperScissorsFrame();
            Toolkit toolkit = Toolkit.getDefaultToolkit();
            Dimension screenSize = toolkit.getScreenSize();
            int x = (screenSize.width - frame.getWidth()) / 2;
            int y = (screenSize.height - frame.getHeight()) / 2;

            frame.setLocation(x, y);
        });

    }
}



