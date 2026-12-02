package matchback;

import matchback.matching.MatchResult;
import matchback.matching.RuleBasedMatcher;
import matchback.model.FoundItem;
import matchback.model.LostItem;
import matchback.model.ItemReport;
import matchback.model.ItemCategory;
import matchback.repository.CsvReportRepository;
import matchback.repository.ReportRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import matchback.repository.CsvSupport;
import java.time.LocalDate;
import matchback.ui.PosterDialog;

/** Run with java -ea matchback.TestMatchBack. Uses a new temporary directory. */
public class TestMatchBack {
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("matchback-test-");
        Path reportFile = folder.resolve("reports.csv");
        ReportRepository repo = new CsvReportRepository(reportFile);
        LostItem lost = new LostItem("L1", "Wallet", "Accessories", "Black", "Library",
            LocalDate.of(2026, 11, 21), "black, leather \"wallet\"", "", false);
        FoundItem found = new FoundItem("F1", "Wallet", "Accessories", "Black", "Library",
            LocalDate.of(2026, 11, 22), "black, leather \"wallet\"", "initials on inside", false);
        repo.save(lost);
        repo.save(found);
        MatchResult result = new RuleBasedMatcher().match(lost, found);
        check(result.getScore() == 100, "Exact match expected 100 points");
        check(!lost.isReturned() && !found.isReturned(), "A possible match must not close either report");
        check(repo.search("library").size() == 2, "Search should find both reports");
        repo = new CsvReportRepository(reportFile);
        check(repo.findAll().size() == 2, "Reports should persist after reload");
        check(repo.findAll().get(0).getDescription().equals("black, leather \"wallet\""), "Quoted CSV content survives reload");
        check(repo.findAll().get(0).getPrivateDetail().isEmpty(), "Optional private field survives reload");
        FoundItem noDetail = new FoundItem("F2", "Keys", "Keys", "Silver", "Cafeteria",
            LocalDate.of(2026, 11, 23), "One metal key", null, false);
        repo.save(noDetail);
        repo = new CsvReportRepository(reportFile);
        check(findReport(repo, "F2").getPrivateDetail().isEmpty(),
            "Null optional detail is stored and loaded as blank");
        check(repo.search("initials on inside").isEmpty(), "Private details are not publicly searchable");
        check(repo.search("active").size() == 3, "Displayed Active status is searchable");
        check(repo.search("still missing").size() == 1, "Missing status wording is searchable");
        check(repo.search("waiting for owner").size() == 2, "Found status wording is searchable");
        repo.closeLostReport("L1");
        check(repo.search("completed").size() == 1, "Displayed Completed status is searchable");
        check(repo.search("case closed").size() == 1, "Closed status wording is searchable");
        check(repo.search("active").size() == 2, "Closed report is removed from active search results");
        repo = new CsvReportRepository(reportFile);
        check(findReport(repo, "L1").isReturned(), "Manually resolved report survives reload");
        check(!findReport(repo, "F1").isReturned(), "Manual closure does not select a found report");
        testMatchedPair(folder);
        testMatchingRules();
        testCategories(folder);
        testPosters();
        testDemoReports(folder);
        System.out.println("PASS: scoring, category normalization, status search, CSV compatibility, manual and pair closure, persisted links and failed-write rollback");
    }

    private static void testMatchedPair(Path folder) throws Exception {
        Path file = folder.resolve("paired-reports.csv");
        // Existing ten-column files must still load before being saved with pair links.
        String legacyLost = CsvSupport.format(Arrays.asList("LOST", "L10", "Wallet", "Accessories",
            "Black", "Library", "2026-11-21", "Leather wallet", "", "false"));
        String legacyFound = CsvSupport.format(Arrays.asList("FOUND", "F10", "Wallet", "Accessories",
            "Black", "Library", "2026-11-22", "Leather wallet", "Private initials", "false"));
        Files.writeString(file, legacyLost + "\n" + legacyFound + "\n", StandardCharsets.UTF_8);
        ReportRepository pairs = new CsvReportRepository(file);
        boolean invalidPairRejected = false;
        try { pairs.closeMatchedPair("F10", "L10"); }
        catch (IllegalArgumentException expected) { invalidPairRejected = true; }
        check(invalidPairRejected, "Wrong report types cannot be paired");
        boolean missingRejected = false;
        try { pairs.closeMatchedPair("L10", "missing"); }
        catch (IllegalArgumentException expected) { missingRejected = true; }
        check(missingRejected, "Missing report cannot be paired");
        pairs.closeMatchedPair("L10", "F10");
        check(pairs.search("RETURNED").size() == 2, "Both cases close together");
        pairs = new CsvReportRepository(file);
        check(pairs.search("RETURNED").size() == 2, "Both closures survive reload");
        check(pairs.search("completed").size() == 2, "Both paired cases are searchable as completed");
        check(pairs.search("case closed").size() == 2, "Both paired cases are searchable as closed");
        check(pairs.findAll().get(0).getPairedReportId().equals("F10"), "Lost report retains found link");
        check(pairs.findAll().get(1).getPairedReportId().equals("L10"), "Found report retains lost link");
        boolean repeatRejected = false;
        try { pairs.closeMatchedPair("L10", "F10"); }
        catch (IllegalStateException expected) { repeatRejected = true; }
        check(repeatRejected, "Closed cases cannot be paired again");
        check(pairs.search("Private initials").isEmpty(), "Pairing keeps private details out of search");

        Path blockedFile = folder.resolve("blocked-reports.csv");
        ReportRepository blocked = new CsvReportRepository(blockedFile);
        blocked.save(new LostItem("L20", "Keys", "Keys", "Silver", "Library",
            LocalDate.of(2026, 11, 21), "Metal key", "", false));
        blocked.save(new FoundItem("F20", "Keys", "Keys", "Silver", "Library",
            LocalDate.of(2026, 11, 22), "Metal key", "", false));
        boolean wrongTypeRejected = false;
        try { blocked.closeLostReport("F20"); }
        catch (IllegalArgumentException expected) { wrongTypeRejected = true; }
        check(wrongTypeRejected, "Manual missing-report closure rejects a found report");
        // A nonempty directory at the target reliably forces the replacement to fail.
        Files.delete(blockedFile);
        Files.createDirectory(blockedFile);
        Files.writeString(blockedFile.resolve("blocker"), "occupied");
        ItemReport originalLost = findReport(blocked, "L20");
        boolean manualWriteFailed = false;
        try { blocked.closeLostReport("L20"); }
        catch (IOException expected) { manualWriteFailed = true; }
        check(manualWriteFailed, "Manual closure reports a storage failure");
        check(!originalLost.isReturned() && !findReport(blocked, "L20").isReturned(),
            "Failed manual closure leaves the original object and stored entry active");
        boolean writeFailed = false;
        try { blocked.closeMatchedPair("L20", "F20"); }
        catch (IOException expected) { writeFailed = true; }
        check(writeFailed, "Storage error must be reported");
        check(blocked.search("RETURNED").isEmpty(), "Failed write leaves both cases active");
        for (ItemReport report : blocked.findAll()) {
            check(report.getPairedReportId().isEmpty(), "Failed write leaves no partial pair links");
        }
    }

    private static ItemReport findReport(ReportRepository repository, String id) {
        for (ItemReport report : repository.findAll()) {
            if (report.getId().equals(id)) return report;
        }
        throw new AssertionError("Expected report: " + id);
    }

    private static void testCategories(Path folder) throws Exception {
        LostItem lost = new LostItem("LC", "Bag", "bag", "Black", "Library",
            LocalDate.of(2026, 11, 21), "Leather bag", "", false);
        FoundItem found = new FoundItem("FC", "Bag", "BAGS", "Black", "Library",
            LocalDate.of(2026, 11, 22), "Leather bag", "", false);
        check(lost.getCategory().equals("Bags") && found.getCategory().equals("Bags"),
            "Legacy singular and plural categories share a canonical label");
        check(new RuleBasedMatcher().match(lost, found).getScore() == 100,
            "Category spelling variants do not lose category points");
        check(ItemCategory.normalize(" accessory ").equals("Accessories"), "Accessory alias is recognized");
        check(ItemCategory.normalize("Historical category").equals("Historical category"),
            "Unrecognized legacy categories are preserved");
        for (String category : ItemCategory.options()) {
            check(ItemCategory.normalize(category).equals(category), "Every dropdown choice stays canonical");
        }
        Path file = folder.resolve("legacy-category.csv");
        Files.writeString(file, CsvSupport.format(Arrays.asList("LOST", "OLD", "Bag", "bag", "Black",
            "Library", "2026-11-21", "Leather bag", "old private note", "false")) + "\n", StandardCharsets.UTF_8);
        ReportRepository repository = new CsvReportRepository(file);
        check(findReport(repository, "OLD").getCategory().equals("Bags"), "Old CSV categories normalize on load");
        repository.closeLostReport("OLD");
        repository = new CsvReportRepository(file);
        check(findReport(repository, "OLD").getPrivateDetail().equals("old private note"),
            "Removing the input does not discard historical private data");
    }

    private static void testMatchingRules() {
        LostItem lost = new LostItem("LS", "Wallet", "Accessories", "Black", "Library",
            LocalDate.of(2026, 11, 21), "The black, black leather wallet!", "Secret mark", false);
        FoundItem partial = new FoundItem("FS", "Purse", "accessories", "BLACK", "Library",
            LocalDate.of(2026, 11, 22), "A black leather purse", "Different private detail", false);
        MatchResult result = new RuleBasedMatcher().match(lost, partial);
        check(result.getScore() == 93, "Repeated words, punctuation and common words do not distort overlap");
        check(result.getReasons().contains("Description keyword overlap (+8)"), "Partial overlap has an explainable score");
        FoundItem nearby = new FoundItem("FN", "Case", "Other", "Blue", "North Library",
            LocalDate.of(2026, 11, 27), "Unrelated", "", false);
        check(new RuleBasedMatcher().match(lost, nearby).getScore() == 18,
            "Partial location adds 10 and dates within seven days add 8");
        FoundItem unrelated = new FoundItem("FU", "Bottle", "Kitchen", "Blue", "Gym",
            LocalDate.of(2026, 12, 20), "A different object", "", false);
        check(new RuleBasedMatcher().match(lost, unrelated).getScore() == 0, "Unrelated reports score zero");
        FoundItem commonWordsOnly = new FoundItem("FC", "Object", "Other", "Blue", "Gym",
            LocalDate.of(2026, 12, 20), "the and a", "", false);
        check(new RuleBasedMatcher().match(lost, commonWordsOnly).getScore() == 0,
            "Descriptions containing only ignored words do not divide by zero");
        check(result.compareTo(new MatchResult("LS", "LOW", 18, result.getReasons())) < 0,
            "Higher scoring candidates sort first");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void testDemoReports(Path folder) throws Exception {
        Path demoCopy = folder.resolve("demo-reports.csv");
        Files.copy(Path.of("examples", "reports-demo.csv"), demoCopy);
        ReportRepository demo = new CsvReportRepository(demoCopy);
        LostItem lost = (LostItem) findReport(demo, "DEMO-L1");
        RuleBasedMatcher matcher = new RuleBasedMatcher();
        MatchResult strongest = matcher.match(lost, (FoundItem) findReport(demo, "DEMO-F1"));
        MatchResult alternative = matcher.match(lost, (FoundItem) findReport(demo, "DEMO-F2"));
        MatchResult unrelated = matcher.match(lost, (FoundItem) findReport(demo, "DEMO-F3"));
        check(strongest.getScore() == 77, "Realistic wallet example should score 77/100");
        check(alternative.getScore() == 61, "Different-colour wallet should score 61/100");
        check(unrelated.getScore() == 8, "Unrelated backpack should score only for nearby dates");
        check(strongest.compareTo(alternative) < 0 && alternative.compareTo(unrelated) < 0,
            "The realistic examples should rank strongest to weakest");
        check(strongest.getReasons().contains("Partially matching location (+10)")
            && strongest.getReasons().contains("Dates within seven days (+8)")
            && strongest.getReasons().contains("Description keyword overlap (+9)"),
            "The imperfect match must explain where its points come from");
    }

    private static void testPosters() {
        LostItem lost = new LostItem("POSTER-L", "Wallet", "Accessories", "Black", "Library",
            LocalDate.of(2026, 11, 21), "Leather wallet, with a zip", "PRIVATE LOST DETAIL", false);
        FoundItem found = new FoundItem("POSTER-F", "Keys", "Keys", "Silver", "Cafeteria",
            LocalDate.of(2026, 11, 22), "Two keys on a ring", "PRIVATE FOUND DETAIL", false);
        String lostPoster = PosterDialog.createPosterText(lost);
        String foundPoster = PosterDialog.createPosterText(found);
        check(lostPoster.startsWith("LOST ITEM"), "Missing item poster has the correct heading");
        check(foundPoster.startsWith("FOUND ITEM"), "Found item poster has the correct heading");
        check(lostPoster.contains("Last seen at: Library") && lostPoster.contains("2026-11-21")
            && lostPoster.contains("Leather wallet, with a zip") && lostPoster.contains("POSTER-L"),
            "Lost poster includes the public details and report ID");
        check(foundPoster.contains("Found at: Cafeteria") && foundPoster.contains("POSTER-F"),
            "Found poster includes the location and report ID");
        check(!lostPoster.contains("PRIVATE LOST DETAIL") && !foundPoster.contains("PRIVATE FOUND DETAIL"),
            "Private identifying details are excluded from posters");
        check(!lost.isReturned() && !found.isReturned(), "Creating posters does not close reports");
        lost.markReturned();
        boolean closedRejected = false;
        try { PosterDialog.createPosterText(lost); }
        catch (IllegalArgumentException expected) { closedRejected = true; }
        check(closedRejected, "Closed reports cannot generate an active lost/found poster");
        boolean emptyRejected = false;
        try { PosterDialog.createPosterText(null); }
        catch (IllegalArgumentException expected) { emptyRejected = true; }
        check(emptyRejected, "A report must be selected before generating a poster");
    }
}
