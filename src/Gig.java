/**
 * One gig: where and when it is, and the set list planned for it.
 *
 * HAS-A relationship: Gig HAS-A SetList (aggregation).
 *
 * Responsibility: know the venue and date and own the set list for the gig.
 */
public class Gig {

    private String venue;
    private String date;
    /** HAS-A: the gig HAS-A set list. */
    private final SetList setList = new SetList();

    /**
     * Creates a gig.
     *
     * @param venue name of the venue
     * @param date date of the gig as text
     */
    public Gig(String venue, String date) {
        this.venue = FileText.clean(venue);
        this.date = FileText.clean(date);
    }

    /** @return the venue name */
    public String getVenue() {
        return venue;
    }

    /** @param venue the new venue name */
    public void setVenue(String venue) {
        this.venue = FileText.clean(venue);
    }

    /** @return the date as text */
    public String getDate() {
        return date;
    }

    /** @param date the new date as text */
    public void setDate(String date) {
        this.date = FileText.clean(date);
    }

    /** @return the set list for this gig */
    public SetList getSetList() {
        return setList;
    }
}
