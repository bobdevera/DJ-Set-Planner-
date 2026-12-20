/**
 * A normal, original song.
 *
 * IS-A relationship: OriginalTrack IS-A Track.
 *
 * Responsibility: provide the display name and file type for an original song.
 */
public class OriginalTrack extends Track {

    /**
     * Creates an original track.
     *
     * @param id unique id
     * @param title song title
     * @param artist artist name
     * @param bpm tempo
     * @param key Camelot key
     * @param energy energy level 1 to 10
     * @param lengthSeconds length in seconds
     * @throws InvalidTrackException if any value is not valid
     */
    public OriginalTrack(String id, String title, String artist, int bpm, String key,
            int energy, int lengthSeconds) throws InvalidTrackException {
        super(id, title, artist, bpm, key, energy, lengthSeconds);
    }

    @Override
    public String getDisplayName() {
        return getTitle();
    }

    @Override
    public String getTypeName() {
        return "ORIGINAL";
    }

    @Override
    public String getExtraText() {
        return "";
    }
}
