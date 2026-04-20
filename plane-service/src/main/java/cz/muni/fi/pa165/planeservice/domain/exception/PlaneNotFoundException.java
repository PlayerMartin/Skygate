package cz.muni.fi.pa165.planeservice.domain.exception;

public class PlaneNotFoundException extends RuntimeException {
    public PlaneNotFoundException(int id) {
        super("Plane with id " + id + " does not exist");
    }
}
