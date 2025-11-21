package model;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class TestVulnDatabase {
    VulnDatabase vdb1;
    VulnDatabase vdb2;

    Vulnerability v1;
    Vulnerability v2;
    Vulnerability v3;
    Vulnerability v4;

    @BeforeEach
    void runBefore() {
        vdb1 = new VulnDatabase();
        vdb2 = new VulnDatabase();

        v1 = new Vulnerability();
        v2 = new Vulnerability("a", Services.DNS, "CVE-1234-1234", Severity.High, 
                             "Test Vuln", new ArrayList<>(), new ArrayList<>(), false);
        v3 = new Vulnerability("b", Services.FTP, "CVE-4321-4231", Severity.Medium, 
                             "FTP against anon user", new ArrayList<>(), new ArrayList<>(), true);
        v4 = new Vulnerability("c", Services.FTP, "CVE-4321-4231", Severity.Medium, 
                             "FTP against anon user", new ArrayList<>(), new ArrayList<>(), true);

        vdb2.addVulnerability(v1);
        vdb2.addVulnerability(v2);
        vdb2.addVulnerability(v3);
        vdb2.addVulnerability(v4);
        
    }

    @Test
    void testAddVuln() {
        vdb1.addVulnerability(v1);
        assertEquals(1, vdb1.getAllVulnerabilities().size());
        assertEquals(v1, vdb1.getAllVulnerabilities().get(0));

        vdb1.addVulnerability(v2);
        assertEquals(2, vdb1.getAllVulnerabilities().size());
        assertEquals(v2, vdb1.getAllVulnerabilities().get(1));

    }

    @Test
    void testGetById() {
        assertEquals(vdb2.getById(""), null);
        assertEquals(vdb2.getById("Unassigned"), v1);
        assertEquals(vdb2.getById("a"), v2);
        assertEquals(vdb2.getById("b"), v3);
    }

    @Test
    void testFindByService() {
        List<Vulnerability> emptyList = vdb2.findByService(Services.POP3);
        assertEquals(emptyList, new ArrayList<Vulnerability>());

        assertEquals(vdb2.findByService(Services.Unsassigned).get(0), v1);

        List<Vulnerability> dns = vdb2.findByService(Services.DNS);
        assertEquals(dns.size(), 1);;
        assertEquals(v2, dns.get(0));

        List<Vulnerability> ftp = vdb2.findByService(Services.FTP);
        assertEquals(ftp.size(), 2);;
        assertEquals(v3, ftp.get(0));
        assertEquals(v4, ftp.get(1));
    }

    @Test
    void testFindByKeyword() {

        v3.addToListOfCommands("nmap -Pn");
        v4.addToListOfTags("Linux");

        assertEquals(2, vdb2.findByKeyword("4321").size());

        List<Vulnerability> anon = vdb2.findByKeyword("ANON");
        assertEquals(2, anon.size());
        assertTrue(anon.contains(v3));
        assertTrue(anon.contains(v4));

        List<Vulnerability> nmap = vdb2.findByKeyword("nmap");
        assertEquals(1, nmap.size());
        assertEquals(v3, nmap.get(0));

        List<Vulnerability> linux = vdb2.findByKeyword("linux");
        assertEquals(1, linux.size());
        assertEquals(v4, linux.get(0));
    }

    @Test
    void testFindBySeverity() {
        List<Vulnerability> medToHigh = vdb2.findBySeverity(Severity.Medium, Severity.High);
        assertEquals(medToHigh.size(), 3);
        assertTrue(medToHigh.contains(v2));
        assertTrue(medToHigh.contains(v3));
        assertTrue(medToHigh.contains(v4));

        List<Vulnerability> high = vdb2.findBySeverity(Severity.High, Severity.High);
        assertEquals(1, high.size());
        assertEquals(v2, high.get(0));
    }

    @Test
    void testFindByTags() {
        v3.addToListOfTags("Linux");
        v3.addToListOfTags("HTB");
        v4.addToListOfTags("Linux");

        assertEquals(2, vdb2.findByTag(List.of("Linux")).size());
        List<Vulnerability> both = vdb2.findByTag(List.of("Linux", "HTB"));
        assertEquals(1, both.size());
        assertEquals(v3, both.get(0));

        assertEquals(vdb2.findByTag(List.of("Windows")), new ArrayList<Vulnerability>());
    }

    @Test
    void testFilterFavorites() {
        List<Vulnerability> favs = vdb2.filterFavorites();
        assertEquals(2, favs.size());
        assertTrue(favs.contains(v3));
        assertTrue(favs.contains(v4));
    }

    @Test
    void testFilterByDate() {
        v2.setDatePublished();
        v3.setDatePublished();

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate tomorrow = today.plusDays(1);

        List<Vulnerability> todayDate = vdb2.filterByDate(today, today);
        assertEquals(3, todayDate.size());
        assertTrue(todayDate.contains(v2));
        assertTrue(todayDate.contains(v3));

        List<Vulnerability> rangeOfDates = vdb2.filterByDate(yesterday, tomorrow);
        assertEquals(3, rangeOfDates.size());

        assertFalse(rangeOfDates.contains(v1));
        assertTrue(rangeOfDates.contains(v4));
    }

    @Test
    void testDeleteById() {
        assertTrue(vdb2.deleteById("b"));
        assertEquals(vdb2.getById("b"), null);
        assertEquals(3, vdb2.getAllVulnerabilities().size());

        assertFalse(vdb2.deleteById("zzz"));
        assertEquals(3, vdb2.getAllVulnerabilities().size());
    }
}
