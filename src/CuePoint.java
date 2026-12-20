/**
 * One labeled spot in a track (for example "Drop" at 1:15) that tells the DJ
 * where to start a mix.
 *
 * IS-A relationships: CuePoint IS-A Saveable (can be written to the file) and
 * CuePoint IS-A Comparable (cue points are kept in time order).
 *
 * Responsibility: know a label and a position in seconds.
 */
public class CuePoint implements Saveable, Comparable<CuePoint> {

    private final String label;
    private final int positionSeconds;

    /**
     * Creates a cue point.
     *
     * @param label name of the spot (for example "Intro")
     * @param positionSeconds seconds from the start of the track (0 or more)
     * @throws InvalidTrackException if the label is empty or the position is negative
     */
    public CuePoint(String label, int positionSeconds) throws InvalidTrackException {
        String cleaned = FileText.clean(label);
        if (cleaned.isEmpty()) {
            throw new InvalidTrackException("A cue point needs a label such as Intro or Drop.");
        }
        if (positionSeconds < 0) {
            throw new InvalidTrackException("A cue point time cannot be negative.");
        }
        this.label = cleaned;
        this.positionSeconds = positionSeconds;
    }

    /** @return the label of this cue point */
    public String getLabel() {
        return label;
    }

    /** @return the position in seconds from the start of the track */
    public int getPositionSeconds() {
        return positionSeconds;
    }

    /** @return the cue point as one line for the save file */
    @Override
    public String toFileText() {
        return "CUE|" + label + "|" + positionSeconds;
    }

    /** @return text such as "Drop 1:15" for lists */
    @Override
    public String toString() {
        return label + " " + TimeFormat.format(positionSeconds);
    }

    /**
     * Orders cue points by their time in the track.
     *
     * @param other the cue point to compare to
     * @return negative, zero, or positive as this one comes before, with, or after other
     */
    @Override
    public int compareTo(CuePoint other) {
        return Integer.compare(positionSeconds, other.positionSeconds);
    }
}
