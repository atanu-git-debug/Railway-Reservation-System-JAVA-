package railway;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class Ticket implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String pnr;
    private final String passengerId;
    private final String passengerName;
    private final String trainNumber;
    private final String trainName;
    private final String journeyDate;
    private final double fare;
    private TicketStatus status;
    private Integer seatNumber;
    private final LocalDateTime bookedAt;

    public Ticket(String passengerId, String passengerName, Train train, String journeyDate,
                  TicketStatus status, Integer seatNumber) {
        this.pnr = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        this.passengerId = passengerId;
        this.passengerName = passengerName;
        this.trainNumber = train.getTrainNumber();
        this.trainName = train.getTrainName();
        this.journeyDate = journeyDate;
        this.fare = train.getFare();
        this.status = status;
        this.seatNumber = seatNumber;
        this.bookedAt = LocalDateTime.now();
    }

    public String getPnr() { return pnr; }
    public String getPassengerId() { return passengerId; }
    public String getPassengerName() { return passengerName; }
    public String getTrainNumber() { return trainNumber; }
    public String getTrainName() { return trainName; }
    public String getJourneyDate() { return journeyDate; }
    public double getFare() { return fare; }
    public TicketStatus getStatus() { return status; }
    public Integer getSeatNumber() { return seatNumber; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }
    public LocalDateTime getBookedAt() { return bookedAt; }

    @Override
    public String toString() {
        String seat = seatNumber == null ? "-" : seatNumber.toString();
        return String.format("PNR: %s | %s | Train: %s - %s | Date: %s | Seat: %s | Fare: Rs.%.2f | Status: %s",
                pnr, passengerName, trainNumber, trainName, journeyDate, seat, fare, status);
    }
}
