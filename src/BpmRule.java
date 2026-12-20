/**
 * Scores a transition by how far apart the two tempos are.
 *
 * IS-A relationship: BpmRule IS-A TransitionRule.
 *
 * Responsibility: judge tempo compatibility.
 */
public class BpmRule implements TransitionRule {

    /**
     * A gap of 0 to 3 BPM scores 100, 4 to 6 scores 70, 7 to 10 scores 40,
     * and a bigger gap scores 0 (too far to pitch-shift smoothly).
     *
     * @param from the track that is playing
     * @param to the track that would play next
     * @return a score from 0 to 100
     */
    @Override
    public int score(Track from, Track to) {
        int gap = Math.abs(from.getBpm() - to.getBpm());
        if (gap <= 3) {
            return 100;
        }
        if (gap <= 6) {
            return 70;
        }
        if (gap <= 10) {
            return 40;
        }
        return 0;
    }
}
