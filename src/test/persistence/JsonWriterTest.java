package persistence;

import model.Services;
import model.Severity;
import model.VulnDatabase;
import model.Vulnerability;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExcludeFromJacocoGeneratedReport
class JsonWriterTest extends JsonTest {
    // NOTE TO CPSC 210 STUDENTS: the strategy in designing tests for the JsonWriter
    // is to
    // write data to a file and then use the reader to read it back in and check
    // that we
    // read in a copy of what was written out.

    VulnDatabase vdb = new VulnDatabase();

    Vulnerability v1 = new Vulnerability(
            "uuidA",
            Services.FTP,
            "CVE-1234-1111",
            Severity.High,
            "desc1",
            new ArrayList<>(),
            new ArrayList<>(),
            true);

    Vulnerability v2 = new Vulnerability(
            "uuidB",
            Services.SMB,
            "CVE-2222-3333",
            Severity.VeryHigh,
            "desc2",
            new ArrayList<>(Arrays.asList("cmdA")),
            new ArrayList<>(Arrays.asList("tagA", "tagB")),
            false);

    @Test
    void testWriterInvalidFile() {
        try {
            JsonWriter writer = new JsonWriter("./data/my\0illegal:fileName.json");
            writer.open();
            fail("IOException was expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    void testWriterEmptyVulnDb() {
        try {
            VulnDatabase vdb = new VulnDatabase();
            JsonWriter writer = new JsonWriter("./data/testWriterEmptyVulnDb.json");
            writer.open();
            writer.write(vdb);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterEmptyVulnDb.json");
            vdb = reader.read();
            assertEquals(0, vdb.getAllVulnerabilities().size());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

    private void setup() {

    }

    @Test
    void testWriterGeneralDatabase() {
        try {
            vdb.addVulnerability(v1);
            vdb.addVulnerability(v2);

            JsonWriter writer = new JsonWriter("./data/testWriterGeneralVulnDb.json");
            writer.open();
            writer.write(vdb);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterGeneralVulnDb.json");
            VulnDatabase readBack = reader.read();
            List<Vulnerability> list = readBack.getAllVulnerabilities();
            assertEquals(2, list.size());

            checkVulnerability("uuidA", Services.FTP, "CVE-1234-1111", Severity.High,
                    "desc1", new ArrayList<>(), new ArrayList<>(), true, LocalDate.now(), list.get(0));

            checkVulnerability("uuidB", Services.SMB, "CVE-2222-3333", Severity.VeryHigh,
                    "desc2", new ArrayList<>(Arrays.asList("cmdA")),
                    new ArrayList<>(Arrays.asList("tagA", "tagB")), false, LocalDate.now(), list.get(1));
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

}