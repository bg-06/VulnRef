package ui;

import javax.swing.*;
import java.awt.*;

public class MainGUI extends JFrame {
    public static void main(String[] args) {
        new MainGUI();
    }

    public MainGUI() {
        super("VulnRef");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1500, 1200));

        setLayout(new BorderLayout());

        setJMenuBar(menuBar());

        JLabel temp = new JLabel("Hello World!", SwingConstants.CENTER);
        add(temp, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JMenuBar menuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu addItem = new JMenu("Add Vulnerability");
        JMenu saveItem = new JMenu("Save");
        JMenu loadItem = new JMenu("Load");
        JMenu exitItem = new JMenu("Exit");

        JMenu sep1 = new JMenu("|");
        sep1.setEnabled(false);
        JMenu sep2 = new JMenu("|");
        sep1.setEnabled(false);
        JMenu sep3 = new JMenu("|");
        sep1.setEnabled(false);

        menuBar.add(addItem);
        menuBar.add(sep1);
        menuBar.add(saveItem);
        menuBar.add(sep2);
        menuBar.add(loadItem);
        menuBar.add(sep3);
        menuBar.add(exitItem);

        return menuBar;
    }
}
