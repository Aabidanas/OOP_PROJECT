package matchback.ui;

import matchback.model.ItemReport;
import matchback.model.LostItem;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.print.PrinterException;

/** A plain-text poster preview. Swing handles printing and page layout. */
public class PosterDialog extends JDialog {
    public PosterDialog(Component parent, ItemReport report) {
        super(SwingUtilities.getWindowAncestor(parent), "Poster preview",
            Dialog.ModalityType.MODELESS);
        JTextArea poster = new JTextArea(createPosterText(report));
        poster.setFont(new Font(Font.SERIF, Font.PLAIN, 18));
        poster.setLineWrap(true);
        poster.setWrapStyleWord(true);
        poster.setMargin(new Insets(24, 24, 24, 24));
        poster.setCaretPosition(0);

        JLabel help = new JLabel("Edit the text or add return instructions, then choose Print.");
        help.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton print = new JButton("Print...");
        print.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    // Built-in Swing printing opens the system print dialog.
                    // Cancelling it does not change the report or print a document.
                    poster.print();
                } catch (PrinterException error) {
                    JOptionPane.showMessageDialog(PosterDialog.this,
                        "Could not print the poster: " + error.getMessage(),
                        "Printing failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        JButton close = new JButton("Close");
        close.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(print);
        buttons.add(close);
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.add(help, BorderLayout.NORTH);
        content.add(new JScrollPane(poster), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(450, 400));
        setSize(620, 700);
        setLocationRelativeTo(parent);
    }

    public static String createPosterText(ItemReport report) {
        if (report == null || report.isReturned())
            throw new IllegalArgumentException("Select an active report to create a poster.");
        String heading = report instanceof LostItem ? "LOST ITEM" : "FOUND ITEM";
        String placeLabel = report instanceof LostItem ? "Last seen at: " : "Found at: ";
        return heading + "\n\n" + report.getName() + "\n\n"
            + "Category: " + report.getCategory() + "\n"
            + "Colour: " + report.getColor() + "\n"
            + placeLabel + report.getLocation() + "\n"
            + "Date: " + report.getDate() + "\n\n"
            + "Description:\n" + report.getDescription() + "\n\n"
            + "Contact / return instructions:\n______________________________\n\n"
            + "Please quote report ID: " + report.getId() + "\n\n"
            + "Created with MatchBack";
    }
}
