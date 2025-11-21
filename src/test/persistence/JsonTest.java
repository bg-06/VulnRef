package persistence;

import model.Services;
import model.Severity;
import model.VulnDatabase;
import model.Vulnerability;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class JsonTest {
    protected void checkVulnerability(String id, Services affectedService, String cve, Severity severity, 
                                      String description, List<String> listOfCommands, List<String> listOfTags,
                                      boolean favorite, LocalDate date, Vulnerability v) {
        assertEquals(id, v.getId());
        assertEquals(affectedService, v.getAffectedService());
        assertEquals(cve, v.getCVE());
        assertEquals(severity, v.getSeverity());
        assertEquals(description, v.getDescription());
        assertEquals(listOfCommands, v.getListOfCommands());
        assertEquals(listOfTags, v.getListOfTags());
        assertEquals(favorite, v.getIsFavorite());
        assertEquals(date, v.getDatePublished());
    }
}
