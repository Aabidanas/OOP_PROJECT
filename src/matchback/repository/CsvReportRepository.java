package matchback.repository;

import matchback.model.FoundItem;
import matchback.model.ItemReport;
import matchback.model.LostItem;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class CsvReportRepository implements ReportRepository {
    private final Path file;
    // Week 4: one ArrayList stores both LostItem and FoundItem objects.
    private final ArrayList<ItemReport> reports = new ArrayList<>();

    public CsvReportRepository(Path file) throws IOException {
        this.file = file;
        load();
    }

    private void load() throws IOException {
        if (!Files.exists(file)) return;
        List<List<String>> rows;
        try {
            rows = CsvSupport.parse(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid report CSV: " + e.getMessage(), e);
        }
        for (List<String> row : rows) {
            if (row.size() != 10 && row.size() != 11) throw new IOException("Invalid report CSV row length");
            try {
                boolean returned = Boolean.parseBoolean(row.get(9));
                LocalDate date = LocalDate.parse(row.get(6));
                ItemReport report;
                if ("LOST".equals(row.get(0))) {
                    report = new LostItem(row.get(1), row.get(2), row.get(3), row.get(4), row.get(5), date, row.get(7), row.get(8), returned);
                } else if ("FOUND".equals(row.get(0))) {
                    report = new FoundItem(row.get(1), row.get(2), row.get(3), row.get(4), row.get(5), date, row.get(7), row.get(8), returned);
                } else throw new IOException("Unknown report type: " + row.get(0));
                if (row.size() == 11 && !row.get(10).isBlank()) {
                    if (!returned) throw new IOException("Paired report must be closed");
                    report.closeWithMatch(row.get(10));
                }
                if (findIndex(report.getId()) != -1) throw new IOException("Duplicate report ID");
                reports.add(report);
            } catch (RuntimeException e) {
                throw new IOException("Cannot load report CSV: " + e.getMessage(), e);
            }
        }
    }

    @Override
    public List<ItemReport> findAll() { return new ArrayList<>(reports); }

    private int findIndex(String id) {
        for (int i = 0; i < reports.size(); i++) {
            if (reports.get(i).getId().equals(id)) return i;
        }
        return -1;
    }

    @Override
    public List<ItemReport> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<ItemReport> filtered = new ArrayList<>();
        for (ItemReport report : reports) {
            String searchable = String.join(" ", report.getId(), report.getType(), report.getName(),
                report.getCategory(), report.getColor(), report.getLocation(), report.getDescription(),
                report.getDate().toString(), report.getStatus(), statusSearchTerms(report)).toLowerCase(Locale.ROOT);
            if (searchable.contains(q)) filtered.add(report);
        }
        return filtered;
    }

    private static String statusSearchTerms(ItemReport report) {
        if (report.isReturned()) return "completed case closed returned resolved";
        return report instanceof LostItem ? "active still missing" : "active waiting for owner";
    }

    @Override
    public void save(ItemReport report) throws IOException {
        if (findIndex(report.getId()) != -1) throw new IllegalArgumentException("Duplicate report ID");
        reports.add(report);
        try { writeAll(); } catch (IOException e) { reports.remove(reports.size() - 1); throw e; }
    }

    @Override
    public void update(ItemReport report) throws IOException {
        int index = findIndex(report.getId());
        if (index == -1) throw new IllegalArgumentException("Report not found");
        ItemReport previous = reports.set(index, report);
        try { writeAll(); } catch (IOException e) { reports.set(index, previous); throw e; }
    }

    @Override
    public void closeLostReport(String lostId) throws IOException {
        int index = findIndex(lostId);
        if (index == -1 || !(reports.get(index) instanceof LostItem))
            throw new IllegalArgumentException("Select a missing-item report");
        ItemReport original = reports.get(index);
        if (original.isReturned()) throw new IllegalStateException("Report is already closed");
        // Mutate a new object so failed storage cannot change the original report.
        LostItem closed = new LostItem(original.getId(), original.getName(), original.getCategory(),
            original.getColor(), original.getLocation(), original.getDate(), original.getDescription(),
            original.getPrivateDetail(), false);
        closed.markReturned();
        update(closed);
    }

    @Override
    public void closeMatchedPair(String lostId, String foundId) throws IOException {
        int lostIndex = findIndex(lostId);
        int foundIndex = findIndex(foundId);
        if (lostIndex == -1 || foundIndex == -1)
            throw new IllegalArgumentException("Report not found");
        ItemReport lost = reports.get(lostIndex);
        ItemReport found = reports.get(foundIndex);
        if (!(lost instanceof LostItem) || !(found instanceof FoundItem))
            throw new IllegalArgumentException("Select a lost report and a found report");
        if (lost.isReturned() || found.isReturned())
            throw new IllegalStateException("Both reports must still be active");
        // Replace both together so failed storage leaves the original objects active.
        reports.set(lostIndex, pairedCopy(lost, foundId));
        reports.set(foundIndex, pairedCopy(found, lostId));
        try {
            writeAll();
        } catch (IOException e) {
            reports.set(lostIndex, lost);
            reports.set(foundIndex, found);
            throw e;
        }
    }

    private static ItemReport pairedCopy(ItemReport source, String partnerId) {
        ItemReport copy = source instanceof LostItem
            ? new LostItem(source.getId(), source.getName(), source.getCategory(), source.getColor(),
                source.getLocation(), source.getDate(), source.getDescription(), source.getPrivateDetail(), false)
            : new FoundItem(source.getId(), source.getName(), source.getCategory(), source.getColor(),
                source.getLocation(), source.getDate(), source.getDescription(), source.getPrivateDetail(), false);
        copy.closeWithMatch(partnerId);
        return copy;
    }

    private void writeAll() throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        StringBuilder content = new StringBuilder();
        for (ItemReport report : reports) {
            content.append(CsvSupport.format(Arrays.asList(report.getType(), report.getId(),
                report.getName(), report.getCategory(), report.getColor(), report.getLocation(),
                report.getDate().toString(), report.getDescription(), report.getPrivateDetail(),
                Boolean.toString(report.isReturned()), report.getPairedReportId()))).append('\n');
        }
        Path temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "reports-", ".tmp");
        try {
            Files.writeString(temporary, content, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
