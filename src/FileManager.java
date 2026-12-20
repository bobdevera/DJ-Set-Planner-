import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Saves and loads the library and gig as text, and exports a printable set list.
 *
 * Uses the Saveable interface so tracks and cue points are written the same way.
 * Every file is opened with try-with-resources so it is always closed.
 *
 * File format (one item per line, values separated by "|"):
 *   DJSETPLANNER|1
 *   GIG|venue|date
 *   TRACK|type|id|title|artist|bpm|key|energy|lengthSeconds|extra
 *   CUE|label|seconds          (belongs to the TRACK line above it)
 *   SET|trackId                (in play order)
 *
 * Responsibility: file input and output.
 */
public class FileManager {

    /**
     * Saves the library and gig (with its set list) to a text file.
     *
     * @param library the library to save
     * @param gig the gig to save
     * @param file the file to write
     * @throws IOException if the file cannot be written
     */
    public void save(Library library, Gig gig, File file) throws IOException {
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(file)))) {
            out.println("DJSETPLANNER|1");
            out.println("GIG|" + FileText.clean(gig.getVenue()) + "|" + FileText.clean(gig.getDate()));
            for (Track track : library.getTracks()) {
                writeSaveable(out, track);
                for (CuePoint cue : track.getCuePoints()) {
                    writeSaveable(out, cue);
                }
            }
            for (Track track : gig.getSetList().getTracks()) {
                out.println("SET|" + track.getId());
            }
            if (out.checkError()) {
                throw new IOException("The file could not be written completely.");
            }
        }
    }

    /**
     * Loads a saved file. Nothing in the program changes unless the whole file is valid.
     *
     * @param file the file to read
     * @param library the library to fill (existing tracks are replaced)
     * @param gig the gig to fill (venue, date, and set list are replaced)
     * @throws IOException if the file cannot be read
     * @throws InvalidTrackException if the file is not a valid DJ Set Planner file
     */
    public void load(File file, Library library, Gig gig) throws IOException, InvalidTrackException {
        Library loadedLibrary = new Library();
        ArrayList<String> setIds = new ArrayList<String>();
        String venue = "";
        String date = "";
        Track lastTrack = null;
        int lineNumber = 0;

        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line = in.readLine();
            while (line != null) {
                lineNumber++;
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split("\\|", -1);
                    try {
                        if (lineNumber == 1 && !parts[0].equals("DJSETPLANNER")) {
                            throw new InvalidTrackException("This is not a DJ Set Planner file.");
                        }
                        switch (parts[0]) {
                            case "DJSETPLANNER":
                                break;
                            case "GIG":
                                requireParts(parts, 3);
                                venue = parts[1];
                                date = parts[2];
                                break;
                            case "TRACK":
                                lastTrack = parseTrack(parts);
                                loadedLibrary.addTrack(lastTrack);
                                break;
                            case "CUE":
                                requireParts(parts, 3);
                                if (lastTrack == null) {
                                    throw new InvalidTrackException("A cue point has no track before it.");
                                }
                                lastTrack.addCue(new CuePoint(parts[1], parseInt(parts[2])));
                                break;
                            case "SET":
                                requireParts(parts, 2);
                                setIds.add(parts[1]);
                                break;
                            default:
                                throw new InvalidTrackException("Unknown line type \"" + parts[0] + "\".");
                        }
                    } catch (InvalidTrackException e) {
                        throw new InvalidTrackException("Line " + lineNumber + ": " + e.getMessage());
                    }
                }
                line = in.readLine();
            }
        }

        if (lineNumber == 0) {
            throw new InvalidTrackException("The file is empty.");
        }
        for (String id : setIds) {
            if (loadedLibrary.getById(id) == null) {
                throw new InvalidTrackException("The set list uses track \"" + id + "\", which is not in the file.");
            }
        }

        // The whole file was valid, so now it is safe to replace what is in the program.
        library.clear();
        for (Track track : loadedLibrary.getTracks()) {
            library.addTrack(track);
        }
        gig.setVenue(venue);
        gig.setDate(date);
        gig.getSetList().clear();
        for (String id : setIds) {
            gig.getSetList().addTrack(library.getById(id));
        }
    }

    /**
     * Writes a printable, numbered set list.
     *
     * @param gig the gig whose set list is exported
     * @param file the text file to write
     * @throws IOException if the file cannot be written
     */
    public void exportSetList(Gig gig, File file) throws IOException {
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(file)))) {
            out.println("SET LIST");
            out.println("Venue: " + gig.getVenue());
            out.println("Date:  " + gig.getDate());
            out.println();
            int number = 1;
            for (Track track : gig.getSetList().getTracks()) {
                out.println(number + ". " + track.getDisplayName() + " - " + track.getArtist());
                out.println("   Key " + track.getKey() + ", " + track.getBpm() + " BPM, energy "
                        + track.getEnergy() + ", length " + TimeFormat.format(track.getLengthSeconds()));
                out.println("   Cue points: " + track.getCueSummary());
                out.println();
                number++;
            }
            if (out.checkError()) {
                throw new IOException("The file could not be written completely.");
            }
        }
    }

    /** Writes any Saveable object; the file code does not care what kind it is. */
    private void writeSaveable(PrintWriter out, Saveable item) {
        out.println(item.toFileText());
    }

    private void requireParts(String[] parts, int count) throws InvalidTrackException {
        if (parts.length != count) {
            throw new InvalidTrackException("Expected " + count + " values but found " + parts.length + ".");
        }
    }

    private int parseInt(String text) throws InvalidTrackException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidTrackException("\"" + text + "\" is not a whole number.");
        }
    }

    private Track parseTrack(String[] parts) throws InvalidTrackException {
        requireParts(parts, 10);
        String id = parts[2];
        String title = parts[3];
        String artist = parts[4];
        int bpm = parseInt(parts[5]);
        String key = parts[6];
        int energy = parseInt(parts[7]);
        int length = parseInt(parts[8]);
        String extra = parts[9];
        switch (parts[1]) {
            case "ORIGINAL":
                return new OriginalTrack(id, title, artist, bpm, key, energy, length);
            case "REMIX":
                return new Remix(id, title, artist, bpm, key, energy, length, extra);
            case "MASHUP":
                return new Mashup(id, title, artist, bpm, key, energy, length, extra);
            default:
                throw new InvalidTrackException("Unknown track type \"" + parts[1] + "\".");
        }
    }
}
