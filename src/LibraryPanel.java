import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * The Library tab: shows and searches the tracks, adds and removes tracks, adds a
 * track to the set, and edits the cue points of the selected track.
 *
 * IS-A relationship: LibraryPanel IS-A JPanel.
 * HAS-A relationship: LibraryPanel HAS-A Library and HAS-A SetList (they are shared with the window).
 *
 * Responsibility: the view and controller for the library and its cue points.
 */
public class LibraryPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Library library;
    private final SetList setList;
    private final Runnable onSetChanged;

    private final DefaultListModel<Track> trackModel = new DefaultListModel<Track>();
    private final JList<Track> trackList = new JList<Track>(trackModel);
    private final DefaultListModel<CuePoint> cueModel = new DefaultListModel<CuePoint>();
    private final JList<CuePoint> cueList = new JList<CuePoint>(cueModel);
    private final JTextField searchField = new JTextField(16);
    private final JTextField cueLabelField = new JTextField(10);
    private final JTextField cueTimeField = new JTextField("0:00", 6);
    private final JLabel cueTitle = new JLabel("Cue points (select a track)");
    private final JLabel statusLabel = new JLabel(" ");

    /**
     * Creates the Library tab.
     *
     * @param library the library to show
     * @param setList the set list that "Add to Set" adds to
     * @param onSetChanged code to run after the set list changes (refreshes the Set builder tab)
     */
    public LibraryPanel(Library library, SetList setList, Runnable onSetChanged) {
        this.library = library;
        this.setList = setList;
        this.onSetChanged = onSetChanged;
        setLayout(new BorderLayout(8, 8));

        // NORTH: search row
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        SearchListener searchListener = new SearchListener();
        searchButton.addActionListener(searchListener);
        searchField.addActionListener(searchListener);
        showAllButton.addActionListener(new ShowAllListener());
        searchRow.add(new JLabel("Search:"));
        searchRow.add(searchField);
        searchRow.add(searchButton);
        searchRow.add(showAllButton);
        add(searchRow, BorderLayout.NORTH);

        // CENTER: track list (inside a scroll pane so long lists can scroll)
        trackList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        trackList.addListSelectionListener(new TrackSelectionListener());
        add(new JScrollPane(trackList), BorderLayout.CENTER);

        // EAST: cue point panel
        add(buildCuePanel(), BorderLayout.EAST);

        // SOUTH: track buttons and a status line
        JPanel south = new JPanel(new BorderLayout());
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Track");
        JButton removeButton = new JButton("Remove Track");
        JButton addToSetButton = new JButton("Add to Set");
        addButton.addActionListener(new AddTrackListener());
        removeButton.addActionListener(new RemoveTrackListener());
        addToSetButton.addActionListener(new AddToSetListener());
        buttonRow.add(addButton);
        buttonRow.add(removeButton);
        buttonRow.add(addToSetButton);
        south.add(buttonRow, BorderLayout.NORTH);
        south.add(statusLabel, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        refresh();
    }

    private JPanel buildCuePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setPreferredSize(new Dimension(270, 100));
        panel.add(cueTitle, BorderLayout.NORTH);
        cueList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(cueList), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(3, 1, 4, 4));
        JPanel labelRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelRow.add(new JLabel("Label:"));
        labelRow.add(cueLabelField);
        JPanel timeRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        timeRow.add(new JLabel("Time (m:ss):"));
        timeRow.add(cueTimeField);
        JPanel cueButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addCueButton = new JButton("Add Cue");
        JButton removeCueButton = new JButton("Remove Cue");
        addCueButton.addActionListener(new AddCueListener());
        removeCueButton.addActionListener(new RemoveCueListener());
        cueButtons.add(addCueButton);
        cueButtons.add(removeCueButton);
        form.add(labelRow);
        form.add(timeRow);
        form.add(cueButtons);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    /** Re-shows the tracks that match the search box (all tracks if it is empty). */
    public void refresh() {
        Track selected = trackList.getSelectedValue();
        ArrayList<Track> matches = library.search(searchField.getText());
        trackModel.clear();
        for (Track track : matches) {
            trackModel.addElement(track);
        }
        if (selected != null && trackModel.contains(selected)) {
            trackList.setSelectedValue(selected, true);
        }
        refreshCues();
    }

    /** Shows the cue points of the selected track in the cue list. */
    private void refreshCues() {
        Track selected = trackList.getSelectedValue();
        cueModel.clear();
        if (selected == null) {
            cueTitle.setText("Cue points (select a track)");
            return;
        }
        cueTitle.setText("Cue points: " + selected.getDisplayName());
        for (CuePoint cue : selected.getCuePoints()) {
            cueModel.addElement(cue);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Problem", JOptionPane.ERROR_MESSAGE);
    }

    private Track requireSelectedTrack() {
        Track selected = trackList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a track in the list first.",
                    "No track selected", JOptionPane.INFORMATION_MESSAGE);
        }
        return selected;
    }

    /** Runs a search when the Search button is clicked or Enter is pressed in the search box. */
    private class SearchListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            refresh();
        }
    }

    /** Clears the search box and shows every track. */
    private class ShowAllListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            searchField.setText("");
            refresh();
        }
    }

    /** Updates the cue list when a different track is selected. */
    private class TrackSelectionListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (!e.getValueIsAdjusting()) {
                refreshCues();
            }
        }
    }

    /** Shows the Add Track form and adds the new track; bad input shows an error and asks again. */
    private class AddTrackListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            TrackForm form = new TrackForm();
            boolean finished = false;
            while (!finished) {
                int choice = JOptionPane.showConfirmDialog(LibraryPanel.this, form, "Add Track",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (choice != JOptionPane.OK_OPTION) {
                    finished = true;
                } else {
                    try {
                        Track track = form.buildTrack(library.nextId());
                        library.addTrack(track);
                        searchField.setText("");
                        refresh();
                        trackList.setSelectedValue(track, true);
                        statusLabel.setText("Added: " + track.getDisplayName());
                        finished = true;
                    } catch (InvalidTrackException ex) {
                        showError(ex.getMessage());
                    }
                }
            }
        }
    }

    /** Removes the selected track from the library (and from the set list). */
    private class RemoveTrackListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Track selected = requireSelectedTrack();
            if (selected == null) {
                return;
            }
            int choice = JOptionPane.showConfirmDialog(LibraryPanel.this,
                    "Remove \"" + selected.getDisplayName() + "\" from the library and the set?",
                    "Remove Track", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                library.removeTrack(selected);
                setList.removeTrack(selected);
                refresh();
                onSetChanged.run();
                statusLabel.setText("Removed: " + selected.getDisplayName());
            }
        }
    }

    /** Adds the selected track to the end of the set list. */
    private class AddToSetListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Track selected = requireSelectedTrack();
            if (selected == null) {
                return;
            }
            if (setList.contains(selected)) {
                showError("\"" + selected.getDisplayName() + "\" is already in the set.");
                return;
            }
            setList.addTrack(selected);
            onSetChanged.run();
            statusLabel.setText("Added to set (" + setList.getSize() + " tracks): " + selected.getDisplayName());
        }
    }

    /** Adds a cue point to the selected track using the label and time fields. */
    private class AddCueListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Track selected = requireSelectedTrack();
            if (selected == null) {
                return;
            }
            try {
                int seconds = TimeFormat.parse(cueTimeField.getText());
                selected.addCue(new CuePoint(cueLabelField.getText(), seconds));
                cueLabelField.setText("");
                cueTimeField.setText("0:00");
                refreshCues();
                onSetChanged.run();
            } catch (InvalidTrackException ex) {
                showError(ex.getMessage());
            }
        }
    }

    /** Removes the selected cue point from the selected track. */
    private class RemoveCueListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Track selected = requireSelectedTrack();
            if (selected == null) {
                return;
            }
            int index = cueList.getSelectedIndex();
            if (index < 0) {
                showError("Select a cue point to remove.");
                return;
            }
            selected.removeCue(index);
            refreshCues();
            onSetChanged.run();
        }
    }
}
