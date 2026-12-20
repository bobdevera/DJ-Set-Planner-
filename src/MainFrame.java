import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * The main window. It builds the tabbed layout and owns the objects the tabs share.
 *
 * IS-A relationship: MainFrame IS-A JFrame.
 * HAS-A relationships: MainFrame HAS-A Library, HAS-A Gig, HAS-A TransitionChecker,
 * HAS-A FileManager, HAS-A LibraryPanel, HAS-A SetPanel, and HAS-A GigPanel.
 *
 * Responsibility: build the window and handle Save and Load.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Library library = new Library();
    private final Gig gig = new Gig("", "");
    private final TransitionChecker checker = new TransitionChecker();
    private final FileManager fileManager = new FileManager();
    private final SetPanel setPanel;
    private final LibraryPanel libraryPanel;
    private final GigPanel gigPanel;

    /** Builds and lays out the window. */
    public MainFrame() {
        super("DJ Set Planner");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        setPanel = new SetPanel(library, gig.getSetList(), checker);
        libraryPanel = new LibraryPanel(library, gig.getSetList(), setPanel::refresh);
        gigPanel = new GigPanel(gig, fileManager);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Library", libraryPanel);
        tabs.addTab("Set builder", setPanel);
        tabs.addTab("Gig info", gigPanel);
        add(tabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save");
        JButton loadButton = new JButton("Load");
        saveButton.addActionListener(new SaveListener());
        loadButton.addActionListener(new LoadListener());
        bottom.add(saveButton);
        bottom.add(loadButton);
        add(bottom, BorderLayout.SOUTH);

        setSize(900, 560);
        setLocationRelativeTo(null);
    }

    /** Refreshes all three tabs from the model (used after loading a file). */
    private void refreshAll() {
        libraryPanel.refresh();
        setPanel.refresh();
        gigPanel.refresh();
    }

    /** Asks where to save, then saves the library, gig, and set list. */
    private class SaveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            gigPanel.applyFields();
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("djset.txt"));
            if (chooser.showSaveDialog(MainFrame.this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            File file = chooser.getSelectedFile();
            if (file.exists()) {
                int choice = JOptionPane.showConfirmDialog(MainFrame.this,
                        file.getName() + " already exists. Replace it?", "Replace file?",
                        JOptionPane.YES_NO_OPTION);
                if (choice != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            try {
                fileManager.save(library, gig, file);
                JOptionPane.showMessageDialog(MainFrame.this, "Saved to " + file.getName() + ".",
                        "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(MainFrame.this,
                        "Could not save the file: " + ex.getMessage(),
                        "Save problem", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** Asks which file to open, then loads the library, gig, and set list from it. */
    private class LoadListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(MainFrame.this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            try {
                fileManager.load(chooser.getSelectedFile(), library, gig);
                refreshAll();
                JOptionPane.showMessageDialog(MainFrame.this,
                        "Loaded " + library.getSize() + " track(s).", "Loaded",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(MainFrame.this,
                        "Could not read the file: " + ex.getMessage(),
                        "Load problem", JOptionPane.ERROR_MESSAGE);
            } catch (InvalidTrackException ex) {
                JOptionPane.showMessageDialog(MainFrame.this,
                        "That file could not be loaded.\n" + ex.getMessage()
                        + "\nNothing in the program was changed.",
                        "Load problem", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
