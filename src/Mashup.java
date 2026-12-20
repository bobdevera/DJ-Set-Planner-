/**
 * A mashup of two songs, which also knows the second source song.
 *
 * IS-A relationship: Mashup IS-A Track.
 *
 * Responsibility: know the second source and show a display name like "Title x Other".
 */
public class Mashup extends Track {

    private final String secondSource;

    /**
     * Creates a mashup.
     *
     * @param id unique id
     * @param title song title
     * @param artist artist name
     * @param bpm tempo
     * @param key Camelot key
     * @param energy energy level 1 to 10
     * @param lengthSeconds length in seconds
     * @param secondSource title of the second song in the mashup
     * @throws InvalidTrackException if any value is not valid
     */
    public Mashup(String id, String title, String artist, int bpm, String key,
            int energy, int lengthSeconds, String secondSource) throws InvalidTrackException {
        super(id, title, artist, bpm, key, energy, lengthSeconds);
        if (FileText.clean(secondSource).isEmpty()) {
            throw new InvalidTrackException("A mashup needs the name of the second song.");
        }
        this.secondSource = FileText.clean(secondSource);
    }

    /** @return the title of the second source song */
    public String getSecondSource() {
        return secondSource;
    }

    @Override
    public String getDisplayName() {
        return getTitle() + " x " + secondSource;
    }

    @Override
    public String getTypeName() {
        return "MASHUP";
    }

    @Override
    public String getExtraText() {
        return secondSource;
    }
}
