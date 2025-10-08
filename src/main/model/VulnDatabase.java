package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VulnDatabase {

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
     * EFFECTS: adds v to the database and returns true if adding works
     */
    public boolean addVulnerability(Vulnerability v) {
        return false; //stub
    }

     /*
     * EFFECTS: returns a list of all current vulnerabilities added to the database
     */
    public List<Vulnerability> getAllVulnerabilities() {
        return null; //stub
    }

    /*
     * REQUIRES: id != null and id != ""
     * EFFECTS: returns vulnerability with matching id or returns null if none is found
     */
    public Vulnerability getById(String id) {
        return null; //stub
    }

     /*
     * REQUIRES: s != null
     * EFFECTS: returns all vulns. with affectedService == s
     */
    public List<Vulnerability> findByService(Services s) {
        return null; //stub
    }

    /*
     * REQUIRES: keyword != null and keyword != ""
     * EFFECTS: returns all vulns. with keyword in CVE, description, a command, or a tag
     */
    public List<Vulnerability> findByKeyword(String keyword) {
        return null; //stub
    }
    
    /*
     * REQUIRES: min != null and max != null and min <= max
     * EFFECTS: returns all vulns. with severity between min and max, inclusive
     */
    public List<Vulnerability> findBySeverity(Severity min, Severity max) {
        return null; //stub
    }

    /*
     * REQUIRES: tags != null
     * EFFECTS: returns all vulns. with all tags provided
     */
    public List<Vulnerability> findByTag(List<String> tags) {
        return null; //stub
    }

    /*
     * EFFECTS: returns all vulns. with boolean favorite == true
     */
    public List<Vulnerability> filterFavorites() {
        return null; //stub
    }

    /*
     * REQUIRES: start != null and end != null and start comes before end
     * EFFECTS: returns all vulns. with boolean favorite == true
     */
    public List<Vulnerability> filterByDate(LocalDate start, LocalDate end) {
        return null; //stub
    }

    /*
     * REQUIRES: id != null and id != ""
     * MODIFIES: this
     * EFFECTS: removes vuln with id and returns true if remove works
     */
    public boolean deleteById(String id) {
        return false; //stub
    }
}
