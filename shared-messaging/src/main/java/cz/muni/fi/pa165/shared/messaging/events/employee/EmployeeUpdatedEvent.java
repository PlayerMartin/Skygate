package cz.muni.fi.pa165.shared.messaging.events.employee;

import cz.muni.fi.pa165.shared.enums.employee.Role;
import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

public record EmployeeUpdatedEvent(int id, String firstName, String lastName, Role role) implements DomainEvent {
// TODO
}
