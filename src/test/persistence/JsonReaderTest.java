package persistence;

import model.Services;
import model.Severity;
import model.VulnDatabase;
import model.Vulnerability;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@ExcludeFromJacocoGeneratedReport
class JsonReaderTest extends JsonTest {

    @Test
    void testReaderNonExistentFile() {
        JsonReader reader = new JsonReader("./data/noSuchFile.json");
        try {
            VulnDatabase vdb = reader.read();
            fail("IOException expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    void testReaderEmptyVulnDb() {
        JsonReader reader = new JsonReader("./data/testReaderEmptyVulnDb.json");
        try {
            VulnDatabase vdb = reader.read();
            assertEquals(0, vdb.getAllVulnerabilities().size());
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }

    @Test
    void testReaderGeneralVulnDb() {
        JsonReader reader = new JsonReader("./data/testReaderGeneralVulnDb.json");
        try {
            VulnDatabase vdb = reader.read();
            List<Vulnerability> list = vdb.getAllVulnerabilities();
            assertEquals(2, list.size());

            checkVulnerability("uuidA", Services.FTP, "CVE-1234-1111", Severity.High,
                    "desc1", new ArrayList<>(), new ArrayList<>(), true, LocalDate.now(), list.get(0));

            checkVulnerability("uuidB", Services.SMB, "CVE-2222-3333", Severity.VeryHigh,
                    "desc2", new ArrayList<>(Arrays.asList("cmdA")), 
                    new ArrayList<>(Arrays.asList("tagA", "tagB")), false,  LocalDate.now(),  list.get(1));
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }
}