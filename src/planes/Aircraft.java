package planes;

import destinations.Destination;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import passengers.Passenger;

public abstract class Aircraft implements Reservable {
    private final String model;
    private final Destination origin;
    private final Destination destination;
    private final int totalSeats;
    private int bookedSeats;
    private final List<Passenger> manifest = new ArrayList<>();

    protected Aircraft(String model, Destination origin, Destination destination, int totalSeats) {
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Aircraft model cannot be blank.");
        }
        if (origin == null || destination == null) {
            throw new IllegalArgumentException("Origin and destination are required.");
        }
        if (totalSeats <= 0) {
            throw new IllegalArgumentException("Total seats must be positive.");
        }
        this.model = model.trim();
        this.origin = origin;
        this.destination = destination;
        this.totalSeats = totalSeats;
    }

    public String getModel() {
        return model;
    }

    @Override
    public Destination getOrigin() {
        return origin;
    }

    @Override
    public Destination getDestination() {
        return destination;
    }

    @Override
    public int getTotalSeats() {
        return totalSeats;
    }

    @Override
    public synchronized int getAvailableSeats() {
        return totalSeats - bookedSeats;
    }

    public synchronized List<Passenger> getManifest() {
        return Collections.unmodifiableList(new ArrayList<>(manifest));
    }

    @Override
    public synchronized boolean reserveSeat(Passenger passenger) throws BookingException {
        if (passenger == null) {
            throw new BookingException("Passenger cannot be null.");
        }
        if (bookedSeats >= totalSeats) {
            throw new BookingException("No seats available on " + model + ".");
        }
        bookedSeats++;
        manifest.add(passenger);
        passenger.addBookedFlight(toString());
        System.out.println("Reserved seat #" + bookedSeats + " on " + model
                + " for " + passenger.getName()
                + " [Thread: " + Thread.currentThread().getName() + "]");
        return true;
    }

    protected abstract String categoryLabel();

    @Override
    public String toString() {
        return categoryLabel() + " " + model
                + " (" + origin.getCode() + " -> " + destination.getCode() + ")"
                + ", Available seats: " + getAvailableSeats() + "/" + totalSeats;
    }
}
