package ui;

import javax.swing.*;
import java.awt.*;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;


@ExcludeFromJacocoGeneratedReport
public class SplashScreen extends JWindow {
    /*
     * REQUIRES: image file at path ./data/2433660.png
     * MODIFIES: this
     * EFFECTS: creates a small splash screen with an image and shows it for ~2 seconds, then disposes of itself
     */
    public SplashScreen() {
        JPanel content = new JPanel(new BorderLayout());

        JLabel title = new JLabel("VulnRef", SwingConstants.CENTER);
        title.setFont(new Font("Dialog", Font.BOLD, 20));

        ImageIcon icon = new ImageIcon("./data/2433660.png");
        JLabel imageLabel = new JLabel(icon, SwingConstants.CENTER);

        content.add(title, BorderLayout.NORTH);
        content.add(imageLabel, BorderLayout.CENTER);

        setContentPane(content);
        pack();
        setLocationRelativeTo(null);

        setVisible(true);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            // ignore
        }

        setVisible(false);
        dispose();
    }
}

