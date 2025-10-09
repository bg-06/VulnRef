package ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import java.util.Scanner;


import model.Services;
import model.Severity;
import model.VulnDatabase;
import model.Vulnerability;

public class VulnDatabaseApp {
    private VulnDatabase vdb;
    private Scanner scanner;
    private boolean isRunning;

    public VulnDatabaseApp() {
        this.vdb = new VulnDatabase();
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        start();
    }

    public void start() {
        System.out.println("Welcome to VulnRef Console Edition");

        update();

        scanner.close();
        System.out.println("Terminating");
    }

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
        System.out.println("0) Quit");
    }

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
            case "0":
                isRunning = false;
                break;
            default:
                System.out.println("Unknown option.");
        }
    }
    // ------------------------------------------------------------------------

    // Main Action Functions
    // ------------------------------------------------------------------------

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

    private void listItems() {
        List<Vulnerability> vulns = vdb.getAllVulnerabilities();
        listToConsoleOut(vulns);
    }

    private void searchKeyword() {
        String keyword = getConsoleString("Enter Keyword: ");
        List<Vulnerability> vulns = vdb.findByKeyword(keyword);
        listToConsoleOut(vulns);

    }

    private void searchService() {
        Services service = readConsoleServices("Enter Service: ");
        List<Vulnerability> vulns = vdb.findByService(service);
        listToConsoleOut(vulns);
    }

    private void filterSeverity() {
        Severity min = readConsoleSeverity("Enter Min Severity: ");
        Severity max = readConsoleSeverity("Enter Min Severity: ");
        List<Vulnerability> vulns = vdb.findBySeverity(min, max);
        listToConsoleOut(vulns);
    }

    private void filterTags() {
        List<String> tags = readConsoleCSV("Enter Tags (comma-seperated or leave blank): ");
        List<Vulnerability> vulns = vdb.findByTag(tags);
        listToConsoleOut(vulns);
    }

    private void filterFavorites() {
        List<Vulnerability> vulns = vdb.filterFavorites();
        listToConsoleOut(vulns);
    }

    private void filterDate() {
        LocalDate start = readConsoleDate("Enter start date (YYYY-MM-DD): ");
        LocalDate end = readConsoleDate("Enter end date (YYYY-MM-DD): ");
        List<Vulnerability> vulns = vdb.filterByDate(start, end);
        listToConsoleOut(vulns);
    }

    private void showById() {
        String id = getConsoleString("Enter ID: ");
        Vulnerability v = vdb.getById(id);
        if (v == null) {
            System.out.println("No entry with id:" + id + "found");
        } else {
            printEntry(v);
        }
    }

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

    private void deleteItem() {
        String id = getConsoleString("Enter ID: ");
        boolean deleteById = vdb.deleteById(id);

        if (deleteById) {
            System.out.println("Entry Deleted");
        } else {
            System.out.println("Entry Not Found");
        }
    }

    // ------------------------------------------------------------------------




    // Helper Functions
    // ------------------------------------------------------------------------

    private String getConsoleString(String msg) {
        System.out.print(msg + ": ");
        return scanner.nextLine();
    }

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

    private void listToConsoleOut(List<Vulnerability> v) {
        if (v.isEmpty()) {
            System.out.println("There are no entries");
            return;
        }
        for (Vulnerability vulnerability : v) {
            printEntry(vulnerability);
        }
    }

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

    private String getSeverityItems() {
        List<String> servsToString = new ArrayList<>();
        Severity[] sevs = Severity.values();
        for (Severity severity : sevs) {
            System.out.println(severity.name());
        }
        String output = "";

        for (Severity severity : sevs) {
            servsToString.add(severity.name());
        }

        for (String string : servsToString) {
            output = output + string + ", "; 
        }

        return output;
    }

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
