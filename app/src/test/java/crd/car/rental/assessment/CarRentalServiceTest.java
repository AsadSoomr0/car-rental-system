package crd.car.rental.assessment;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CarRentalServiceTest {

    private CarRentalService serviceWithInventory(int sedans, int suvs, int vans) {
        Map<CarType, Integer> inv = new EnumMap<>(CarType.class);
        inv.put(CarType.SEDAN, sedans);
        inv.put(CarType.SUV, suvs);
        inv.put(CarType.VAN, vans);
        return new CarRentalService(inv);
    }

    @Test
    void reservesWhenAvailable() {
        CarRentalService svc = serviceWithInventory(2, 0, 0);
        LocalDateTime start = LocalDateTime.of(2026, 3, 1, 10, 0);

        Reservation r = svc.reserve(CarType.SEDAN, start, 3);

        assertNotNull(r.getId());
        assertEquals(CarType.SEDAN, r.getCarType());
        assertEquals(start.plusDays(3), r.getEnd());
        assertEquals(1, svc.getReservations(CarType.SEDAN).size());
    }

    @Test
    void preventsOverbookingForOverlappingReservations() {
        CarRentalService svc = serviceWithInventory(1, 0, 0);
        LocalDateTime start = LocalDateTime.of(2026, 3, 1, 10, 0);

        svc.reserve(CarType.SEDAN, start, 2); // [Mar1 10:00, Mar3 10:00)

        // Overlaps because it starts before the first ends
        assertThrows(NoAvailabilityException.class,
                () -> svc.reserve(CarType.SEDAN, start.plusDays(1), 1));
    }

    @Test
    void allowsBackToBackReservationsBecauseEndIsExclusive() {
        CarRentalService svc = serviceWithInventory(1, 0, 0);
        LocalDateTime start = LocalDateTime.of(2026, 3, 1, 10, 0);

        svc.reserve(CarType.SEDAN, start, 2); // ends Mar3 10:00
        // starts exactly at end -> should NOT overlap
        assertDoesNotThrow(() -> svc.reserve(CarType.SEDAN, start.plusDays(2), 1));
    }

    @Test
    void tracksAvailabilityCounts() {
        CarRentalService svc = serviceWithInventory(2, 0, 0);
        LocalDateTime start = LocalDateTime.of(2026, 3, 1, 10, 0);

        assertEquals(2, svc.getAvailableCount(CarType.SEDAN, start, 1));

        svc.reserve(CarType.SEDAN, start, 3);
        assertEquals(1, svc.getAvailableCount(CarType.SEDAN, start, 1));

        svc.reserve(CarType.SEDAN, start.plusHours(1), 1); // overlaps with first
        assertEquals(0, svc.getAvailableCount(CarType.SEDAN, start.plusHours(2), 1));
    }

    @Test
    void differentCarTypesHaveIndependentInventories() {
        CarRentalService svc = serviceWithInventory(1, 1, 0);
        LocalDateTime start = LocalDateTime.of(2026, 3, 1, 10, 0);

        svc.reserve(CarType.SEDAN, start, 2);
        assertDoesNotThrow(() -> svc.reserve(CarType.SUV, start, 2));
    }

    @Test
    void validatesInputs() {
        CarRentalService svc = serviceWithInventory(1, 0, 0);
        LocalDateTime start = LocalDateTime.of(2026, 3, 1, 10, 0);

        assertThrows(IllegalArgumentException.class, () -> svc.reserve(CarType.SEDAN, start, 0));
        assertThrows(NullPointerException.class, () -> svc.reserve(null, start, 1));
        assertThrows(NullPointerException.class, () -> svc.reserve(CarType.SEDAN, null, 1));
    }
}