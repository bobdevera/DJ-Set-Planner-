/**
 * Holds the valid Camelot wheel keys (1A to 12B) in a 2D array and answers
 * questions about them.
 *
 * LO2: the wheel is a multidimensional array, KEYS[number - 1][letter], where
 * letter 0 is "A" (minor) and letter 1 is "B" (major).
 *
 * Responsibility: know which keys exist and where each one sits on the wheel.
 */
public final class CamelotKeys {

    /** Number of positions around the wheel. */
    public static final int POSITIONS = 12;

    /** The wheel: 12 rows (numbers) by 2 columns (A and B). */
    private static final String[][] KEYS = new String[POSITIONS][2];

    static {
        for (int row = 0; row < POSITIONS; row++) {
            KEYS[row][0] = (row + 1) + "A";
            KEYS[row][1] = (row + 1) + "B";
        }
    }

    private CamelotKeys() {
        // helper class: no objects needed
    }

    /**
     * Finds a key on the wheel.
     *
     * @param key a key such as "8A" (not case sensitive)
     * @return an array {row, column} or null if the key does not exist
     */
    public static int[] findPosition(String key) {
        if (key == null) {
            return null;
        }
        String wanted = key.trim().toUpperCase();
        for (int row = 0; row < KEYS.length; row++) {
            for (int col = 0; col < KEYS[row].length; col++) {
                if (KEYS[row][col].equals(wanted)) {
                    return new int[] {row, col};
                }
            }
        }
        return null;
    }

    /**
     * Says whether a key exists on the wheel.
     *
     * @param key a key such as "8A"
     * @return true if the key is valid
     */
    public static boolean isValid(String key) {
        return findPosition(key) != null;
    }

    /**
     * Returns the key in standard form (for example "8a" becomes "8A").
     *
     * @param key the key typed by the user
     * @return the upper case key
     */
    public static String normalize(String key) {
        return key == null ? "" : key.trim().toUpperCase();
    }

    /**
     * Returns every key as a 1D array, used to fill the key drop-down.
     *
     * @return all 24 keys in order (1A, 1B, 2A, ...)
     */
    public static String[] getAllKeys() {
        String[] all = new String[POSITIONS * 2];
        int next = 0;
        for (int row = 0; row < KEYS.length; row++) {
            for (int col = 0; col < KEYS[row].length; col++) {
                all[next] = KEYS[row][col];
                next++;
            }
        }
        return all;
    }
}
