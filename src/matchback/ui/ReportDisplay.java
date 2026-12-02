package matchback.ui;

import matchback.model.ItemReport;
import matchback.model.LostItem;

final class ReportDisplay {
    private ReportDisplay() { }

    static String details(ItemReport r) {
        return "ID: " + r.getId() + "\nReport: " + (r instanceof LostItem ? "Someone lost this item" : "Someone found this item") + "\nName: " + r.getName()
            + "\nCategory: " + r.getCategory() + "\nColour: " + r.getColor()
            + "\nLocation: " + r.getLocation() + "\nDate: " + r.getDate()
            + "\nDescription: " + r.getDescription() + "\nStatus: " + status(r)
            + (r.getPairedReportId().isEmpty() ? "" : "\nPaired report: " + r.getPairedReportId());
    }

    static String status(ItemReport report) {
        if (report.isReturned()) return report.getPairedReportId().isEmpty()
            ? "Completed — returned / resolved" : "Case closed — paired and returned";
        return report instanceof LostItem ? "Active — still missing" : "Active — waiting for owner";
    }

    static String summary(ItemReport report) {
        String action = report instanceof LostItem ? "I lost" : "I found";
        return action + ": " + report.getName() + " [" + report.getId() + "] — " + status(report);
    }
}
