import java.util.ArrayList;
import java.util.Collections;

/**
 * The ordered list of tracks the DJ plans to play.
 *
 * HAS-MANY relationship: SetList HAS-MANY Track (aggregation).
 *
 * Responsibility: hold tracks in play order and add, remove, and reorder them.
 */
public class SetList {

    /** HAS-MANY: the set list HAS-MANY tracks, in play order. */
    private final ArrayList<Track> tracks = new ArrayList<Track>();

    /**
     * Adds a track to the end of the set.
     *
     * @param track the track to add
     */
    public void addTrack(Track track) {
        tracks.add(track);
    }

    /**
     * Removes the track at a position.
     *
     * @param index position of the track (0 is the first)
     */
    public void removeTrack(int index) {
        if (index >= 0 && index < tracks.size()) {
            tracks.remove(index);
        }
    }

    /**
     * Removes every copy of a track (used when a track is deleted from the library).
     *
     * @param track the track to remove
     */
    public void removeTrack(Track track) {
        while (tracks.remove(track)) {
            // keep removing until no copies are left
        }
    }

    /**
     * Swaps a track with the one before it.
     *
     * @param index position of the track to move up
     * @return true if the track moved (false if it was already first or the index is invalid)
     */
    public boolean moveUp(int index) {
        if (index <= 0 || index >= tracks.size()) {
            return false;
        }
        Collections.swap(tracks, index, index - 1);
        return true;
    }

    /**
     * Swaps a track with the one after it.
     *
     * @param index position of the track to move down
     * @return true if the track moved (false if it was already last or the index is invalid)
     */
    public boolean moveDown(int index) {
        if (index < 0 || index >= tracks.size() - 1) {
            return false;
        }
        Collections.swap(tracks, index, index + 1);
        return true;
    }

    /**
     * Says whether a track is already in the set.
     *
     * @param track the track to look for
     * @return true if the track is in the set
     */
    public boolean contains(Track track) {
        return tracks.contains(track);
    }

    /** @return the last track in the set, or null if the set is empty */
    public Track getLast() {
        if (tracks.isEmpty()) {
            return null;
        }
        return tracks.get(tracks.size() - 1);
    }

    /** @return a copy of the tracks in play order */
    public ArrayList<Track> getTracks() {
        return new ArrayList<Track>(tracks);
    }

    /** @return how many tracks are in the set */
    public int getSize() {
        return tracks.size();
    }

    /** Removes every track from the set. */
    public void clear() {
        tracks.clear();
    }
}
