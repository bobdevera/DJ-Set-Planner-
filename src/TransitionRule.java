/**
 * Interface for one way of judging how well one track mixes into the next.
 *
 * Responsibility: promise that every rule can score a transition from 0 to 100.
 *
 * Implemented by: KeyRule and BpmRule. TransitionChecker calls score() on
 * every rule without needing to know which kind of rule it is (polymorphism).
 */
public interface TransitionRule {

    /**
     * Scores a transition.
     *
     * @param from the track that is playing
     * @param to the track that would play next
     * @return a score from 0 (bad mix) to 100 (great mix)
     */
    int score(Track from, Track to);
}
