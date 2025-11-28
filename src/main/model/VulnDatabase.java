package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import persistence.Writable;

import persistence.Writable;

public class VulnDatabase implements Writable {

    private List<Vulnerability> listOfVulnerabilities;

    /*
     * EFFECTS: constructs an empty vulnerability database in memory
     */
    public VulnDatabase() {
        listOfVulnerabilities = new ArrayList<>();
    }

    /*
     * REQUIRES: v != null
     * MODIFIES: this
     * EFFECTS: adds v to the database and returns true if adding works. Logs events
     */
    public boolean addVulnerability(Vulnerability v) {
        EventLog.getInstance().logEvent(new Event("Added a new vulnerability with id: " + v.getId() + "\n"));
        return listOfVulnerabilities.add(v);
    }

    /*
     * EFFECTS: returns a list of all current vulnerabilities added to the database
     */
    public List<Vulnerability> getAllVulnerabilities() {
        return new ArrayList<>(listOfVulnerabilities);
    }

    /*
     * REQUIRES: id != null and id != ""
     * EFFECTS: returns vulnerability with matching id or returns null if none is
     * found
     */
    public Vulnerability getById(String id) {

        for (Vulnerability vulnerability : listOfVulnerabilities) {
            if (id.equals(vulnerability.getId())) {
                return vulnerability;
            }
        }

        return null;
    }

    /*
     * REQUIRES: s != null
     * EFFECTS: returns all vulns. with affectedService == s
     */
    public List<Vulnerability> findByService(Services s) {
        List<Vulnerability> output = new ArrayList<>();

        for (Vulnerability vulnerability : listOfVulnerabilities) {
            if (s == vulnerability.getAffectedService()) {
                output.add(vulnerability);
            }
        }
        return output;
    }

    /*
     * REQUIRES: keyword != null and keyword != ""
     * EFFECTS: returns all vulns. with keyword in CVE, description, a command, or a
     * tag
     */
    public List<Vulnerability> findByKeyword(String keyword) {
        List<Vulnerability> output = new ArrayList<>();

        String keywordAllLower = keyword.toLowerCase();

        for (Vulnerability v : listOfVulnerabilities) {
            if (containsLowercaseWord(v.getCVE(), keywordAllLower)
                    || containsLowercaseWord(v.getDescription(), keywordAllLower)
                    || containsLowercaseWordInList(v.getListOfCommands(), keywordAllLower)
                    || containsLowercaseWordInList(v.getListOfTags(), keywordAllLower)) {
                output.add(v);
            }

        }
        return output;
    }

    // Helper Functions for above method -------------------------
    private boolean containsLowercaseWord(String searchSpace, String key) {
        return searchSpace.toLowerCase().contains(key);
    }

    private boolean containsLowercaseWordInList(List<String> searchSpace, String key) {
        for (String string : searchSpace) {
            if (string.toLowerCase().contains(key)) {
                return true;
            }
        }
        return false;
    }
    // -----------------------------------------------------------

    /*
     * REQUIRES: min != null and max != null and min <= max
     * EFFECTS: returns all vulns. with severity between min and max, inclusive
     */
    public List<Vulnerability> findBySeverity(Severity min, Severity max) {
        List<Vulnerability> output = new ArrayList<>();

        for (Vulnerability v : listOfVulnerabilities) {
            Severity severity = v.getSeverity();

            int vulnSeverity = severity.ordinal();
            if (vulnSeverity >= min.ordinal() && vulnSeverity <= max.ordinal()) {
                output.add(v);
            }

        }
        return output;
    }

    /*
     * REQUIRES: tags != null
     * EFFECTS: returns all vulns. with all tags provided
     */
    public List<Vulnerability> findByTag(List<String> tags) {
        List<Vulnerability> output = new ArrayList<>();

        for (Vulnerability vulnerability : listOfVulnerabilities) {
            List<String> vulntags = vulnerability.getListOfTags();
            if (vulntags.containsAll(tags)) {
                output.add(vulnerability);
            }
        }
        return output;
    }

    /*
     * EFFECTS: returns all vulns. with boolean favorite == true
     */
    public List<Vulnerability> filterFavorites() {
        List<Vulnerability> output = new ArrayList<>();
        for (Vulnerability vulnerability : listOfVulnerabilities) {
            if (vulnerability.getIsFavorite()) {
                output.add(vulnerability);
            }
        }
        return output;
    }

    /*
     * REQUIRES: start != null and end != null and start comes before end
     * EFFECTS: returns all vulns. with boolean favorite == true
     */
    public List<Vulnerability> filterByDate(LocalDate start, LocalDate end) {
        List<Vulnerability> output = new ArrayList<>();

        for (Vulnerability vulnerability : listOfVulnerabilities) {
            LocalDate datePublished = vulnerability.getDatePublished();
            if (datePublished != null && !datePublished.isBefore(start) && !datePublished.isAfter(end)) {
                output.add(vulnerability);
            }
        }
        return output;
    }

    /*
     * REQUIRES: id != null and id != ""
     * MODIFIES: this
     * EFFECTS: removes vuln with id and returns true if remove works
     */
    public boolean deleteById(String id) {

        for (int i = 0; i < listOfVulnerabilities.size(); i++) {
            if (id.equals(listOfVulnerabilities.get(i).getId())) {
                EventLog.getInstance().logEvent(
                        new Event("Removed vulnerability with id: " + listOfVulnerabilities.get(i).getId() + "\n"));
                listOfVulnerabilities.remove(i);
                return true;
            }
        }

        return false;
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("vulnerabilities", vulnerabilitiesToJson());
        EventLog.getInstance().logEvent(new Event("Updated to JSON save file \n"));
        return json;
    }

    // EFFECTS: returns vulnerabilities in this database as a JSON array
    private JSONArray vulnerabilitiesToJson() {
        JSONArray jsonArray = new JSONArray();
        for (Vulnerability v : listOfVulnerabilities) {
            jsonArray.put(v.toJson());
        }
        return jsonArray;
    }
}
