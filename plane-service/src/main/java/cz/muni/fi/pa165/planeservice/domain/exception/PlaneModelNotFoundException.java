package cz.muni.fi.pa165.planeservice.domain.exception;

public class PlaneModelNotFoundException extends RuntimeException {
    public PlaneModelNotFoundException(int id) {
        super("Plane model with id " + id + " does not exist");
    }
}
