/**
 * Interface for any object that can be written to the program's text file as
 * one line of text.
 *
 * Implemented by: Track (and its subclasses) and CuePoint.
 *
 * Responsibility: promise that an object can describe itself as one line of file text.
 *
 * FileManager writes saveable objects without needing to know which kind they are.
 */
public interface Saveable {

    /**
     * Returns this object as one line of text for the save file.
     *
     * @return the line to write to the file
     */
    String toFileText();
}
