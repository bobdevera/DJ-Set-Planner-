import java.util.ArrayList;
import java.util.Collections;

/**
 * Combines the transition rules into one score and ranks tracks for Suggest.
 *
 * HAS-MANY relationship: TransitionChecker HAS-MANY TransitionRule (aggregation).
 *
 * Responsibility: run every rule and rank candidate tracks.
 */
public class TransitionChecker {

    /** HAS-MANY: the checker HAS-MANY rules, each called polymorphically. */
    private final ArrayList<TransitionRule> rules = new ArrayList<TransitionRule>();

    /** Creates a checker that uses the key rule and the BPM rule. */
    public TransitionChecker() {
        rules.add(new KeyRule());
        rules.add(new BpmRule());
    }

    /**
     * Averages the score of every rule.
     *
     * @param from the track that is playing
     * @param to the track that would play next
     * @return a score from 0 to 100
     */
    public int rate(Track from, Track to) {
        int total = 0;
        for (TransitionRule rule : rules) {
            total += rule.score(from, to);
        }
        return total / rules.size();
    }

    /**
     * Ranks the library tracks (that are not already in the set) by how well they
     * follow the given track, best first.
     *
     * @param last the track that is playing now
     * @param library the library to choose from
     * @param set the current set (tracks already in it are skipped)
     * @return the candidate tracks, best match first
     */
    public ArrayList<Track> suggestNext(Track last, Library library, SetList set) {
        ArrayList<Track> candidates = new ArrayList<Track>();
        for (Track track : library.getTracks()) {
            if (!set.contains(track)) {
                candidates.add(track);
            }
        }
        Collections.sort(candidates, (a, b) -> Integer.compare(rate(last, b), rate(last, a)));
        return candidates;
    }
}
