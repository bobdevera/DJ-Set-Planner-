/**
 * Scores a transition by how close the two keys are on the Camelot wheel.
 *
 * IS-A relationship: KeyRule IS-A TransitionRule.
 * Uses the CamelotKeys 2D array to find each key's row (number) and column (A or B).
 *
 * Responsibility: judge key compatibility.
 */
public class KeyRule implements TransitionRule {

    /**
     * Same key scores 100. Same number with the other letter, or one step around
     * the wheel with the same letter, scores 90. One step with the other letter
     * scores 40. Two steps with the same letter scores 50. Anything else scores 0.
     *
     * @param from the track that is playing
     * @param to the track that would play next
     * @return a score from 0 to 100
     */
    @Override
    public int score(Track from, Track to) {
        int[] a = CamelotKeys.findPosition(from.getKey());
        int[] b = CamelotKeys.findPosition(to.getKey());
        if (a == null || b == null) {
            return 0;
        }
        int rowGap = Math.abs(a[0] - b[0]);
        int steps = Math.min(rowGap, CamelotKeys.POSITIONS - rowGap);
        boolean sameLetter = a[1] == b[1];
        if (steps == 0) {
            return sameLetter ? 100 : 90;
        }
        if (steps == 1) {
            return sameLetter ? 90 : 40;
        }
        if (steps == 2 && sameLetter) {
            return 50;
        }
        return 0;
    }
}
