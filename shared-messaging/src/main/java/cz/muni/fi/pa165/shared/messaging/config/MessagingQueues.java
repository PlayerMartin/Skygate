package cz.muni.fi.pa165.shared.messaging.config;

public final class MessagingQueues {
    public static final String AIRPORT_CREATED_EVENT_QUEUE = "airport.created.event";
    public static final String AIRPORT_UPDATED_EVENT_QUEUE = "airport.updated.event";

    public static final String PLANE_CREATED_EVENT_QUEUE = "plane.created.event";
    public static final String PLANE_UPDATED_EVENT_QUEUE = "plane.updated.event";

    public static final String EMPLOYEE_CREATED_EVENT_QUEUE = "employee.created.event";
    public static final String EMPLOYEE_UPDATED_EVENT_QUEUE = "employee.updated.event";

    public static final String FLIGHT_CREATED_EVENT_QUEUE = "flight.created.event";
    public static final String FLIGHT_UPDATED_FOR_AIRPORT_EVENT_QUEUE = "flight.updated.airport.event";
    public static final String FLIGHT_UPDATED_FOR_PLANE_EVENT_QUEUE = "flight.updated.plane.event";

    private MessagingQueues() {
    }
}