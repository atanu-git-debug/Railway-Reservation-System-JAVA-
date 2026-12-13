package railway;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class RailwaySystem {
    private final Map<String, Passenger> passengers = new LinkedHashMap<>();
    private final Map<String, Train> trains = new LinkedHashMap<>();
    private final Map<String, Ticket> tickets = new LinkedHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public RailwaySystem() {
        Map<String, Object> saved = DataStore.load();
        if (saved != null) {
            try {
                passengers.putAll((Map<String, Passenger>) saved.get("passengers"));
                trains.putAll((Map<String, Train>) saved.get("trains"));
                tickets.putAll((Map<String, Ticket>) saved.get("tickets"));
            } catch (RuntimeException e) {
                passengers.clear(); trains.clear(); tickets.clear();
                seedTrains();
            }
        } else {
            seedTrains();
        }
    }

    private void seedTrains() {
        addTrain(new Train("12001", "Kolkata Rajdhani", "Kolkata", "Delhi", "16:50", "10:00", 1850, 3));
        addTrain(new Train("12841", "Coromandel Express", "Shalimar", "Chennai", "15:20", "20:30", 1450, 3));
        addTrain(new Train("12810", "Howrah Mail", "Howrah", "Mumbai", "20:15", "05:10", 1250, 3));
        addTrain(new Train("12301", "Howrah Rajdhani", "Howrah", "Delhi", "16:50", "10:00", 1900, 3));
        addTrain(new Train("12860", "Gitanjali Express", "Howrah", "Mumbai", "13:50", "21:20", 1180, 3));
    }

    private void addTrain(Train train) { trains.put(train.getTrainNumber(), train); }

    public synchronized void save() {
        Map<String, Object> data = new HashMap<>();
        data.put("passengers", new LinkedHashMap<>(passengers));
        data.put("trains", new LinkedHashMap<>(trains));
        data.put("tickets", new LinkedHashMap<>(tickets));
        DataStore.save(data);
    }

    public synchronized String register(String name, String email, String password) {
        name = name == null ? "" : name.trim();
        email = email == null ? "" : email.trim().toLowerCase();
        if (name.isEmpty() || email.isEmpty() || password == null || password.length() < 6)
            return "Enter a name, email and password of at least 6 characters.";
        if (passengers.containsKey(email)) return "An account with this email already exists.";
        String salt = generateSalt();
        passengers.put(email, new Passenger(name, email, salt, hash(password, salt)));
        save();
        return "Registration successful. You can now log in.";
    }

    public synchronized Passenger login(String email, String password) {
        if (email == null || password == null) return null;
        Passenger p = passengers.get(email.trim().toLowerCase());
        if (p == null) return null;
        return hash(password, p.getPasswordSalt()).equals(p.getPasswordHash()) ? p : null;
    }

    public synchronized List<Train> searchTrains(String source, String destination) {
        List<Train> result = new ArrayList<>();
        for (Train t : trains.values()) {
            boolean sourceMatch = source == null || source.isBlank() || t.getSource().equalsIgnoreCase(source.trim());
            boolean destinationMatch = destination == null || destination.isBlank()
                    || t.getDestination().equalsIgnoreCase(destination.trim());
            if (sourceMatch && destinationMatch) result.add(t);
        }
        return result;
    }

    public synchronized Collection<Train> getAllTrains() {
        return new ArrayList<>(trains.values());
    }

    public synchronized BookingResult book(Passenger passenger, String trainNumber, String date) {
        Train train = trains.get(trainNumber);
        if (train == null) return new BookingResult(false, "Train not found.", null);
        try {
            LocalDate parsed = LocalDate.parse(date);
            if (parsed.isBefore(LocalDate.now())) return new BookingResult(false, "Journey date cannot be in the past.", null);
        } catch (DateTimeParseException e) {
            return new BookingResult(false, "Use date format YYYY-MM-DD.", null);
        }

        Ticket ticket;
        if (train.getAvailableSeats() > 0) {
            int seat = train.getCapacity() - train.getAvailableSeats() + 1;
            train.addConfirmed();
            ticket = new Ticket(passenger.getId(), passenger.getName(), train, date, TicketStatus.CONFIRMED, seat);
        } else if (train.getWaitingCount() < 5) {
            train.addWaiting();
            ticket = new Ticket(passenger.getId(), passenger.getName(), train, date, TicketStatus.WAITING, null);
        } else {
            return new BookingResult(false, "Train and waiting list are both full.", null);
        }
        tickets.put(ticket.getPnr(), ticket);
        save();
        return new BookingResult(true, "Booking created successfully.", ticket);
    }

    public synchronized BookingResult cancel(Passenger passenger, String pnr) {
        Ticket ticket = tickets.get(pnr == null ? "" : pnr.trim().toUpperCase());
        if (ticket == null || !ticket.getPassengerId().equals(passenger.getId()))
            return new BookingResult(false, "Ticket not found in your account.", null);
        if (ticket.getStatus() == TicketStatus.CANCELLED)
            return new BookingResult(false, "This ticket is already cancelled.", ticket);

        Train train = trains.get(ticket.getTrainNumber());
        if (ticket.getStatus() == TicketStatus.CONFIRMED) {
            train.removeConfirmed();
            promoteWaiting(train, ticket.getJourneyDate());
        } else if (ticket.getStatus() == TicketStatus.WAITING) {
            train.removeWaiting();
        }
        ticket.setStatus(TicketStatus.CANCELLED);
        save();
        return new BookingResult(true, "Ticket cancelled successfully.", ticket);
    }

    private void promoteWaiting(Train train, String journeyDate) {
        Ticket next = null;
        for (Ticket candidate : tickets.values()) {
            if (candidate.getTrainNumber().equals(train.getTrainNumber())
                    && candidate.getJourneyDate().equals(journeyDate)
                    && candidate.getStatus() == TicketStatus.WAITING) {
                next = candidate;
                break;
            }
        }
        if (next != null) {
            train.removeWaiting();
            train.addConfirmed();
            next.setStatus(TicketStatus.CONFIRMED);
            next.setSeatNumber(train.getCapacity() - train.getAvailableSeats());
        }
    }

    public synchronized List<Ticket> getBookings(Passenger passenger) {
        List<Ticket> result = new ArrayList<>();
        for (Ticket ticket : tickets.values())
            if (ticket.getPassengerId().equals(passenger.getId())) result.add(ticket);
        result.sort(Comparator.comparing(Ticket::getBookedAt).reversed());
        return result;
    }

    private String generateSalt() {
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 is unavailable.", e);
        }
    }
}
