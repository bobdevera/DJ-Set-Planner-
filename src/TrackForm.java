import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The form shown when the user adds a track. It lays out the input fields with a
 * GridLayout and turns what the user typed into the right kind of Track.
 *
 * IS-A relationship: TrackForm IS-A JPanel.
 *
 * Responsibility: collect and check the input for a new track.
 */
public class TrackForm extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JComboBox<String> typeBox =
            new JComboBox<String>(new String[] {"Original", "Remix", "Mashup"});
    private final JTextField titleField = new JTextField(18);
    private final JTextField artistField = new JTextField(18);
    private final JTextField bpmField = new JTextField(18);
    private final JComboBox<String> keyBox = new JComboBox<String>(CamelotKeys.getAllKeys());
    private final JComboBox<Integer> energyBox = new JComboBox<Integer>(buildEnergyChoices());
    private final JTextField lengthField = new JTextField("3:30", 18);
    private final JTextField extraField = new JTextField(18);

    /** Creates the form with its labels and fields. */
    public TrackForm() {
        setLayout(new GridLayout(0, 2, 6, 6));
        energyBox.setSelectedItem(5);
        add(new JLabel("Type:"));
        add(typeBox);
        add(new JLabel("Title:"));
        add(titleField);
        add(new JLabel("Artist:"));
        add(artistField);
        add(new JLabel("BPM (40-250):"));
        add(bpmField);
        add(new JLabel("Key (Camelot):"));
        add(keyBox);
        add(new JLabel("Energy (1-10):"));
        add(energyBox);
        add(new JLabel("Length (m:ss):"));
        add(lengthField);
        add(new JLabel("Remixer / 2nd song:"));
        add(extraField);
    }

    /** Builds the energy choices 1 to 10 using a 1D array. */
    private static Integer[] buildEnergyChoices() {
        Integer[] choices = new Integer[10];
        for (int i = 0; i < choices.length; i++) {
            choices[i] = i + 1;
        }
        return choices;
    }

    /**
     * Builds a track from what is typed in the form.
     *
     * @param id the unique id for the new track
     * @return the new track (an OriginalTrack, Remix, or Mashup)
     * @throws InvalidTrackException if anything in the form is not valid
     */
    public Track buildTrack(String id) throws InvalidTrackException {
        int bpm;
        try {
            bpm = Integer.parseInt(bpmField.getText().trim());
        } catch (NumberFormatException e) {
            throw new InvalidTrackException("BPM must be a whole number like 124.");
        }
        String title = titleField.getText();
        String artist = artistField.getText();
        String key = (String) keyBox.getSelectedItem();
        int energy = (Integer) energyBox.getSelectedItem();
        int length = TimeFormat.parse(lengthField.getText());
        String extra = extraField.getText();

        switch (typeBox.getSelectedIndex()) {
            case 1:
                return new Remix(id, title, artist, bpm, key, energy, length, extra);
            case 2:
                return new Mashup(id, title, artist, bpm, key, energy, length, extra);
            default:
                return new OriginalTrack(id, title, artist, bpm, key, energy, length);
        }
    }
}
