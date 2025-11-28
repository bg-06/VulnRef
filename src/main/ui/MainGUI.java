package ui;

import model.VulnDatabase;
import model.Vulnerability;
import model.EventLog;
import model.Event;
import model.Services;
import model.Severity;
import persistence.JsonReader;
import persistence.JsonWriter;
import java.io.FileNotFoundException;
import java.io.IOException;

import javax.swing.*;
import java.awt.*;

import javax.swing.event.ListSelectionListener;

import javax.swing.event.ListSelectionEvent;

import java.util.List;
import java.util.ArrayList;
import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class MainGUI extends JFrame {
    private VulnDatabase vdb;

    private DefaultListModel<String> vulnListModel;
    private JList<String> vulnList;

    private JTextArea vulnDetails;

    private static final String JSON_STORE = "./data/vulnref.json";
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;

    /*
     * EFFECTS: shows splash screen, then displays main GUI application.
     */
    public static void main(String[] args) {
        new SplashScreen();
        new MainGUI();
    }

    /*
     * MODIFIES: this
     * EFFECTS: initializes vulnDatabase, swing components, and instantiates main
     * GUI
     */
    public MainGUI() {
        super("VulnRef");

        vdb = new VulnDatabase();
        vulnListModel = new DefaultListModel<>();
        vulnList = new JList<>(vulnListModel);

        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);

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

    /*
     * MODIFIES: this
     * EFFECTS: creates a swing menu bar for GUI and wires buttons to proper evnets
     * and listeners
     */
    @SuppressWarnings("methodlength")
    private JMenuBar menuBar() {

        JMenuBar menuBar = new JMenuBar();

        // File
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem loadItem = new JMenuItem("Load");
        JMenuItem exitItem = new JMenuItem("Exit");

        // Edit
        JMenu editMenu = new JMenu("Edit");
        JMenuItem addItem = new JMenuItem("Add vuln");
        JMenuItem editItem = new JMenuItem("Edit selected");
        JMenuItem removeItem = new JMenuItem("Remove selected");

        // Search
        JMenu searchMenu = new JMenu("Search");
        JMenuItem searchIdItem = new JMenuItem("By ID");
        JMenuItem searchKeywordItem = new JMenuItem("By keyword");
        JMenuItem searchTagItem = new JMenuItem("By tag");

        // Filter
        JMenu filterMenu = new JMenu("Filter");
        JMenuItem filterServiceItem = new JMenuItem("By service");
        JMenuItem filterSeverityItem = new JMenuItem("By severity");
        JMenuItem filterFavItem = new JMenuItem("Favorites only");

        // Reset
        JMenuItem resetSearch = new JMenuItem("Reset search");
        JMenuItem resetFilter = new JMenuItem("Reset filters");

        JLabel sep1 = new JLabel("|");
        JLabel sep2 = new JLabel("|");
        JLabel sep3 = new JLabel("|");
        JLabel sep4 = new JLabel("|");

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        editMenu.add(addItem);
        editMenu.add(editItem);
        editMenu.add(removeItem);

        searchMenu.add(searchIdItem);
        searchMenu.add(searchKeywordItem);
        searchMenu.add(searchTagItem);
        searchMenu.addSeparator();
        searchMenu.add(resetSearch);

        filterMenu.add(filterServiceItem);
        filterMenu.add(filterSeverityItem);
        filterMenu.add(filterFavItem);
        filterMenu.addSeparator();
        filterMenu.add(resetFilter);

        menuBar.add(fileMenu);
        menuBar.add(sep1);
        menuBar.add(editMenu);
        menuBar.add(sep2);
        menuBar.add(searchMenu);
        menuBar.add(sep3);
        menuBar.add(filterMenu);
        menuBar.add(sep4);

        saveItem.addActionListener(e -> saveDatabase());
        loadItem.addActionListener(e -> loadDatabase());
        exitItem.addActionListener(e -> saveBeforeExit());

        addItem.addActionListener(e -> addVulnDialog());
        editItem.addActionListener(e -> editVulnDialog());
        removeItem.addActionListener(e -> removeSelectedVuln());

        searchIdItem.addActionListener(e -> searchById());
        searchKeywordItem.addActionListener(e -> searchByKeyword());
        searchTagItem.addActionListener(e -> searchByTag());

        filterServiceItem.addActionListener(e -> filterByService());
        filterSeverityItem.addActionListener(e -> filterBySeverity());
        filterFavItem.addActionListener(e -> filterByFavorites());

        resetSearch.addActionListener(e -> refreshList());
        resetFilter.addActionListener(e -> refreshList());

        return menuBar;
    }

    /*
     * REQUIRES: vdb != null
     * MODIFIES: this
     * EFFECTS: clears all list elements are re-populates with IDs from vdb
     */
    private void refreshList() {
        vulnListModel.clear();
        for (Vulnerability v : vdb.getAllVulnerabilities()) {
            vulnListModel.addElement(v.getId());
        }
    }

    /*
     * REQUIRES: results, msg != null
     * MODIFIES: this
     * EFFECTS: replaces left ID list with vulns from results, and shows message
     * based on result and msg
     */
    private void searchResults(List<Vulnerability> results, String msg) {
        vulnListModel.clear();
        for (Vulnerability v : results) {
            vulnListModel.addElement(v.getId());
        }

        if (results.isEmpty()) {
            vulnDetails.setText("No results for " + msg);
        } else {
            vulnDetails.setText("Found " + results.size() + " result(s) for " + msg);
        }
    }

    /*
     * REQUIRES: results, msg != null
     * MODIFIES: this
     * EFFECTS: replaces left ID list with vulns from results, and shows message
     * based on result and msg
     */
    private void filterResults(List<Vulnerability> results, String msg) {
        vulnListModel.clear();
        for (Vulnerability v : results) {
            vulnListModel.addElement(v.getId());
        }

        if (results.isEmpty()) {
            vulnDetails.setText("No results for " + msg);
        } else {
            vulnDetails.setText("Showing " + results.size() + " result(s) for " + msg);
        }
    }

    /*
     * REQUIRES: vulnList != null
     * MODIFIES: this
     * EFFECTS: adds a listener to the list on the right so we can tell when and
     * what item user has selected
     */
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

    /*
     * REQUIRES: msg != null
     * EFFECTS: parses msg for commas and returns list of strings with the parsed
     * items
     */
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

    /*
     * REQUIRES: v != null
     * EFFECTS: returns string of information stored in v in simple text format
     */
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

    /*
     * MODIFIES: this, ./data/vulnref.json
     * EFFECTS: saves the current state of the database into a json file
     */
    private void saveDatabase() {
        try {
            jsonWriter.open();
            jsonWriter.write(vdb);
            jsonWriter.close();
            JOptionPane.showMessageDialog(this, "Saved DB to " + JSON_STORE, "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Unable to write: " + JSON_STORE, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /*
     * MODIFIES: this
     * EFFECTS: loads database from ./data/vulnref.json into current memory for
     * modification
     */
    private void loadDatabase() {
        try {
            vdb = jsonReader.read();
            refreshList();
            vulnDetails.setText("");
            JOptionPane.showMessageDialog(this,
                    "Loaded DB from: " + JSON_STORE + " (" + vdb.getAllVulnerabilities().size() + " entries)", "Loaded",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Unable to read: " + JSON_STORE, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /*
     * MODIFIES: this
     * EFFECTS: prompts user asking if they want to save and terminates the program
     * after an answer is given
     */
    private void saveBeforeExit() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Save before exiting?",
                "Exit",
                JOptionPane.YES_NO_CANCEL_OPTION);

        if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) {
            return;
        }

        if (choice == JOptionPane.YES_OPTION) {
            saveDatabase();
        }

        EventLog log = EventLog.getInstance();
        for (Event e : log) {
            System.out.println(e.toString());
        }

        System.exit(0);
    }

    /*
     * REQUIRES: vdb != null
     * MODIFIES: this
     * EFFECTS: shows a dialog for adding a new vuln. If user clicks "OK" it creates
     * a vuln, adds to vdb, and refreshes left side list
     */
    @SuppressWarnings("methodlength")
    private void addVulnDialog() {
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
                JOptionPane.OK_CANCEL_OPTION);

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

    /*
     * REQUIRES: vdb != null
     * MODIFIES: this
     * EFFECTS: shows a dialog for editing an existing vuln. If user clicks "OK" it
     * updates existing vuln information, and refreshes left side list
     */
    @SuppressWarnings("methodlength")
    private void editVulnDialog() {
        String selectedId = vulnList.getSelectedValue();
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this,
                    "Pick a vuln from the list",
                    "Select Vuln",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Vulnerability v = vdb.getById(selectedId);

        JPanel panel = new JPanel(new GridLayout(0, 2));

        JTextField idField = new JTextField(v.getId());
        JComboBox<Services> serviceBox = new JComboBox<>(Services.values());
        serviceBox.setSelectedItem(v.getAffectedService());

        JTextField cveField = new JTextField(v.getCVE());
        JComboBox<Severity> severityBox = new JComboBox<>(Severity.values());
        severityBox.setSelectedItem(v.getSeverity());

        JTextField descField = new JTextField(v.getDescription());
        JTextField cmdsField = new JTextField(String.join(", ", v.getListOfCommands()));
        JTextField tagsField = new JTextField(String.join(", ", v.getListOfTags()));
        JCheckBox favBox = new JCheckBox("Mark as favorite", v.getIsFavorite());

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
                "Edit Vuln",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            v.setId(idField.getText());
            v.setAffectedService((Services) serviceBox.getSelectedItem());
            v.setCVE(cveField.getText());
            v.setSeverity((Severity) severityBox.getSelectedItem());
            v.setDescription(descField.getText());
            v.setFavoriteStatus(favBox.isSelected());

            List<String> newCmds = readCSV(cmdsField.getText());
            for (String c : new ArrayList<>(v.getListOfCommands())) {
                v.removeFromListOfCommands(c);
            }
            for (String c : newCmds) {
                v.addToListOfCommands(c);
            }

            List<String> newTags = readCSV(tagsField.getText());
            for (String t : new ArrayList<>(v.getListOfTags())) {
                v.removeFromListOfTags(t);
            }
            for (String t : newTags) {
                v.addToListOfTags(t);
            }

            refreshList();
            vulnDetails.setText(displayVulnInfo(v));
        }
    }

    /*
     * REQUIRES: vdb != null
     * MODIFIES: this
     * EFFECTS: creates a remove prompt, removes the current item selected in left
     * list if selects "OK"
     */
    private void removeSelectedVuln() {
        String selectedId = vulnList.getSelectedValue();
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this,
                    "Pick a vuln from the list",
                    "Select Vuln",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Remove vuln with ID: " + selectedId + "?",
                "Remove vuln",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            vdb.deleteById(selectedId);
            refreshList();
            vulnDetails.setText("");
        }
    }

    /*
     * REQUIRES: vdb != null
     * MODIFIES: this
     * EFFECTS: shows a dialog asking user for ID. Shows all items with that id in
     * left side list.
     */
    private void searchById() {
        String input = JOptionPane.showInputDialog(this, "Enter ID to search:");

        if (input.isEmpty()) {
            return;
        }

        Vulnerability v = vdb.getById(input);

        if (v == null) {
            JOptionPane.showMessageDialog(this,
                    "No vuln found with ID: " + input,
                    "Search by ID",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        vulnListModel.clear();
        vulnListModel.addElement(v.getId());

        vulnDetails.setText(displayVulnInfo(v));
    }

    /*
     * REQUIRES: vdb != null
     * MODIFIES: this
     * EFFECTS: shows a dialog asking user for keyword. Shows all items with that
     * keyword in left side list.
     */
    private void searchByKeyword() {
        String keyword = JOptionPane.showInputDialog(this, "Enter keyword:");

        if (keyword.isEmpty()) {
            return;
        }

        List<Vulnerability> results = vdb.findByKeyword(keyword);
        searchResults(results, keyword);
    }

    /*
     * REQUIRES: vdb != null
     * MODIFIES: this
     * EFFECTS: shows a dialog asking user for tag. Shows all items with that tag in
     * left side list.
     */
    private void searchByTag() {
        String input = JOptionPane.showInputDialog(this,
                "Enter tags (comma-separated):");

        if (input.isEmpty()) {
            return;
        }

        List<String> tags = readCSV(input);
        if (tags.isEmpty()) {
            return;
        }

        List<Vulnerability> results = vdb.findByTag(tags);
        searchResults(results, String.join(", ", tags));
    }

    /*
     * REQUIRES: vdb != null
     * MODIFIES: this
     * EFFECTS: shows a dialog asking user for service. Shows all items with that
     * service in left side list.
     */
    private void filterByService() {
        Services choice = (Services) JOptionPane.showInputDialog(
                this,
                "Pick a service:",
                "Filter by service",
                JOptionPane.PLAIN_MESSAGE,
                null,
                Services.values(),
                Services.values()[0]);

        if (choice == null) {
            return;
        }

        List<Vulnerability> results = vdb.findByService(choice);
        filterResults(results, choice.toString());
    }

    /*
     * REQUIRES: vdb != null
     * MODIFIES: this
     * EFFECTS: shows a dialog asking user for severity range. Shows all items in
     * range in left side list.
     */
    private void filterBySeverity() {
        JComboBox<Severity> minBox = new JComboBox<>(Severity.values());
        JComboBox<Severity> maxBox = new JComboBox<>(Severity.values());

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Min severity:"));
        panel.add(minBox);
        panel.add(new JLabel("Max severity:"));
        panel.add(maxBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Filter by severity",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        Severity min = (Severity) minBox.getSelectedItem();
        Severity max = (Severity) maxBox.getSelectedItem();

        List<Vulnerability> results = vdb.findBySeverity(min, max);
        filterResults(results, "from " + min + " to " + max);
    }

    /*
     * REQUIRES: vdb != null
     * MODIFIES: this
     * EFFECTS: Shows all items marked as favorite in left side list.
     */
    private void filterByFavorites() {
        List<Vulnerability> results = vdb.filterFavorites();
        filterResults(results, "favorites");
    }

}
