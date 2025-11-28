package ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import java.util.Scanner;

import model.Event;
import model.EventLog;
import model.Services;
import model.Severity;
import model.VulnDatabase;
import model.Vulnerability;

import persistence.JsonReader;
import persistence.JsonWriter;
import java.io.FileNotFoundException;
import java.io.IOException;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class VulnDatabaseApp {
    private VulnDatabase vdb;
    private Scanner scanner;
    private boolean isRunning;

    private static final String JSON_STORE = "./data/vulnref.json";
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;

    /*
     * MODIFIES: this
     * EFFECTS: constructs the app, and initializes start loop
     */
    public VulnDatabaseApp() {
        this.vdb = new VulnDatabase();
        this.jsonWriter = new JsonWriter(JSON_STORE);
        this.jsonReader = new JsonReader(JSON_STORE);
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        start();
    }

    /*
     * MODIFIES: this
     * EFFECTS: prints welcome, runs main app loop, then closes scanner and
     * terminates
     */
    public void start() {
        System.out.println("Welcome to VulnRef Console Edition");

        update();

        scanner.close();

        EventLog log = EventLog.getInstance();
        for (Event e : log) {
            System.out.println(e.toString());
        }
        
        System.out.println("Terminating");
    }

    /*
     * MODIFIES: this
     * EFFECTS: shows the menu, reads a command, and forwards to main switch for
     * processing. Main Loop.
     */
    public void update() {
        while (isRunning) {
            printMenu();
            System.out.println("What would you like to do?");
            String num = scanner.nextLine();
            mainSwitch(num);
        }
    }

    // Main display functions
    // ------------------------------------------------------------------------

    /*
     * MODIFIES: this
     * EFFECTS: prints the main menu options
     */
    private void printMenu() {
        System.out.println("---- MENU ----");
        System.out.println("1) Add vulnerability");
        System.out.println("2) List all");
        System.out.println("3) Search by keyword");
        System.out.println("4) Search by service");
        System.out.println("5) Filter by severity range");
        System.out.println("6) Filter by tags (AND)");
        System.out.println("7) Show favorites");
        System.out.println("8) Filter by publish date");
        System.out.println("9) Show entry by id");
        System.out.println("10) Edit entry");
        System.out.println("11) Delete entry");
        System.out.println("12) Save to file");
        System.out.println("13) Load from file");
        System.out.println("0) Quit");
    }

    /*
     * MODIFIES: this
     * EFFECTS: forwards the user input to the correct command
     */
    @SuppressWarnings("methodlength")
    private void mainSwitch(String num) {
        switch (num) {
            case "1":
                addItem();
                break;
            case "2":
                listItems();
                break;
            case "3":
                searchKeyword();
                break;
            case "4":
                searchService();
                break;
            case "5":
                filterSeverity();
                break;
            case "6":
                filterTags();
                break;
            case "7":
                filterFavorites();
                break;
            case "8":
                filterDate();
                break;
            case "9":
                showById();
                break;
            case "10":
                editItem();
                break;
            case "11":
                deleteItem();
                break;
            case "12":
                saveDatabase();
                break;
            case "13":
                loadDatabase();
                break;

            case "0":
                if (readConsoleBoolean("Save before quitting (yes/no)? ")) {
                    saveDatabase();
                }
                isRunning = false;
                break;
            default:
                System.out.println("Unknown option.");
        }
    }
    // ------------------------------------------------------------------------

    // Main Action Functions
    // ------------------------------------------------------------------------

    /*
     * MODIFIES: this
     * EFFECTS: makes a Vulnerability from console input and adds it to the
     * database
     */
    private void addItem() {
        String id = getConsoleString("Enter Unique ID: ");
        Services ser = readConsoleServices("Enter Service: ");
        String cve = getConsoleString("Enter CVE (or leave blank): ");
        Severity sev = readConsoleSeverity("Enter Severity: ");
        String desc = getConsoleString("Enter Description: ");
        List<String> cmds = readConsoleCSV("Enter Commands (comma-seperated or leave blank): ");
        List<String> tags = readConsoleCSV("Enter Tags (comma-seperated or leave blank): ");
        boolean fav = readConsoleBoolean("Mark as favorite (yes or no)?: ");

        vdb.addVulnerability(new Vulnerability(id, ser, cve, sev, desc, cmds, tags, fav));
        System.out.println("Added new vulnerability.");
    }

    /*
     * MODIFIES: this
     * EFFECTS: prints all vulnerabilities in the database
     */
    private void listItems() {
        List<Vulnerability> vulns = vdb.getAllVulnerabilities();
        listToConsoleOut(vulns);
    }

    /*
     * MODIFIES: this
     * EFFECTS: prints vulnerabilities whose fields/tags/commands contain the
     * keyword
     */
    private void searchKeyword() {
        String keyword = getConsoleString("Enter Keyword: ");
        List<Vulnerability> vulns = vdb.findByKeyword(keyword);
        listToConsoleOut(vulns);

    }

    /*
     * MODIFIES: this
     * EFFECTS: prints vulnerabilities matching the selected service
     */
    private void searchService() {
        Services service = readConsoleServices("Enter Service: ");
        List<Vulnerability> vulns = vdb.findByService(service);
        listToConsoleOut(vulns);
    }

    /*
     * MODIFIES: this
     * EFFECTS: prints vulnerabilities whose severity is within the range [min,max]
     */
    private void filterSeverity() {
        Severity min = readConsoleSeverity("Enter Min Severity: ");
        Severity max = readConsoleSeverity("Enter Min Severity: ");
        List<Vulnerability> vulns = vdb.findBySeverity(min, max);
        listToConsoleOut(vulns);
    }

    /*
     * MODIFIES: this
     * EFFECTS: prints vulnerabilities containing all provided tags
     */
    private void filterTags() {
        List<String> tags = readConsoleCSV("Enter Tags (comma-seperated or leave blank): ");
        List<Vulnerability> vulns = vdb.findByTag(tags);
        listToConsoleOut(vulns);
    }

    /*
     * MODIFIES: this
     * EFFECTS: prints vulnerabilities marked as favorites
     */
    private void filterFavorites() {
        List<Vulnerability> vulns = vdb.filterFavorites();
        listToConsoleOut(vulns);
    }

    /*
     * MODIFIES: this
     * EFFECTS: prints vulnerabilities with datePublished within [start,end]
     */
    private void filterDate() {
        LocalDate start = readConsoleDate("Enter start date (YYYY-MM-DD): ");
        LocalDate end = readConsoleDate("Enter end date (YYYY-MM-DD): ");
        List<Vulnerability> vulns = vdb.filterByDate(start, end);
        listToConsoleOut(vulns);
    }

    /*
     * MODIFIES: this
     * EFFECTS: prints the vulnerability with the given id, or no-entry found
     */
    private void showById() {
        String id = getConsoleString("Enter ID: ");
        Vulnerability v = vdb.getById(id);
        if (v == null) {
            System.out.println("No entry with id:" + id + "found");
        } else {
            printEntry(v);
        }
    }

    /*
     * MODIFIES: this, Vulnerability in vdb
     * EFFECTS: updates the fields of the Vulnerability selected
     */
    @SuppressWarnings("methodlength")
    private void editItem() {
        String id = getConsoleString("Enter ID: ");
        Vulnerability v = vdb.getById(id);

        if (v == null) {
            System.out.println("Entry with given id not found");
            return;
        }

        System.out.println("Editing " + v.getId());
        System.out.println("a) Description");
        System.out.println("b) Severity");
        System.out.println("c) Service");
        System.out.println("d) CVE");
        System.out.println("e) Favorite toggle");
        System.out.println("f) Add tag");
        System.out.println("g) Remove tag");
        System.out.println("h) Add command");
        System.out.println("i) Remove command");
        System.out.println("q) Quit");

        String input = getConsoleString("Choose field (a-i or q): ");
        switch (input.toLowerCase()) {
            case "a":
                v.setDescription(getConsoleString("New description: "));
                System.out.println("Updated");
                break;
            case "b":
                v.setSeverity(readConsoleSeverity("New Severity: "));
                System.out.println("Updated");
                break;
            case "c":
                v.setAffectedService(readConsoleServices("New Service: "));
                System.out.println("Updated");
                break;
            case "d":
                v.setCVE(getConsoleString("New CVE (or blank): "));
                System.out.println("Updated");
                break;
            case "e":
                v.setFavoriteStatus(!v.getIsFavorite());
                System.out.println("Favorite now: " + v.getIsFavorite());
                break;
            case "f":
                v.addToListOfTags(getConsoleString("Tag to add: "));
                System.out.println("Tag added");
                break;
            case "g":
                v.removeFromListOfTags(getConsoleString("Tag to remove: "));
                System.out.println("Tag removed (if present)");
                break;
            case "h":
                v.addToListOfCommands(getConsoleString("Command to add: "));
                System.out.println("Command added");
                break;
            case "i":
                v.removeFromListOfCommands(getConsoleString("Command to remove: "));
                System.out.println("Command removed (if present)");
                break;
            default:
                System.out.println("No change.");
        }
    }

    /*
     * MODIFIES: this
     * EFFECTS: removes the vulnerability with the given id if it exists then prints
     * result
     */
    private void deleteItem() {
        String id = getConsoleString("Enter ID: ");
        boolean deleteById = vdb.deleteById(id);

        if (deleteById) {
            System.out.println("Entry Deleted");
        } else {
            System.out.println("Entry Not Found");
        }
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
            System.out.println("Saved DB to " + JSON_STORE);
        } catch (FileNotFoundException e) {
            System.out.println("Unable to write: " + JSON_STORE);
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
            System.out
                    .println("Loaded DB from " + JSON_STORE + " (" + vdb.getAllVulnerabilities().size() + " entries)");
        } catch (IOException e) {
            System.out.println("Unable to read: " + JSON_STORE);
        }
    }

    // ------------------------------------------------------------------------

    // Helper Functions
    // ------------------------------------------------------------------------

    /*
     * REQUIRES: msg != null
     * MODIFIES: this
     * EFFECTS: prompts with msg and returns the next input line as-is
     */
    private String getConsoleString(String msg) {
        System.out.print(msg + ": ");
        return scanner.nextLine();
    }

    /*
     * REQUIRES: msg != null
     * MODIFIES: this
     * EFFECTS: prompts with msg and returns the next input if service matches, else
     * re-prompts user for valid service
     */
    private Services readConsoleServices(String msg) {
        while (true) {
            System.out.println("Services: " + getServicesItems());
            String input = getConsoleString(msg).toUpperCase();
            for (Services s : Services.values()) {
                if (s.name().equalsIgnoreCase(input)) {
                    return s;
                }
            }
            System.out.println("Invalid service. Try again.");
        }
    }

    /*
     * REQUIRES: msg != null
     * MODIFIES: this
     * EFFECTS: prompts with msg and returns the next input if severity matches,
     * else
     * re-prompts user for valid severity
     */
    private Severity readConsoleSeverity(String msg) {
        while (true) {
            System.out.println("Severities: " + getSeverityItems());
            String input = getConsoleString(msg).toUpperCase();
            for (Severity s : Severity.values()) {
                if (s.name().equalsIgnoreCase(input)) {
                    return s;
                }
            }
            System.out.println("Invalid severity. Try again.");
        }
    }

    /*
     * REQUIRES: msg != null
     * MODIFIES: this
     * EFFECTS: prompts with msg and returns the list of strings from user input
     * after seperated CSV into seperate list items
     */
    private List<String> readConsoleCSV(String msg) {
        String line = getConsoleString(msg);
        List<String> out = new ArrayList<>();
        if (line.isEmpty()) {
            return out;
        }
        for (String s : line.split(",")) {
            String t = s;
            if (!t.isEmpty()) {
                out.add(t);
            }
        }
        return out;
    }

    /*
     * REQUIRES: msg != null
     * MODIFIES: this
     * EFFECTS: returns true if user input starts with y, false otherwise
     */
    private boolean readConsoleBoolean(String msg) {
        String input = getConsoleString(msg).toLowerCase();
        return input.startsWith("y");
    }

    private LocalDate readConsoleDate(String msg) {
        while (true) {
            String s = getConsoleString(msg);
            try {
                return LocalDate.parse(s);
            } catch (Exception e) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    /*
     * REQUIRES: v != null
     * MODIFIES: this
     * EFFECTS: prints “no entries” if empty, otherwise prints out each entry
     */
    private void listToConsoleOut(List<Vulnerability> v) {
        if (v.isEmpty()) {
            System.out.println("There are no entries");
            return;
        }
        for (Vulnerability vulnerability : v) {
            printEntry(vulnerability);
        }
    }

    /*
     * EFFECTS: returns a comma separated string of all Services enum names
     */
    private String getServicesItems() {
        List<String> servsToString = new ArrayList<>();
        Services[] servs = Services.values();
        String output = "";

        for (Services services : servs) {
            servsToString.add(services.name());
        }

        for (String string : servsToString) {
            output = output + string + ", ";
        }

        return output;
    }

    /*
     * EFFECTS: returns a comma-separated string of all Severity enum names
     */
    private String getSeverityItems() {
        List<String> servsToString = new ArrayList<>();
        Severity[] sevs = Severity.values();
        String output = "";

        for (Severity severity : sevs) {
            servsToString.add(severity.name());
        }

        for (String string : servsToString) {
            output = output + string + ", ";
        }

        return output;
    }

    /*
     * REQUIRES: v != null
     * MODIFIES: this
     * EFFECTS: prints all fields of the vulnerability
     */
    private void printEntry(Vulnerability v) {
        System.out.println("----------------------------------------");
        System.out.println("ID: " + v.getId());
        System.out.println("Service: " + v.getAffectedService());
        System.out.println("CVE: " + v.getCVE());
        System.out.println("Severity: " + v.getSeverity());
        System.out.println("Description: " + v.getDescription());
        System.out.println("Commands: " + String.join(" | ", v.getListOfCommands()));
        System.out.println("Tags: " + String.join(", ", v.getListOfTags()));
        System.out.println("Favorite: " + v.getIsFavorite());
        System.out.println("Date Published: " + v.getDatePublished());
        System.out.println("----------------------------------------");
    }
    // ------------------------------------------------------------------------
}
