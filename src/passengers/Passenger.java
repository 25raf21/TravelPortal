package passengers;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Passenger {
    private final String name;
    private final String id;
    private final List<String> bookedFlights = new CopyOnWriteArrayList<>();

    public Passenger(String name, String id) {
        if (name == null || name.isBlank() || id == null || id.isBlank()) {
            throw new IllegalArgumentException("Passenger name and ID are required.");
        }
        this.name = name.trim();
        this.id = id.trim();
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public void addBookedFlight(String flightSummary) {
        bookedFlights.add(flightSummary);
    }

    public List<String> getBookedFlights() {
        return Collections.unmodifiableList(bookedFlights);
    }
}
