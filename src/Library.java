import java.util.ArrayList;
import java.util.HashMap;

/**
 * The collection of all of the DJ's tracks.
 *
 * HAS-MANY relationship: Library HAS-MANY Track (aggregation).
 *
 * Responsibility: hold tracks, add and remove them, search them, and look them up by id.
 */
public class Library {

    /** HAS-MANY: the library HAS-MANY tracks, in the order they were added. */
    private final ArrayList<Track> tracks = new ArrayList<Track>();
    /** Fast lookup of a track by its id. */
    private final HashMap<String, Track> trackById = new HashMap<String, Track>();
    private int nextNumber = 1;

    /** @return a new unique track id such as "T4" */
    public String nextId() {
        String id = "T" + nextNumber;
        nextNumber++;
        return id;
    }

    /**
     * Adds a track. A track whose id is already in the library is not added.
     *
     * @param track the track to add
     * @return true if the track was added
     */
    public boolean addTrack(Track track) {
        if (trackById.containsKey(track.getId())) {
            return false;
        }
        tracks.add(track);
        trackById.put(track.getId(), track);
        keepIdCounterAhead(track.getId());
        return true;
    }

    /**
     * Removes a track from the library.
     *
     * @param track the track to remove
     */
    public void removeTrack(Track track) {
        tracks.remove(track);
        trackById.remove(track.getId());
    }

    /**
     * Finds tracks whose title or artist contains the search text.
     *
     * @param text the text to look for (not case sensitive); empty returns every track
     * @return the matching tracks
     */
    public ArrayList<Track> search(String text) {
        String wanted = text == null ? "" : text.trim().toLowerCase();
        ArrayList<Track> matches = new ArrayList<Track>();
        for (Track track : tracks) {
            if (wanted.isEmpty()
                    || track.getDisplayName().toLowerCase().contains(wanted)
                    || track.getArtist().toLowerCase().contains(wanted)) {
                matches.add(track);
            }
        }
        return matches;
    }

    /**
     * Looks up a track by id.
     *
     * @param id the id to find
     * @return the track, or null if there is none
     */
    public Track getById(String id) {
        return trackById.get(id);
    }

    /** @return a copy of the list of all tracks */
    public ArrayList<Track> getTracks() {
        return new ArrayList<Track>(tracks);
    }

    /** @return how many tracks are in the library */
    public int getSize() {
        return tracks.size();
    }

    /** Removes every track and restarts the id numbering. */
    public void clear() {
        tracks.clear();
        trackById.clear();
        nextNumber = 1;
    }

    /** Makes sure new ids never repeat ids that were loaded from a file. */
    private void keepIdCounterAhead(String id) {
        if (id.length() > 1 && id.length() <= 9 && id.charAt(0) == 'T'
                && id.substring(1).matches("\\d+")) {
            int number = Integer.parseInt(id.substring(1));
            if (number >= nextNumber) {
                nextNumber = number + 1;
            }
        }
    }
}
