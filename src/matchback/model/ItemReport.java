package matchback.model;

import java.time.LocalDate;
import java.util.Objects;

/** Shared base for lost and found reports. */
public abstract class ItemReport {
    private final String id;
    private final String name;
    private final String category;
    private final String color;
    private final String location;
    private final LocalDate date;
    private final String description;
    private final String privateDetail;
    private boolean returned;
    private String pairedReportId = "";

    protected ItemReport(String id, String name, String category, String color,
                         String location, LocalDate date, String description,
                         String privateDetail, boolean returned) {
        this.id = required(id, "Report ID");
        this.name = required(name, "Item name");
        this.category = ItemCategory.normalize(required(category, "Category"));
        this.color = required(color, "Colour");
        this.location = required(location, "Location");
        this.date = Objects.requireNonNull(date, "Date is required");
        this.description = required(description, "Description");
        this.privateDetail = privateDetail == null ? "" : privateDetail.trim();
        this.returned = returned;
    }

    private static String required(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty");
        }
        return value.trim();
    }

    public abstract String getType();
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getColor() { return color; }
    public String getLocation() { return location; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    /** Optional private note; never show in public report lists or match explanations. */
    public String getPrivateDetail() { return privateDetail; }
    public boolean isReturned() { return returned; }
    public void markReturned() { returned = true; }
    public String getPairedReportId() { return pairedReportId; }
    public void closeWithMatch(String reportId) {
        String partner = required(reportId, "Paired report ID");
        if (id.equals(partner)) throw new IllegalArgumentException("Cannot pair a report with itself");
        if (!pairedReportId.isEmpty() && !pairedReportId.equals(partner))
            throw new IllegalStateException("Report already paired");
        pairedReportId = partner;
        returned = true;
    }
    public String getStatus() { return returned ? "RETURNED" : "OPEN"; }

    @Override
    public String toString() {
        return getType() + " [" + id + "] " + name + " (" + category + ") - " + getStatus();
    }
}
