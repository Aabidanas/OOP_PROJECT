package matchback.ui;

import matchback.matching.MatchResult;
import matchback.matching.MatchingStrategy;
import matchback.model.FoundItem;
import matchback.model.ItemCategory;
import matchback.model.ItemReport;
import matchback.model.LostItem;
import matchback.repository.ReportRepository;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;

public class RegistrationPanel extends JPanel {
    private final ReportRepository reports;
    private final MatchingStrategy matcher;
    private final Runnable onChanged;

    public RegistrationPanel(ReportRepository reports, MatchingStrategy matcher, Runnable onChanged) {
        super(new BorderLayout());
        this.reports = reports;
        this.matcher = matcher;
        this.onChanged = onChanged;
        add(registrationPanel(), BorderLayout.CENTER);
    }

    private JPanel registrationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 8));
        JComboBox<String> type = new JComboBox<>(new String[]{"I lost an item", "I found an item"});
        JTextField name = new JTextField();
        JComboBox<String> category = new JComboBox<>(ItemCategory.options());
        JTextField color = new JTextField();
        JTextField location = new JTextField();
        JTextField date = new JTextField(LocalDate.now().toString());
        JTextField description = new JTextField();
        addField(fields, "What happened?", type);
        addField(fields, "Item name", name);
        addField(fields, "Category", category);
        addField(fields, "Colour", color);
        addField(fields, "Where was it lost/found?", location);
        addField(fields, "When? (YYYY-MM-DD)", date);
        addField(fields, "Description", description);
        JButton submit = new JButton("Save report");
        submit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                UiSupport.runSafely(RegistrationPanel.this, new UiSupport.Operation() {
                    @Override
                    public void run() throws IOException {
                        String id = "R-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                        LocalDate reportDate = LocalDate.parse(date.getText().trim());
                        ItemReport report = "I lost an item".equals(type.getSelectedItem())
                            ? new LostItem(id, name.getText(), (String) category.getSelectedItem(), color.getText(),
                            location.getText(), reportDate, description.getText(), "", false)
                            : new FoundItem(id, name.getText(), (String) category.getSelectedItem(), color.getText(),
                            location.getText(), reportDate, description.getText(), "", false);
                        reports.save(report);
                        onChanged.run();
                        MatchResult best = findBestMatch(report);
                        if (best != null && best.getScore() >= 70) {
                            showMatchAnimation(best);
                        } else {
                            JOptionPane.showMessageDialog(RegistrationPanel.this, "Report saved: " + id
                                + "\nIt is now under Active reports. No strong possible match yet.");
                        }
                    }
                });
            }
        });
        JPanel form = new JPanel(new BorderLayout(8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        form.add(fields, BorderLayout.CENTER);
        form.add(submit, BorderLayout.SOUTH);
        panel.add(form, BorderLayout.NORTH);
        JTextArea note = new JTextArea("Enter the date in ISO format (for example 2026-11-23).\n"
            + "Choose a category from the list so similar items can be compared consistently.\n"
            + "This demonstration application does NOT provide user authentication or encrypted storage.");
        note.setEditable(false);
        note.setOpaque(false);
        panel.add(note, BorderLayout.CENTER);
        return panel;
    }

    private MatchResult findBestMatch(ItemReport newReport) {
        MatchResult best = null;
        for (ItemReport other : reports.findAll()) {
            if (other.getId().equals(newReport.getId()) || other.isReturned()) continue;
            MatchResult result = null;
            if (newReport instanceof LostItem && other instanceof FoundItem) {
                result = matcher.match((LostItem) newReport, (FoundItem) other);
            } else if (newReport instanceof FoundItem && other instanceof LostItem) {
                result = matcher.match((LostItem) other, (FoundItem) newReport);
            }
            if (result != null && (best == null || result.getScore() > best.getScore())) {
                best = result;
            }
        }
        return best;
    }

    private void showMatchAnimation(MatchResult result) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "MatchBack — Potential Match", false);
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        content.setBackground(new Color(236, 250, 240));

        JLabel title = new JLabel("POTENTIAL MATCH FOUND!", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 23f));
        title.setForeground(new Color(22, 112, 62));
        content.add(title, BorderLayout.NORTH);

        JPanel middle = new JPanel(new GridLayout(0, 1, 7, 7));
        middle.setOpaque(false);
        JLabel scoreLabel = new JLabel("Checking similarity...", SwingConstants.CENTER);
        scoreLabel.setFont(scoreLabel.getFont().deriveFont(Font.BOLD, 18f));
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setForeground(new Color(45, 160, 86));
        middle.add(scoreLabel);
        middle.add(bar);
        middle.add(new JLabel("Missing report: " + result.getLostId()
            + "    Found-item report: " + result.getFoundId(), SwingConstants.CENTER));
        middle.add(new JLabel("A possible match does NOT close either report.", SwingConstants.CENTER));
        content.add(middle, BorderLayout.CENTER);

        JButton close = new JButton("Close — view details in Possible Matches");
        close.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        content.add(close, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setSize(500, 290);
        dialog.setLocationRelativeTo(this);

        Timer timer = new Timer(20, null);
        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int next = Math.min(result.getScore(), bar.getValue() + 1);
                bar.setValue(next);
                scoreLabel.setText("Similarity: " + next + "/100");
                if (next >= result.getScore()) timer.stop();
            }
        });
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) {
                timer.stop();
            }
        });
        dialog.setVisible(true);
        timer.start();
    }

    private static void addField(JPanel panel, String label, JComponent field) {
        panel.add(new JLabel(label)); panel.add(field);
    }
}
