package matchback.ui;

import java.awt.Component;
import java.io.IOException;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;

final class UiSupport {
    private UiSupport() { }

    interface Operation {
        void run() throws IOException;
    }

    static void runSafely(Component parent, Operation operation) {
        try {
            operation.run();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(parent, "Enter a valid date: YYYY-MM-DD",
                "Invalid date", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException | IOException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Operation failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
