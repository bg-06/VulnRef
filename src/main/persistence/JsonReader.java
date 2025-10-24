package persistence;

import model.Services;
import model.Severity;
import model.VulnDatabase;
import model.Vulnerability;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.json.*;

// Represents a reader that reads VulnDatabase from JSON data stored in file
public class JsonReader {

    // EFFECTS: constructs reader to read from source file
    public JsonReader(String source) {
        //stub
    }

    // EFFECTS: reads VulnDatabase from file and returns it;
    // throws IOException if an error occurs reading data from file
    public VulnDatabase read() throws IOException {
        return null; //stub
    }

    // EFFECTS: reads source file as string and returns it
    private String readFile(String source) throws IOException {
        return null; //stub
    }

    // EFFECTS: parses VulnDatabase from JSON object and returns it
    private VulnDatabase parseVulnDatabase(JSONObject jsonObject) {
        return null; //stub
    }

    // MODIFIES: vdb
    // EFFECTS: parses Vulnerability from JSON object and adds them to VulnDatabase
    private void addThingies(VulnDatabase vdb, JSONObject jsonObject) {
        //stub
    }

    // MODIFIES: vdb
    // EFFECTS: parses Vulnerability from JSON object and adds it to VulnDatabase
    private void addVulnerability(VulnDatabase vdb, JSONObject jsonObject) {
        //stub
    }
}
