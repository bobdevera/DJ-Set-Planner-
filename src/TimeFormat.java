/**
 * Helper for converting between seconds and the "m:ss" text shown to the user.
 *
 * Responsibility: format and parse times.
 */
public final class TimeFormat {

    private TimeFormat() {
        // helper class: no objects needed
    }

    /**
     * Converts seconds to text such as "3:05".
     *
     * @param totalSeconds number of seconds (0 or more)
     * @return the time as minutes:seconds
     */
    public static String format(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
    }

    /**
     * Converts text such as "3:05" (or just "185") to seconds.
     *
     * @param text the time typed by the user
     * @return the number of seconds
     * @throws InvalidTrackException if the text is not a valid time
     */
    public static int parse(String text) throws InvalidTrackException {
        String message = "Time must look like 3:45 (minutes:seconds), but you typed \""
                + (text == null ? "" : text.trim()) + "\".";
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidTrackException(message);
        }
        String trimmed = text.trim();
        try {
            int result;
            int colon = trimmed.indexOf(':');
            if (colon < 0) {
                result = Integer.parseInt(trimmed);
            } else {
                int minutes = Integer.parseInt(trimmed.substring(0, colon).trim());
                int seconds = Integer.parseInt(trimmed.substring(colon + 1).trim());
                if (seconds < 0 || seconds > 59) {
                    throw new InvalidTrackException(message);
                }
                result = minutes * 60 + seconds;
            }
            if (result < 0) {
                throw new InvalidTrackException(message);
            }
            return result;
        } catch (NumberFormatException e) {
            throw new InvalidTrackException(message);
        }
    }
}
