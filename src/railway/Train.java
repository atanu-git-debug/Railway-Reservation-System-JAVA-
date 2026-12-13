package railway;

import java.io.Serializable;

public class Train implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String trainNumber;
    private final String trainName;
    private final String source;
    private final String destination;
    private final String departure;
    private final String arrival;
    private final double fare;
    private final int capacity;
    private int confirmedCount;
    private int waitingCount;

    public Train(String trainNumber, String trainName, String source, String destination,
                 String departure, String arrival, double fare, int capacity) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.departure = departure;
        this.arrival = arrival;
        this.fare = fare;
        this.capacity = capacity;
    }

    public String getTrainNumber() { return trainNumber; }
    public String getTrainName() { return trainName; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getDeparture() { return departure; }
    public String getArrival() { return arrival; }
    public double getFare() { return fare; }
    public int getCapacity() { return capacity; }
    public int getConfirmedCount() { return confirmedCount; }
    public int getWaitingCount() { return waitingCount; }
    public int getAvailableSeats() { return capacity - confirmedCount; }

    public void addConfirmed() {
        if (confirmedCount >= capacity) throw new IllegalStateException("No confirmed seats available.");
        confirmedCount++;
    }

    public void removeConfirmed() {
        if (confirmedCount > 0) confirmedCount--;
    }

    public void addWaiting() { waitingCount++; }
    public void removeWaiting() { if (waitingCount > 0) waitingCount--; }

    @Override
    public String toString() {
        return String.format("%-8s %-22s %-15s -> %-15s %-8s %-8s Rs.%-8.2f Seats: %d Waiting: %d",
                trainNumber, trainName, source, destination, departure, arrival,
                fare, getAvailableSeats(), waitingCount);
    }
}
