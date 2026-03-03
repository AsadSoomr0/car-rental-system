package crd.car.rental.assessment;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public final class Reservation {
    private final String id;
    private final CarType carType;
    private final LocalDateTime start;
    private final LocalDateTime end;

    public Reservation(CarType carType, LocalDateTime start, LocalDateTime end) {
        this(UUID.randomUUID().toString(), carType, start, end);
    }

    public Reservation(String id, CarType carType, LocalDateTime start, LocalDateTime end) {
        this.id = Objects.requireNonNull(id, "id");
        this.carType = Objects.requireNonNull(carType, "carType");
        this.start = Objects.requireNonNull(start, "start");
        this.end = Objects.requireNonNull(end, "end");

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("end must be after start");

        }
    }

    public String getId() { return id; }
    public CarType getCarType() { return carType; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return end; }

    /** Overlap rule for [) intervals */
    public boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
        return start.isBefore(otherEnd) && end.isAfter(otherStart);
    }
    
}
