
package Main;

import auth.AudioPlayer;
import auth.AuthService;
import auth.UserAccount;
import destinations.Destination;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import passengers.BookingService;
import passengers.Passenger;
import planes.Aircraft;
import planes.WideBodyPlane;

public class Main {
    private static final String HIDDEN_AUDIO_USER = "BigBoss";
    private static final String SECRET_MP3_PATH = "Here's to you (feat. Joan Baez).mp3";
    private static final Path SUMMARY_PATH = Path.of("booking_summary.txt");

    private enum FlightState {
        IN_AIR("In the air"),
        GROUNDED("Grounded");

        private final String label;

        FlightState(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static void main(String[] args) {
        AuthService authService = new AuthService(Path.of("users.db"));
        authService.createAccount("demo", "pass1234");

        Destination paris = new Destination("CDG", "Paris", "France");
        Destination berlin = new Destination("BER", "Berlin", "Germany");
        Destination dubai = new Destination("DXB", "Dubai", "UAE");
        Destination dhaka = new Destination("DAC", "Dhaka", "Bangladesh");
        Destination hongKong = new Destination("HKG", "Hong Kong", "Hong Kong");

        List<Destination> destinations = List.of(paris, berlin, dubai, dhaka, hongKong);

        Aircraft airbusA350 = new WideBodyPlane("Airbus A350-900", dubai, hongKong, 312);
        Aircraft dubaiBerlin = new WideBodyPlane("Boeing 787-9", dubai, berlin, 275);
        Aircraft parisDhaka = new WideBodyPlane("Airbus A350-1000", paris, dhaka, 340);

        List<Aircraft> flights = new ArrayList<>(List.of(airbusA350, dubaiBerlin, parisDhaka));

        Map<Aircraft, FlightState> flightStates = new HashMap<>();
        flightStates.put(airbusA350, FlightState.IN_AIR);
        flightStates.put(dubaiBerlin, FlightState.GROUNDED);
        flightStates.put(parisDhaka, FlightState.IN_AIR);

        BookingService bookingService = new BookingService();

        Scanner scanner = new Scanner(System.in);
        UserAccount loggedInUser = promptLogin(scanner, authService);
        if (loggedInUser == null) {
            System.out.println("Goodbye.");
            return;
        }

        if (HIDDEN_AUDIO_USER.equalsIgnoreCase(loggedInUser.getUsername())) {
            System.out.println("We live and die by your order, Boss!");
            AudioPlayer.playMp3(SECRET_MP3_PATH);
            return;
        }

        runPortalMenu(scanner, destinations, flights, flightStates, airbusA350, bookingService);
    }

    private static void runPortalMenu(
            Scanner scanner,
            List<Destination> destinations,
            List<Aircraft> flights,
            Map<Aircraft, FlightState> flightStates,
            Aircraft demoAircraft,
            BookingService bookingService
    ) {
        while (true) {
            System.out.println("\n=== TRAVEL PORTAL MENU ===");
            System.out.println("1. Book flights");
            System.out.println("2. Check routes");
            System.out.println("3. Flight status");
            System.out.println("4. Run demo booking & export summary");
            System.out.println("5. Read saved booking summary");
            System.out.println("6. Exit");
            System.out.print("Choose: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> bookFlightInteractive(scanner, destinations, flights, flightStates, bookingService);
                case "2" -> checkRoutes(flights);
                case "3" -> printFlightStatus(flights, flightStates);
                case "4" -> runDemoAndExport(destinations, flights, demoAircraft, bookingService);
                case "5" -> readSavedSummary();
                case "6" -> {
                    System.out.println("Goodbye.");
                    return;
                }
                default -> System.out.println("Enter 1, 2, 3, 4, 5, or 6.");
            }
        }
    }

    private static void bookFlightInteractive(
            Scanner scanner,
            List<Destination> destinations,
            List<Aircraft> flights,
            Map<Aircraft, FlightState> flightStates,
            BookingService bookingService
    ) {
        System.out.println("\n--- Available Destinations ---");
        for (int i = 0; i < destinations.size(); i++) {
            System.out.println((i + 1) + ". " + destinations.get(i));
        }

        Destination from = pickDestination(scanner, destinations, "FROM");
        Destination to = pickDestination(scanner, destinations, "TO");
        if (from == null || to == null) return;
        if (from.equals(to)) {
            System.out.println("Origin and destination cannot be the same.");
            return;
        }

        List<Aircraft> matchingFlights = new ArrayList<>();
        for (Aircraft flight : flights) {
            if (flight.getOrigin().equals(from) && flight.getDestination().equals(to)) {
                matchingFlights.add(flight);
            }
        }
        if (matchingFlights.isEmpty()) {
            for (Aircraft flight : flights) {
                if (flight.getOrigin().equals(from) || flight.getDestination().equals(to)) {
                    matchingFlights.add(flight);
                }
            }
        }
        if (matchingFlights.isEmpty()) {
            matchingFlights.addAll(flights);
        }

        System.out.println("\nSelect a flight for " + from + " -> " + to + ":");
        for (int i = 0; i < matchingFlights.size(); i++) {
            Aircraft f = matchingFlights.get(i);
            System.out.println((i + 1) + ". " + f + " [" + flightStates.getOrDefault(f, FlightState.GROUNDED) + "]");
        }
        System.out.print("Flight number: ");
        int flightIdx = parseIndex(scanner.nextLine(), matchingFlights.size());
        if (flightIdx < 0) {
            System.out.println("Invalid flight selection.");
            return;
        }

        System.out.print("Passenger full name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Passenger ID (e.g. P2004): ");
        String passengerId = scanner.nextLine().trim();
        if (name.isEmpty() || passengerId.isEmpty()) {
            System.out.println("Passenger name and ID are required.");
            return;
        }

        Passenger passenger = new Passenger(name, passengerId);
        BookingService.BookingResult result = bookingService.bookSingle(passenger, matchingFlights.get(flightIdx));
        System.out.println(result.message());
    }

    private static Destination pickDestination(Scanner scanner, List<Destination> destinations, String label) {
        System.out.print("Select " + label + " destination (1-" + destinations.size() + "): ");
        int idx = parseIndex(scanner.nextLine(), destinations.size());
        if (idx < 0) {
            System.out.println("Invalid " + label + " selection.");
            return null;
        }
        return destinations.get(idx);
    }

    private static int parseIndex(String raw, int size) {
        try {
            int n = Integer.parseInt(raw.trim());
            return (n >= 1 && n <= size) ? n - 1 : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void checkRoutes(List<Aircraft> flights) {
        System.out.println("\n--- Ongoing Routes Between Destinations ---");
        for (int i = 0; i < flights.size(); i++) {
            Aircraft f = flights.get(i);
            System.out.println((i + 1) + ". " + f.getOrigin() + " -> " + f.getDestination()
                    + " | Plane: " + f.getModel()
                    + " | Seats: " + f.getAvailableSeats() + "/" + f.getTotalSeats());
        }
    }

    private static void printFlightStatus(List<Aircraft> flights, Map<Aircraft, FlightState> flightStates) {
        System.out.println("\n--- Flight Status (Air / Grounded) ---");
        for (Aircraft flight : flights) {
            FlightState state = flightStates.getOrDefault(flight, FlightState.GROUNDED);
            System.out.println(flight + " | Status: " + state);
        }
    }

    private static void runDemoAndExport(
            List<Destination> destinations,
            List<Aircraft> flights,
            Aircraft airbusA350,
            BookingService bookingService
    ) {
        List<Passenger> batch = List.of(
                new Passenger("Kabir", "P2001"),
                new Passenger("Mercy", "P2002"),
                new Passenger("Raf", "P2003")
        );

        for (BookingService.BookingResult r : bookingService.bookBatch(batch, airbusA350)) {
            System.out.println(r.message());
        }

        System.out.println("\n--- Available Destinations ---");
        for (Destination d : destinations) {
            System.out.println(d);
        }

        System.out.println("\n--- Flight Status ---");
        for (Aircraft f : flights) {
            System.out.println(f);
        }

        try {
            SummaryIO.writeSummary(SUMMARY_PATH, flights);
            System.out.println("\nSaved " + SUMMARY_PATH);
        } catch (IOException e) {
            System.out.println("Error writing summary file: " + e.getMessage());
        }
    }

    private static void readSavedSummary() {
        System.out.println("\n--- Saved Booking Summary ---");
        try {
            List<String> lines = SummaryIO.readSummary(SUMMARY_PATH);
            if (lines.isEmpty()) {
                System.out.println("No summary file found yet.");
                return;
            }
            lines.forEach(System.out::println);
        } catch (IOException e) {
            System.out.println("Error reading summary file: " + e.getMessage());
        }
    }

    private static UserAccount promptLogin(Scanner scanner, AuthService authService) {
        while (true) {
            System.out.println("=== TRAVEL PORTAL ===");
            System.out.println("1. Create new username");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    System.out.print("Create new username: ");
                    String username = scanner.nextLine();
                    System.out.print("Password (min 4 chars): ");
                    String password = scanner.nextLine();
                    try {
                        if (authService.createAccount(username, password)) {
                            System.out.println("Account created. Please log in.\n");
                        } else {
                            System.out.println("Username already exists.\n");
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid input: " + e.getMessage() + "\n");
                    }
                }
                case "2" -> {
                    System.out.print("Username: ");
                    String username = scanner.nextLine();
                    System.out.print("Password: ");
                    String password = scanner.nextLine();
                    Optional<UserAccount> user = authService.login(username, password);
                    if (user.isPresent()) {
                        System.out.println("\nLogged in as " + user.get().getUsername() + ".\n");
                        return user.get();
                    }
                    System.out.println("Invalid username or password.\n");
                }
                case "3" -> {
                    return null;
                }
                default -> System.out.println("Enter 1, 2, or 3.\n");
            }
        }
    }
}
