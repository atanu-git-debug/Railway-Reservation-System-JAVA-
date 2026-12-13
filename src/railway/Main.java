package railway;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final RailwaySystem SYSTEM = new RailwaySystem();

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("       RAILWAY RESERVATION SYSTEM");
        
        System.out.println("==============================================");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Register\n2. Login\n3. View all trains\n0. Exit");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> register();
                case 2 -> {
                    Passenger passenger = login();
                    if (passenger != null) passengerMenu(passenger);
                }
                case 3 -> printTrains(SYSTEM.getAllTrains());
                case 0 -> running = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }
        SYSTEM.save();
        System.out.println("Thank you for using Railway Reservation System.");
    }

    private static void register() {
        System.out.println("\n--- Passenger Registration ---");
        System.out.print("Full name: ");
        String name = SCANNER.nextLine();
        System.out.print("Email: ");
        String email = SCANNER.nextLine();
        System.out.print("Password (minimum 6 characters): ");
        String password = SCANNER.nextLine();
        System.out.println(SYSTEM.register(name, email, password));
    }

    private static Passenger login() {
        System.out.println("\n--- Passenger Login ---");
        System.out.print("Email: ");
        String email = SCANNER.nextLine();
        System.out.print("Password: ");
        String password = SCANNER.nextLine();
        Passenger passenger = SYSTEM.login(email, password);
        if (passenger == null) System.out.println("Invalid email or password.");
        else System.out.println("Welcome, " + passenger.getName() + "!");
        return passenger;
    }

    private static void passengerMenu(Passenger passenger) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- Passenger Menu ---");
            System.out.println("1. Search trains\n2. View all trains\n3. Book ticket\n4. Cancel ticket");
            System.out.println("5. My bookings\n6. Logout");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> searchTrains();
                case 2 -> printTrains(SYSTEM.getAllTrains());
                case 3 -> bookTicket(passenger);
                case 4 -> cancelTicket(passenger);
                case 5 -> viewBookings(passenger);
                case 6 -> loggedIn = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void searchTrains() {
        System.out.print("Source (leave blank for any): ");
        String source = SCANNER.nextLine();
        System.out.print("Destination (leave blank for any): ");
        String destination = SCANNER.nextLine();
        printTrains(SYSTEM.searchTrains(source, destination));
    }

    private static void bookTicket(Passenger passenger) {
        System.out.println("\n--- Book Ticket ---");
        printTrains(SYSTEM.getAllTrains());
        System.out.print("Enter train number: ");
        String trainNumber = SCANNER.nextLine().trim();
        System.out.print("Journey date (YYYY-MM-DD): ");
        String date = SCANNER.nextLine().trim();
        BookingResult result = SYSTEM.book(passenger, trainNumber, date);
        System.out.println(result.getMessage());
        if (result.getTicket() != null) System.out.println(result.getTicket());
    }

    private static void cancelTicket(Passenger passenger) {
        System.out.print("Enter PNR to cancel: ");
        String pnr = SCANNER.nextLine();
        BookingResult result = SYSTEM.cancel(passenger, pnr);
        System.out.println(result.getMessage());
        if (result.getTicket() != null) System.out.println(result.getTicket());
    }

    private static void viewBookings(Passenger passenger) {
        List<Ticket> bookings = SYSTEM.getBookings(passenger);
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        System.out.println("\n--- Your Bookings ---");
        for (Ticket ticket : bookings) System.out.println(ticket);
    }

    private static void printTrains(Iterable<Train> trains) {
        boolean found = false;
        System.out.println("\nTrain No  Train Name             Source          Destination     Departure Arrival  Fare       Availability");
        System.out.println("-------------------------------------------------------------------------------------------------------");
        for (Train train : trains) {
            System.out.println(train);
            found = true;
        }
        if (!found) System.out.println("No matching trains found.");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine();
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
