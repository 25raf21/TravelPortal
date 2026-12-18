package planes;

import destinations.Destination;
import passengers.Passenger;

public interface Reservable {
    boolean reserveSeat(Passenger passenger) throws BookingException;
    int getAvailableSeats();
    int getTotalSeats();
    Destination getOrigin();
    Destination getDestination();
}
