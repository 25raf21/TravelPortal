package passengers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import planes.Aircraft;
import planes.BookingException;

public class BookingService {
    private final Object bookingLock = new Object();

    public record BookingResult(String passengerId, boolean success, String message) {}

    public List<BookingResult> bookBatch(List<Passenger> passengers, Aircraft flight) {
        List<BookingResult> results = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(Math.min(Math.max(passengers.size(), 1), 4))) {
            List<Callable<BookingResult>> tasks = new ArrayList<>();
            for (Passenger p : passengers) {
                tasks.add(() -> bookSingle(p, flight));
            }
            for (Future<BookingResult> future : pool.invokeAll(tasks)) {
                try {
                    results.add(future.get());
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    results.add(new BookingResult("UNKNOWN", false,
                            cause != null ? cause.getMessage() : e.getMessage()));
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            results.add(new BookingResult("BATCH", false, "Booking interrupted: " + e.getMessage()));
        }
        return results;
    }

    public BookingResult bookSingle(Passenger passenger, Aircraft flight) {
        synchronized (bookingLock) {
            try {
                boolean reserved = flight.reserveSeat(passenger);
                if (!reserved) {
                    return new BookingResult(passenger.getId(), false, "No seats left on " + flight);
                }
                return new BookingResult(passenger.getId(), true,
                        "Booked " + passenger.getName() + " on " + flight);
            } catch (BookingException e) {
                return new BookingResult(passenger.getId(), false, e.getMessage());
            }
        }
    }
}
