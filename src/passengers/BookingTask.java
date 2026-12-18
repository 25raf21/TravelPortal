package passengers;

import planes.Aircraft;
import planes.BookingException;

public class BookingTask implements Runnable {
    private final Passenger passenger;
    private final Aircraft aircraft;

    public BookingTask(Passenger passenger, Aircraft aircraft) {
        this.passenger = passenger;
        this.aircraft = aircraft;
    }

    @Override
    public void run() {
        try {
            aircraft.reserveSeat(passenger);
        } catch (BookingException e) {
            System.out.println("Booking failed for " + passenger.getName() + ": " + e.getMessage());
        }
    }
}
