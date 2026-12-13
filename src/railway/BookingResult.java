package railway;

public class BookingResult {
    private final boolean success;
    private final String message;
    private final Ticket ticket;

    public BookingResult(boolean success, String message, Ticket ticket) {
        this.success = success;
        this.message = message;
        this.ticket = ticket;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Ticket getTicket() { return ticket; }
}
