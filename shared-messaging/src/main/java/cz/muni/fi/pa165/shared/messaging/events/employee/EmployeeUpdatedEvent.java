package cz.muni.fi.pa165.shared.messaging.events.employee;

import cz.muni.fi.pa165.shared.enums.employee.Role;
import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

import java.util.UUID;

public record EmployeeUpdatedEvent(UUID eventId, int id, String firstName, String lastName, Role role)
        implements DomainEvent {
}
