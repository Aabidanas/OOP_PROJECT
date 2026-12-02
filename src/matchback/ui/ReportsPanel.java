package matchback.ui;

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

public class ReportsPanel extends JPanel {
    private final ReportRepository reports;
    private final Runnable onChanged;
    private final DefaultListModel<ItemReport> openReportList = new DefaultListModel<>();
    private final DefaultListModel<ItemReport> closedReportList = new DefaultListModel<>();
    private final JList<ItemReport> openReportView = new JList<>(openReportList);
    private final JList<ItemReport> closedReportView = new JList<>(closedReportList);
    private final JLabel summary = new JLabel();
    private final JTextField search = new JTextField(25);

    public ReportsPanel(ReportRepository reports, Runnable onChanged) {
        super(new BorderLayout());
        this.reports = reports;
        this.onChanged = onChanged;
        openReportView.setCellRenderer(reportRenderer());
        closedReportView.setCellRenderer(reportRenderer());
        add(dashboardPanel(), BorderLayout.CENTER);
    }

    public void refresh() {
        refreshReports();
    }

    private static ListCellRenderer<ItemReport> reportRenderer() {
        // Week 6: this anonymous class implements the ListCellRenderer interface.
        return new ListCellRenderer<ItemReport>() {
            @Override
            public Component getListCellRendererComponent(JList<? extends ItemReport> list,
                ItemReport value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = new JLabel(value == null ? "" : ReportDisplay.summary(value));
                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                label.setBackground(isSelected ? list.getSelectionBackground() : list.getBackground());
                label.setForeground(isSelected ? list.getSelectionForeground() : list.getForeground());
                return label;
            }
        };
    }

    private JPanel dashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        summary.setFont(summary.getFont().deriveFont(Font.BOLD, 15f));
        top.add(summary, BorderLayout.NORTH);
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Search by item, place, date or status:"));
        filter.add(search);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshReports();
            }
        });
        filter.add(searchButton);
        JButton reset = new JButton("Show all");
        reset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                search.setText("");
                refreshReports();
            }
        });
        filter.add(reset);
        top.add(filter, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);

        JTabbedPane statusTabs = new JTabbedPane();
        statusTabs.addTab("Active — still missing / waiting for owner", reportArea(openReportView));
        statusTabs.addTab("Completed — returned / resolved", reportArea(closedReportView));
        panel.add(statusTabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JButton resolveLost = new JButton("Close selected missing-item report (after return)");
        resolveLost.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resolveLostReport(openReportView.getSelectedValue());
            }
        });
        bottom.add(resolveLost, BorderLayout.NORTH);
        JButton poster = new JButton("Create poster for selected report");
        poster.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ItemReport selected = openReportView.getSelectedValue();
                if (statusTabs.getSelectedIndex() != 0 || selected == null || selected.isReturned()) {
                    JOptionPane.showMessageDialog(ReportsPanel.this,
                        "Select a report in the Active tab first.");
                    return;
                }
                new PosterDialog(ReportsPanel.this, selected).setVisible(true);
            }
        });
        bottom.add(poster, BorderLayout.CENTER);
        bottom.add(new JLabel("Possible match = suggestion only. A report stays active until return is confirmed. Confirm the return before closing a case."), BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JSplitPane reportArea(JList<ItemReport> view) {
        view.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTextArea info = new JTextArea("Select a report to see its public details.", 6, 55);
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        view.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    ItemReport r = view.getSelectedValue();
                    info.setText(r == null ? "Select a report to see its public details." : ReportDisplay.details(r));
                }
            }
        });
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            new JScrollPane(view), new JScrollPane(info));
        split.setResizeWeight(0.7);
        return split;
    }

    private void resolveLostReport(ItemReport selected) {
        if (!(selected instanceof LostItem) || selected.isReturned()) {
            JOptionPane.showMessageDialog(this, "Select an active missing-item report first.");
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this,
            "Has the owner received this item?\n" + selected.getName()
            + " (" + selected.getId() + ")\n"
            + "Only close this report after confirming the return.",
            "Confirm item returned", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmation == JOptionPane.YES_OPTION) UiSupport.runSafely(ReportsPanel.this, new UiSupport.Operation() {
            @Override
            public void run() throws IOException {
                reports.closeLostReport(selected.getId());
                onChanged.run();
                JOptionPane.showMessageDialog(ReportsPanel.this, "Missing-item report marked completed. It will now appear under Completed.");
            }
        });
    }

    private void refreshReports() {
        openReportList.clear();
        closedReportList.clear();
        int open = 0, closed = 0, lost = 0, found = 0;
        for (ItemReport report : reports.findAll()) {
            if (report instanceof LostItem) lost++; else found++;
            if (report.isReturned()) closed++; else open++;
        }
        for (ItemReport report : reports.search(search.getText())) {
            if (report.isReturned()) closedReportList.addElement(report);
            else openReportList.addElement(report);
        }
        summary.setText("Active reports: " + open + "     Completed: " + closed
            + "     Reported missing: " + lost + "     Reported found: " + found);
    }
}
