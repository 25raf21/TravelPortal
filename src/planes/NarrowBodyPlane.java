package planes;

import destinations.Destination;

public class NarrowBodyPlane extends Aircraft {
    public NarrowBodyPlane(String model, Destination origin, Destination destination, int totalSeats) {
        super(model, origin, destination, totalSeats);
    }

    @Override
    protected String categoryLabel() {
        return "NarrowBody";
    }
}
