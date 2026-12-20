import java.util.ArrayList;
import java.util.Collections;

/**
 * Abstract base class for every kind of track in the library.
 *
 * IS-A relationship: Track IS-A Saveable.
 * HAS-MANY relationship: Track HAS-MANY CuePoint (aggregation).
 * Subclasses: OriginalTrack, Remix, and Mashup each IS-A Track.
 *
 * Responsibility: know the data of one track, check that data, and hold its cue points.
 */
public abstract class Track implements Saveable {

    private final String id;
    private final String title;
    private final String artist;
    private final int bpm;
    private final String key;
    private final int energy;
    private final int lengthSeconds;
    /** HAS-MANY: this track HAS-MANY cue points. */
    private final ArrayList<CuePoint> cuePoints = new ArrayList<CuePoint>();

    /**
     * Creates a track and checks all of its data.
     *
     * @param id unique id such as "T3"
     * @param title song title
     * @param artist artist name
     * @param bpm tempo from 40 to 250
     * @param key Camelot key such as "8A"
     * @param energy energy level from 1 to 10
     * @param lengthSeconds length of the track in seconds (more than 0)
     * @throws InvalidTrackException if any value is not valid
     */
    protected Track(String id, String title, String artist, int bpm, String key,
            int energy, int lengthSeconds) throws InvalidTrackException {
        if (FileText.clean(title).isEmpty()) {
            throw new InvalidTrackException("A track needs a title.");
        }
        if (FileText.clean(artist).isEmpty()) {
            throw new InvalidTrackException("A track needs an artist.");
        }
        if (bpm < 40 || bpm > 250) {
            throw new InvalidTrackException("BPM must be between 40 and 250 (you entered " + bpm + ").");
        }
        if (!CamelotKeys.isValid(key)) {
            throw new InvalidTrackException("\"" + key + "\" is not a Camelot key. Use 1A to 12B, like 8A.");
        }
        if (energy < 1 || energy > 10) {
            throw new InvalidTrackException("Energy must be between 1 and 10 (you entered " + energy + ").");
        }
        if (lengthSeconds <= 0) {
            throw new InvalidTrackException("Track length must be more than 0:00.");
        }
        this.id = FileText.clean(id);
        this.title = FileText.clean(title);
        this.artist = FileText.clean(artist);
        this.bpm = bpm;
        this.key = CamelotKeys.normalize(key);
        this.energy = energy;
        this.lengthSeconds = lengthSeconds;
    }

    /** @return the unique id */
    public String getId() {
        return id;
    }

    /** @return the song title */
    public String getTitle() {
        return title;
    }

    /** @return the artist */
    public String getArtist() {
        return artist;
    }

    /** @return the tempo in beats per minute */
    public int getBpm() {
        return bpm;
    }

    /** @return the Camelot key such as "8A" */
    public String getKey() {
        return key;
    }

    /** @return the energy level from 1 to 10 */
    public int getEnergy() {
        return energy;
    }

    /** @return the track length in seconds */
    public int getLengthSeconds() {
        return lengthSeconds;
    }

    /**
     * Adds a cue point and keeps the cue points in time order.
     *
     * @param cue the cue point to add
     * @throws InvalidTrackException if the cue is after the end of the track
     */
    public void addCue(CuePoint cue) throws InvalidTrackException {
        if (cue.getPositionSeconds() > lengthSeconds) {
            throw new InvalidTrackException("Cue time " + TimeFormat.format(cue.getPositionSeconds())
                    + " is past the end of this " + TimeFormat.format(lengthSeconds) + " track.");
        }
        cuePoints.add(cue);
        Collections.sort(cuePoints);
    }

    /**
     * Removes the cue point at a position in the list.
     *
     * @param index position of the cue point (0 is the first)
     */
    public void removeCue(int index) {
        if (index >= 0 && index < cuePoints.size()) {
            cuePoints.remove(index);
        }
    }

    /** @return a copy of the list of cue points, in time order */
    public ArrayList<CuePoint> getCuePoints() {
        return new ArrayList<CuePoint>(cuePoints);
    }

    /** @return text such as "Intro 0:32 | Drop 1:15", or a note if there are none */
    public String getCueSummary() {
        if (cuePoints.isEmpty()) {
            return "no cue points yet";
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < cuePoints.size(); i++) {
            if (i > 0) {
                text.append(" | ");
            }
            text.append(cuePoints.get(i).toString());
        }
        return text.toString();
    }

    /** @return the name to show for this kind of track (differs by subclass) */
    public abstract String getDisplayName();

    /** @return the type word saved in the file: ORIGINAL, REMIX, or MASHUP */
    public abstract String getTypeName();

    /** @return the extra value saved for this type (remixer, second source, or empty) */
    public abstract String getExtraText();

    /** @return the track as one line for the save file (cue points are saved separately) */
    @Override
    public String toFileText() {
        return "TRACK|" + getTypeName() + "|" + id + "|" + title + "|" + artist + "|" + bpm + "|"
                + key + "|" + energy + "|" + lengthSeconds + "|" + getExtraText();
    }

    /** @return text for lists, such as "Title - Artist (8A, 124 BPM, E5, 6:30)" */
    @Override
    public String toString() {
        return getDisplayName() + " - " + artist + " (" + key + ", " + bpm + " BPM, E" + energy
                + ", " + TimeFormat.format(lengthSeconds) + ")";
    }
}
