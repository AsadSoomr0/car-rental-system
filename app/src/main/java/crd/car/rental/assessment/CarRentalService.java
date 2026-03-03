package crd.car.rental.assessment;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CarRentalService {
    
    private final Map<CarType, Integer> inventoryByType;
    private final Map<CarType, List<Reservation>> reservationsByType = new ConcurrentHashMap<>();

    public CarRentalService(Map<CarType, Integer> inventoryByType) {
        Objects.requireNonNull(inventoryByType, "inventoryByType");

        EnumMap<CarType, Integer> copy = new EnumMap<>(CarType.class);
        for (CarType t : CarType.values()) {
            Integer count = inventoryByType.getOrDefault(t, 0);
            if (count < 0) throw new IllegalArgumentException("Inventory cannot be negative");
            copy.put(t, count);
            reservationsByType.put(t, Collections.synchronizedList(new ArrayList<>()));
        }
        this.inventoryByType = Collections.unmodifiableMap(copy);
    }

    /** 
     * Reserve ONE car of given type starting at startDateTime for numberOfDays.
     * End is computed as start + numberOfDays
     */
    public Reservation reserve(CarType type, LocalDateTime startDateTime, int numberOfDays) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(startDateTime, "startDateTime");
        if (numberOfDays <= 0) throw new IllegalArgumentException("numberOfDays must be >= 1");

        LocalDateTime end = startDateTime.plusDays(numberOfDays);

        List<Reservation> list = reservationsByType.get(type);
        synchronized (list) {
            int available = getAvailableCountInternal(type, startDateTime, end, list);
            if (available <= 0) {
                throw new NoAvailabilityException("No " + type + " available for requested time window");
            }
            Reservation r = new Reservation (type, startDateTime, end);
            list.add(r);
            return r;
        }
    }

    public int getAvailableCount(CarType type, LocalDateTime startDateTime, int numberOfDays) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(startDateTime, "startDateTime");
        if (numberOfDays <= 0) throw new IllegalArgumentException("numberOfDays must be >= 1");

        LocalDateTime end = startDateTime.plusDays(numberOfDays);
        List<Reservation> list = reservationsByType.get(type);
        synchronized (list) {
            return getAvailableCountInternal(type, startDateTime, end, list);
        }
    }

    public List<Reservation> getReservations(CarType type) {
        List<Reservation> list = reservationsByType.get(type);
        synchronized (list) {
            return List.copyOf(list);
        }
    }

    private int getAvailableCountInternal(
            CarType type,
            LocalDateTime start,
            LocalDateTime end,
            List<Reservation> list
    ) {
        int total = inventoryByType.getOrDefault(type, 0);
        int overlapping = 0;
        for (Reservation r : list) {
            if (r.overlaps(start, end)) overlapping++;
        }
        return total - overlapping;
    }

}
