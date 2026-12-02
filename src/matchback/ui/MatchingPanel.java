package matchback.ui;

import matchback.matching.MatchResult;
import matchback.matching.MatchingStrategy;
import matchback.model.FoundItem;
import matchback.model.ItemReport;
import matchback.model.LostItem;
import matchback.repository.ReportRepository;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MatchingPanel extends JPanel {
    private final ReportRepository reports;
    private final MatchingStrategy matcher;
    private final Runnable onChanged;
    private final DefaultListModel<MatchResult> matchList = new DefaultListModel<>();
    private final JList<MatchResult> matchView = new JList<>(matchList);
    private final JButton closePair = new JButton("Pair & close both cases");
    private final JTextArea lostDetails = detailArea();
    private final JTextArea foundDetails = detailArea();
    private final JTextArea scoreDetails = detailArea();
    private final JComboBox<String> lostIds = new JComboBox<>();
    private boolean refreshing;

    public MatchingPanel(ReportRepository reports, MatchingStrategy matcher, Runnable onChanged) {
        super(new BorderLayout());
        this.reports = reports;
        this.matcher = matcher;
        this.onChanged = onChanged;
        add(matchingPanel(), BorderLayout.CENTER);
    }

    public void refresh() {
        String previous = (String) lostIds.getSelectedItem();
        refreshing = true;
        lostIds.removeAllItems();
        for (ItemReport report : reports.findAll()) {
            if (report instanceof LostItem && !report.isReturned()) lostIds.addItem(report.getId());
        }
        for (int i = 0; i < lostIds.getItemCount(); i++) {
            if (lostIds.getItemAt(i).equals(previous)) lostIds.setSelectedIndex(i);
        }
        refreshing = false;
        calculateMatches();
    }

    private static JTextArea detailArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new Insets(8, 8, 8, 8));
        return area;
    }

    private static JScrollPane detailPane(String title, JTextArea area) {
        JScrollPane pane = new JScrollPane(area);
        pane.setBorder(BorderFactory.createTitledBorder(title));
        return pane;
    }

    private void showSelection() {
        MatchResult selected = matchView.getSelectedValue();
        closePair.setEnabled(selected != null);
        foundDetails.setText(selected == null ? "Select a found item to compare." :
            ReportDisplay.details(findReport(selected.getFoundId())));
        scoreDetails.setText(selected == null ? "Select a candidate to see its score and reasons." :
            "Similarity: " + selected.getScore() + "/100\n" + String.join("\n", selected.getReasons()));
        foundDetails.setCaretPosition(0);
        scoreDetails.setCaretPosition(0);
    }

    private JPanel matchingPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Select an item you lost:")); top.add(lostIds);
        JButton calculate = new JButton("Find possible matches");
        calculate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateMatches();
            }
        });
        top.add(calculate);
        panel.add(top, BorderLayout.NORTH);
        lostIds.setRenderer(new ListCellRenderer<String>() {
            @Override
            public Component getListCellRendererComponent(JList<? extends String> list,
                String value, int index, boolean isSelected, boolean cellHasFocus) {
                DefaultListCellRenderer renderer = new DefaultListCellRenderer();
                ItemReport report = findReport(value);
                String text = report == null ? "Select a missing item" : report.getName() + " [" + value + "]";
                return renderer.getListCellRendererComponent(list, text, index, isSelected, cellHasFocus);
            }
        });
        lostIds.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateMatches();
            }
        });
        matchView.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        matchView.setCellRenderer(new ListCellRenderer<MatchResult>() {
            @Override
            public Component getListCellRendererComponent(JList<? extends MatchResult> list,
                MatchResult value, int index, boolean isSelected, boolean cellHasFocus) {
                JPanel row = new JPanel(new BorderLayout(12, 0));
                row.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                row.setBackground(isSelected ? list.getSelectionBackground() : list.getBackground());
                Color foreground = isSelected ? list.getSelectionForeground() : list.getForeground();
                ItemReport report = value == null ? null : findReport(value.getFoundId());
                JLabel item = new JLabel(report == null ? "" : report.getName() + " [" + report.getId() + "] — "
                    + report.getColor() + ", " + report.getLocation() + ", " + report.getDate());
                JLabel score = new JLabel(value == null ? "" : value.getScore() + "/100");
                score.setFont(score.getFont().deriveFont(11f));
                item.setForeground(foreground);
                score.setForeground(foreground);
                row.add(item, BorderLayout.CENTER);
                row.add(score, BorderLayout.EAST);
                return row;
            }
        });
        closePair.setEnabled(false);
        closePair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                closeSelectedPair();
            }
        });
        matchView.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    showSelection();
                }
            }
        });
        JScrollPane candidates = new JScrollPane(matchView);
        candidates.setBorder(BorderFactory.createTitledBorder("Found candidates - highest score first"));
        candidates.setMinimumSize(new Dimension(100, 85));
        JPanel comparison = new JPanel(new GridLayout(1, 2, 10, 0));
        comparison.add(detailPane("Missing item", lostDetails));
        comparison.add(detailPane("Found item", foundDetails));
        JPanel details = new JPanel(new BorderLayout(0, 8));
        details.add(comparison, BorderLayout.CENTER);
        JScrollPane explanation = detailPane("Why these items match", scoreDetails);
        explanation.setPreferredSize(new Dimension(100, 125));
        details.add(explanation, BorderLayout.SOUTH);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, candidates, details);
        split.setResizeWeight(0.25);
        split.setDividerLocation(130);
        panel.add(split, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(closePair, BorderLayout.NORTH);
        bottom.add(new JLabel("Select a match, verify the return, then pair and close both cases."), BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private ItemReport findReport(String id) {
        for (ItemReport report : reports.findAll()) {
            if (report.getId().equals(id)) return report;
        }
        return null;
    }

    private void closeSelectedPair() {
        MatchResult selected = matchView.getSelectedValue();
        if (selected == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
            "Pair missing report " + selected.getLostId() + " with found report " + selected.getFoundId()
            + "?\nSimilarity: " + selected.getScore() + "/100"
            + "\nConfirm these reports refer to the same item and it has been returned."
            + "\nBoth cases will be marked closed.",
            "Pair and close cases", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) UiSupport.runSafely(MatchingPanel.this, new UiSupport.Operation() {
            @Override
            public void run() throws IOException {
                reports.closeMatchedPair(selected.getLostId(), selected.getFoundId());
                onChanged.run();
                JOptionPane.showMessageDialog(MatchingPanel.this, "Reports paired. Both cases are now closed under Completed.");
            }
        });
    }

    private void calculateMatches() {
        if (refreshing) return;
        String id = (String) lostIds.getSelectedItem();
        matchList.clear();
        closePair.setEnabled(false);
        foundDetails.setText("Select a found item to compare.");
        scoreDetails.setText("Select a candidate to see its score and reasons.");
        if (id == null) {
            lostDetails.setText("Create an active missing-item report to find matches.");
            return;
        }
        LostItem selected = null;
        for (ItemReport report : reports.findAll()) {
            if (report instanceof LostItem && report.getId().equals(id)) selected = (LostItem) report;
        }
        if (selected == null || selected.isReturned()) return;
        lostDetails.setText(ReportDisplay.details(selected));
        lostDetails.setCaretPosition(0);
        List<MatchResult> results = new ArrayList<>();
        for (ItemReport report : reports.findAll()) {
            if (report instanceof FoundItem && !report.isReturned())
                results.add(matcher.match(selected, (FoundItem) report));
        }
        Collections.sort(results);
        for (MatchResult result : results) matchList.addElement(result);
        if (results.isEmpty()) scoreDetails.setText("No active found-item reports available.");
        else matchView.setSelectedIndex(0);
    }
}
