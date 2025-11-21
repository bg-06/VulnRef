package persistence;

import model.Services;
import model.Severity;
import model.VulnDatabase;
import model.Vulnerability;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import java.util.ArrayList;
import java.util.List;

import org.json.*;

// Represents a reader that reads VulnDatabase from JSON data stored in file
public class JsonReader {

    private String source;

    // EFFECTS: constructs reader to read from source file
    public JsonReader(String source) {
        this.source = source;
    }

    // EFFECTS: reads VulnDatabase from file and returns it;
    // throws IOException if an error occurs reading data from file
    public VulnDatabase read() throws IOException {
        String jsonData = readFile(source);
        JSONObject jsonObject = new JSONObject(jsonData);
        return parseVulnDatabase(jsonObject);
    }

    // EFFECTS: reads source file as string and returns it
    private String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(s -> contentBuilder.append(s));
        }

        return contentBuilder.toString();
    }

    // EFFECTS: parses VulnDatabase from JSON object and returns it
    private VulnDatabase parseVulnDatabase(JSONObject jsonObject) {
        VulnDatabase vdb = new VulnDatabase();
        addVulnerabilities(vdb, jsonObject);
        return vdb;
    }

    // MODIFIES: vdb
    // EFFECTS: parses Vulnerability from JSON object and adds them to VulnDatabase
    private void addVulnerabilities(VulnDatabase vdb, JSONObject jsonObject) {
        JSONArray jsonArray = jsonObject.getJSONArray("vulnerabilities");
        for (Object json : jsonArray) {
            JSONObject nextVuln = (JSONObject) json;
            addVulnerability(vdb, nextVuln);
        }
    }

    // MODIFIES: vdb
    // EFFECTS: parses Vulnerability from JSON object and adds it to VulnDatabase
    private void addVulnerability(VulnDatabase vdb, JSONObject jsonObject) {
        String uuid = jsonObject.getString("id");
        Services service = Services.valueOf(jsonObject.getString("service"));
        String cveId = jsonObject.getString("cveId");
        Severity severity = Severity.valueOf(jsonObject.getString("severity"));
        String description = jsonObject.getString("description");
        List<String> examples = toStringList(jsonObject.optJSONArray("examples"));
        List<String> tags = toStringList(jsonObject.optJSONArray("tags"));
        boolean favorite = jsonObject.getBoolean("favorite");

        Vulnerability v = new Vulnerability(uuid, service, cveId, severity, 
                                            description, examples, tags, favorite);
        vdb.addVulnerability(v);
    }
    
    // REQUIRES: jsonArray != null
    // EFFECTS: converts JSONArray of strings to a List<String>
    private List<String> toStringList(JSONArray jsonArray) {
        List<String> output = new ArrayList<>();

        for (int i = 0; i < jsonArray.length(); i++) {
            output.add(jsonArray.getString(i));
        }
        return output;
    }
}
