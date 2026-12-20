/**
 * A remix of a song, which also knows who made the remix.
 *
 * IS-A relationship: Remix IS-A Track.
 *
 * Responsibility: know the remixer and show a display name like "Title (Name Remix)".
 */
public class Remix extends Track {

    private final String remixer;

    /**
     * Creates a remix.
     *
     * @param id unique id
     * @param title song title
     * @param artist artist name
     * @param bpm tempo
     * @param key Camelot key
     * @param energy energy level 1 to 10
     * @param lengthSeconds length in seconds
     * @param remixer name of the remixer
     * @throws InvalidTrackException if any value is not valid
     */
    public Remix(String id, String title, String artist, int bpm, String key,
            int energy, int lengthSeconds, String remixer) throws InvalidTrackException {
        super(id, title, artist, bpm, key, energy, lengthSeconds);
        if (FileText.clean(remixer).isEmpty()) {
            throw new InvalidTrackException("A remix needs the remixer's name.");
        }
        this.remixer = FileText.clean(remixer);
    }

    /** @return the name of the remixer */
    public String getRemixer() {
        return remixer;
    }

    @Override
    public String getDisplayName() {
        return getTitle() + " (" + remixer + " Remix)";
    }

    @Override
    public String getTypeName() {
        return "REMIX";
    }

    @Override
    public String getExtraText() {
        return remixer;
    }
}
