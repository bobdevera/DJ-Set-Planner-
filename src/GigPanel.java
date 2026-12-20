import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The Gig info tab: edit the venue and date, and export a printable set list.
 *
 * IS-A relationship: GigPanel IS-A JPanel.
 * HAS-A relationship: GigPanel HAS-A Gig and HAS-A FileManager (shared with the window).
 *
 * Responsibility: the view and controller for the gig details.
 */
public class GigPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Gig gig;
    private final FileManager fileManager;
    private final JTextField venueField = new JTextField(20);
    private final JTextField dateField = new JTextField(20);
    private final JLabel statusLabel = new JLabel(" ");

    /**
     * Creates the Gig info tab.
     *
     * @param gig the gig to edit
     * @param fileManager used to export the set list
     */
    public GigPanel(Gig gig, FileManager fileManager) {
        this.gig = gig;
        this.fileManager = fileManager;
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Venue:"));
        form.add(venueField);
        form.add(new JLabel("Date:"));
        form.add(dateField);
        JPanel formWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formWrapper.add(form);
        add(formWrapper, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton updateButton = new JButton("Update Gig Info");
        JButton exportButton = new JButton("Export Printable Set List");
        updateButton.addActionListener(new UpdateListener());
        exportButton.addActionListener(new ExportListener());
        buttons.add(updateButton);
        buttons.add(exportButton);
        add(buttons, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        refresh();
    }

    /** Copies what is typed in the fields into the Gig object. */
    public void applyFields() {
        gig.setVenue(venueField.getText());
        gig.setDate(dateField.getText());
    }

    /** Shows the Gig object's venue and date in the fields. */
    public void refresh() {
        venueField.setText(gig.getVenue());
        dateField.setText(gig.getDate());
    }

    /** Saves the typed venue and date into the gig. */
    private class UpdateListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            applyFields();
            statusLabel.setText("Gig info updated.");
        }
    }

    /** Asks where to save, then writes a printable set list. */
    private class ExportListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            applyFields();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("setlist.txt"));
            if (chooser.showSaveDialog(GigPanel.this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            try {
                fileManager.exportSetList(gig, chooser.getSelectedFile());
                statusLabel.setText("Exported to " + chooser.getSelectedFile().getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(GigPanel.this,
                        "Could not export the set list: " + ex.getMessage(),
                        "Export problem", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
