package crd.car.rental.assessment;

public class NoAvailabilityException  extends RuntimeException {
    public NoAvailabilityException(String message) {
        super(message);
    }
    
}
