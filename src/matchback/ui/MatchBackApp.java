package matchback.ui;

import matchback.matching.MatchingStrategy;
import matchback.matching.RuleBasedMatcher;
import matchback.repository.CsvReportRepository;
import matchback.repository.ReportRepository;
import javax.swing.*;
import java.awt.Dimension;
import java.io.IOException;
import java.nio.file.Path;

public class MatchBackApp extends JFrame {
    private final ReportsPanel reportsPanel;
    private final MatchingPanel matchingPanel;

    public MatchBackApp(ReportRepository reports) {
        super("MatchBack — Report, Match and Return Items");
        MatchingStrategy matcher = new RuleBasedMatcher();
        // An ordinary interface callback lets panels request a refresh after saving.
        Runnable onChanged = new Runnable() {
            @Override
            public void run() { refreshAll(); }
        };
        reportsPanel = new ReportsPanel(reports, onChanged);
        matchingPanel = new MatchingPanel(reports, matcher, onChanged);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Reports", reportsPanel);
        tabs.addTab("Report an Item", new RegistrationPanel(reports, matcher, onChanged));
        tabs.addTab("Possible Matches", matchingPanel);
        add(tabs);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 650));
        setSize(1050, 780);
        setLocationRelativeTo(null);
        refreshAll();
    }

    private void refreshAll() {
        reportsPanel.refresh();
        matchingPanel.refresh();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    Path folder = Path.of("data");
                    ReportRepository repository = new CsvReportRepository(folder.resolve("reports.csv"));
                    new MatchBackApp(repository).setVisible(true);
                } catch (IOException | IllegalArgumentException e) {
                    JOptionPane.showMessageDialog(null, "Cannot start MatchBack: " + e.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
