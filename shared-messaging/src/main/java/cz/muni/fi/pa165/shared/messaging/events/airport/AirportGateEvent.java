package cz.muni.fi.pa165.shared.messaging.events.airport;

public record AirportGateEvent(
        int id,
        String gateCode
) {
}
