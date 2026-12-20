import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;

/**
 * The Set builder tab: shows the set list with each track's cue points underneath,
 * and lets the user reorder tracks, remove tracks, and ask for a suggestion.
 *
 * IS-A relationship: SetPanel IS-A JPanel.
 * HAS-A relationship: SetPanel HAS-A SetList, Library, and TransitionChecker (shared with the window).
 *
 * Responsibility: the view and controller for the set list.
 */
public class SetPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Library library;
    private final SetList setList;
    private final TransitionChecker checker;

    private final DefaultListModel<Track> model = new DefaultListModel<Track>();
    private final JList<Track> list = new JList<Track>(model);
    private final JLabel statusLabel = new JLabel(" ");

    /**
     * Creates the Set builder tab.
     *
     * @param library the library that suggestions come from
     * @param setList the set list to show and edit
     * @param checker the checker that ranks suggestions
     */
    public SetPanel(Library library, SetList setList, TransitionChecker checker) {
        this.library = library;
        this.setList = setList;
        this.checker = checker;
        setLayout(new BorderLayout(8, 8));

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new SetRenderer());
        add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(4, 1, 6, 6));
        JButton upButton = new JButton("Move Up");
        JButton downButton = new JButton("Move Down");
        JButton removeButton = new JButton("Remove");
        JButton suggestButton = new JButton("Suggest Next");
        upButton.addActionListener(new MoveUpListener());
        downButton.addActionListener(new MoveDownListener());
        removeButton.addActionListener(new RemoveListener());
        suggestButton.addActionListener(new SuggestListener());
        buttons.add(upButton);
        buttons.add(downButton);
        buttons.add(removeButton);
        buttons.add(suggestButton);
        JPanel east = new JPanel(new BorderLayout());
        east.add(buttons, BorderLayout.NORTH);
        add(east, BorderLayout.EAST);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(statusLabel);
        add(south, BorderLayout.SOUTH);

        refresh();
    }

    /** Re-shows the set list from the SetList object, keeping the selection if possible. */
    public void refresh() {
        int selected = list.getSelectedIndex();
        model.clear();
        for (Track track : setList.getTracks()) {
            model.addElement(track);
        }
        if (selected >= 0 && selected < model.size()) {
            list.setSelectedIndex(selected);
        }
        statusLabel.setText(setList.getSize() + " track(s) in the set");
    }

    private int requireSelection() {
        int index = list.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Select a track in the set list first.",
                    "No track selected", JOptionPane.INFORMATION_MESSAGE);
        }
        return index;
    }

    /** Moves the selected track one place earlier in the set. */
    private class MoveUpListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int index = requireSelection();
            if (index >= 0 && setList.moveUp(index)) {
                refresh();
                list.setSelectedIndex(index - 1);
            }
        }
    }

    /** Moves the selected track one place later in the set. */
    private class MoveDownListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int index = requireSelection();
            if (index >= 0 && setList.moveDown(index)) {
                refresh();
                list.setSelectedIndex(index + 1);
            }
        }
    }

    /** Removes the selected track from the set (it stays in the library). */
    private class RemoveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int index = requireSelection();
            if (index >= 0) {
                setList.removeTrack(index);
                refresh();
            }
        }
    }

    /** Ranks the library by how well each track follows the last track in the set. */
    private class SuggestListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Track last = setList.getLast();
            if (last == null) {
                JOptionPane.showMessageDialog(SetPanel.this,
                        "Add at least one track to the set first, so there is a track to follow.",
                        "Suggest Next", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            ArrayList<Track> ranked = checker.suggestNext(last, library, setList);
            if (ranked.isEmpty()) {
                JOptionPane.showMessageDialog(SetPanel.this,
                        "Every track in the library is already in the set.",
                        "Suggest Next", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            DefaultListModel<String> choices = new DefaultListModel<String>();
            int shown = Math.min(5, ranked.size());
            for (int i = 0; i < shown; i++) {
                Track candidate = ranked.get(i);
                choices.addElement(candidate.getDisplayName() + " - " + candidate.getArtist()
                        + "   (score " + checker.rate(last, candidate) + "/100)");
            }
            JList<String> choiceList = new JList<String>(choices);
            choiceList.setSelectedIndex(0);
            JPanel dialogPanel = new JPanel(new BorderLayout(6, 6));
            dialogPanel.add(new JLabel("Best tracks to follow \"" + last.getDisplayName()
                    + "\". Click OK to add the selected one to the set."), BorderLayout.NORTH);
            dialogPanel.add(new JScrollPane(choiceList), BorderLayout.CENTER);
            int choice = JOptionPane.showConfirmDialog(SetPanel.this, dialogPanel, "Suggest Next Track",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice == JOptionPane.OK_OPTION && choiceList.getSelectedIndex() >= 0) {
                setList.addTrack(ranked.get(choiceList.getSelectedIndex()));
                refresh();
            }
        }
    }

    /**
     * Draws each set list row as two lines: the track, then its cue points.
     *
     * IS-A relationships: SetRenderer IS-A JLabel and IS-A ListCellRenderer.
     */
    private static class SetRenderer extends JLabel implements ListCellRenderer<Track> {

        private static final long serialVersionUID = 1L;

        SetRenderer() {
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Track> list, Track value,
                int index, boolean isSelected, boolean cellHasFocus) {
            setText("<html><b>" + (index + 1) + ". " + escape(value.getDisplayName()) + "</b> - "
                    + escape(value.getArtist()) + " (" + value.getKey() + ", " + value.getBpm()
                    + " BPM, E" + value.getEnergy() + ")<br>&nbsp;&nbsp;&nbsp;&nbsp;Cues: "
                    + escape(value.getCueSummary()) + "</html>");
            setBackground(isSelected ? list.getSelectionBackground() : list.getBackground());
            setForeground(isSelected ? list.getSelectionForeground() : list.getForeground());
            return this;
        }

        private static String escape(String text) {
            return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }
}
