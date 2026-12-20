/**
 * Custom checked exception thrown when track, cue point, time, or file data is
 * not valid (for example a BPM of -5, a key like "13C", or a cue point that is
 * past the end of its track).
 *
 * IS-A relationship: InvalidTrackException IS-A Exception.
 *
 * Responsibility: report bad data with a clear, user-friendly message.
 */
public class InvalidTrackException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message that can be shown to the user.
     *
     * @param message explanation of what was wrong
     */
    public InvalidTrackException(String message) {
        super(message);
    }
}
