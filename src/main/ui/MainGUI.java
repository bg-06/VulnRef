package ui;

import model.VulnDatabase;
import model.Vulnerability;
import model.Services;
import model.Severity;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.GridLayout;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;

import java.util.List;
import java.util.ArrayList;

public class MainGUI extends JFrame {

    private VulnDatabase vdb;

    private DefaultListModel<String> vulnListModel;
    private JList<String> vulnList;

    private JTextArea vulnDetails;

    public static void main(String[] args) {
        new MainGUI();
    }

    public MainGUI() {
        super("VulnRef");

        vdb = new VulnDatabase();
        vulnListModel = new DefaultListModel<>();
        vulnList = new JList<>(vulnListModel);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(800, 600));
        setLayout(new BorderLayout());
        setJMenuBar(menuBar());

        vulnDetails = new JTextArea();
        vulnDetails.setEditable(false);
        vulnDetails.setLineWrap(true);
        vulnDetails.setWrapStyleWord(true);

        JScrollPane detailsScroll = new JScrollPane(vulnDetails);
        add(detailsScroll, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(vulnList);
        add(scrollPane, BorderLayout.WEST);
        scrollPane.setPreferredSize(new Dimension(300, 0));

        addListEventSelectionListener();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JMenuBar menuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenuItem addItem = new JMenuItem("Add Vuln");
        JMenuItem saveItem = new JMenuItem("Save DB");
        JMenuItem loadItem = new JMenuItem("Load DB");
        JMenuItem exitItem = new JMenuItem("Exit App");
        JLabel sep1 = new JLabel("|");
        JLabel sep2 = new JLabel("|");
        JLabel sep3 = new JLabel("|");

        menuBar.add(addItem);
        menuBar.add(sep1);
        menuBar.add(saveItem);
        menuBar.add(sep2);
        menuBar.add(loadItem);
        menuBar.add(sep3);
        menuBar.add(exitItem);

        addItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddVulnDialog();
            }
        });

        return menuBar;
    }

    public void refreshList() {
        vulnListModel.clear();
        for (Vulnerability v : vdb.getAllVulnerabilities()) {
            vulnListModel.addElement(v.getId());
        }
    }

    private void addListEventSelectionListener() {
        vulnList.addListSelectionListener(
                new ListSelectionListener() {
                    @Override
                    public void valueChanged(ListSelectionEvent e) {
                        if (!e.getValueIsAdjusting()) {
                            String selectedId = vulnList.getSelectedValue();

                            if (selectedId != null) {
                                Vulnerability v = vdb.getById(selectedId);
                                if (v != null) {
                                    vulnDetails.setText(displayVulnInfo(v));
                                } else {
                                    vulnDetails.setText("Could not find vuln with ID: " + selectedId);
                                }
                            }
                        }
                    }
                });

    }

    private void showAddVulnDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 2));

        JTextField idField = new JTextField();
        JComboBox<Services> serviceBox = new JComboBox<>(Services.values());
        JTextField cveField = new JTextField();
        JComboBox<Severity> severityBox = new JComboBox<>(Severity.values());
        JTextField descField = new JTextField();
        JTextField cmdsField = new JTextField();
        JTextField tagsField = new JTextField();
        JCheckBox favBox = new JCheckBox("Mark as favorite");

        panel.add(new JLabel("ID:"));
        panel.add(idField);
        panel.add(new JLabel("Service:"));
        panel.add(serviceBox);
        panel.add(new JLabel("CVE:"));
        panel.add(cveField);
        panel.add(new JLabel("Severity:"));
        panel.add(severityBox);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Commands (comma-separated):"));
        panel.add(cmdsField);
        panel.add(new JLabel("Tags (comma-separated):"));
        panel.add(tagsField);
        panel.add(new JLabel(""));
        panel.add(favBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add Vuln",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            String id = idField.getText();
            Services svc = (Services) serviceBox.getSelectedItem();
            String cve = cveField.getText();
            Severity sev = (Severity) severityBox.getSelectedItem();
            String desc = descField.getText();
            List<String> cmds = readCSV(cmdsField.getText());
            List<String> tags = readCSV(tagsField.getText());
            boolean fav = favBox.isSelected();

            Vulnerability v = new Vulnerability(id, svc, cve, sev, desc, cmds, tags, fav);
            vdb.addVulnerability(v);
            refreshList();
        }
    }

    private List<String> readCSV(String msg) {
        List<String> out = new ArrayList<>();
        if (msg.isEmpty()) {
            return out;
        }
        for (String s : msg.split(",")) {
            String t = s;
            if (!t.isEmpty()) {
                out.add(t);
            }
        }
        return out;
    }

    private String displayVulnInfo(Vulnerability v) {
        String out = "----------------------------------------" + "\n"
                + "ID: " + v.getId() + "\n"
                + "Service: " + v.getAffectedService() + "\n"
                + "CVE: " + v.getCVE() + "\n"
                + "Severity: " + v.getSeverity() + "\n"
                + "Description: " + v.getDescription() + "\n"
                + "Commands: " + String.join(" | ", v.getListOfCommands()) + "\n"
                + "Tags: " + String.join(", ", v.getListOfTags()) + "\n"
                + "Favorite: " + v.getIsFavorite() + "\n"
                + "Date Published: " + v.getDatePublished() + "\n"
                + "----------------------------------------";
        return out;
    }

}
