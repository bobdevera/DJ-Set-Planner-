/**
 * Small helper that keeps text safe for the save file. The file uses the "|"
 * character to separate values, so "|" and line breaks are replaced.
 *
 * Responsibility: clean up text before it is stored or saved.
 */
public final class FileText {

    private FileText() {
        // helper class: no objects needed
    }

    /**
     * Trims the text and replaces characters that would break the file format.
     *
     * @param text the text to clean (null becomes an empty string)
     * @return the cleaned text
     */
    public static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.trim().replace('|', '/').replace('\n', ' ').replace('\r', ' ');
    }
}
