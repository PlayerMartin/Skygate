package cz.muni.fi.pa165.flightservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import cz.muni.fi.pa165.flightservice.application.messaging.FlightEventPublisher;
import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Gate;
import cz.muni.fi.pa165.flightservice.domain.repository.AircraftRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.FlightRepository;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.flightservice.infrastructure.resource.ResourceUnavailabilityJpaRepository;
import cz.muni.fi.pa165.flightservice.presentation.rest.requests.CreateFlightRequest;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = {
        "spring.jms.listener.auto-startup=false"
})
@AutoConfigureMockMvc
@AutoConfigureJsonTesters
class FlightIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private AirportRepository airportRepository;
    @Autowired
    private AircraftRepository aircraftRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private FlightRepository flightRepository;
    @Autowired
    private ResourceUnavailabilityJpaRepository resourceUnavailabilityJpaRepository;

    @MockitoBean
    private FlightEventPublisher eventPublisher;
    private Airport origin;
    private Airport destination;
    private Aircraft aircraft;
    private Employee captain;
    private Employee coPilot;
    private Employee crew;

    @BeforeEach
    void setup() {
        resourceUnavailabilityJpaRepository.deleteAll();
        flightRepository.get(new SearchFilter())
                .forEach(f -> flightRepository.delete(f.getId()));
        employeeRepository.get()
                .forEach(e -> employeeRepository.delete(e.getId()));
        airportRepository.get()
                .forEach(a -> airportRepository.delete(a.getId()));
        aircraftRepository.get()
                .forEach(a -> aircraftRepository.delete(a.getId()));

        origin = airportRepository.create(
                new Airport(0, 1, 0, 0)
        ).orElseThrow();
        origin.addGate(new Gate(Objects.hash(1, "A1"), "A1", origin));
        origin.addGate(new Gate(Objects.hash(1, "B2"), "B2", origin));
        origin.addGate(new Gate(Objects.hash(1, "B12"), "B12", origin));
        airportRepository.update(origin);

        destination = airportRepository.create(
                new Airport(0, 2, 1000, 0)
        ).orElseThrow();
        destination.addGate(new Gate(Objects.hash(2, "A1"), "A1", destination));
        destination.addGate(new Gate(Objects.hash(2, "B2"), "B2", destination));
        airportRepository.update(destination);

        aircraft = aircraftRepository.create(
                new Aircraft(1, 180, 5000, 800)
        ).orElseThrow();

        captain = employeeRepository.create(
                new Employee(1, Role.PILOT)
        ).orElseThrow();

        coPilot = employeeRepository.create(
                new Employee(2, Role.PILOT)
        ).orElseThrow();

        crew = employeeRepository.create(
                new Employee(3, Role.FLIGHT_ATTENDANT)
        ).orElseThrow();
    }

    @Test
    void createFlight_thenGet() throws Exception {
        CreateFlightRequest request = new CreateFlightRequest(
                origin.getForeignId(),
                destination.getForeignId(),
                "A1",
                "B2",
                Instant.now().plusSeconds(3600),
                aircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        String response = mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = objectMapper.readTree(response).get("id").asInt();

        mockMvc.perform(get("/api/flights/" + id)
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void departFlight() throws Exception {
        int id = createFlight();

        mockMvc.perform(post("/api/flights/" + id + "/depart")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .param("passengerCount", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    private int createFlight() throws Exception {
        CreateFlightRequest request = new CreateFlightRequest(
                origin.getForeignId(),
                destination.getForeignId(),
                "A1",
                "B2",
                Instant.now().plusSeconds(3600),
                aircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        String response = mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response).get("id").asInt();
    }

    @Test
    void cancelFlight() throws Exception {
        int id = createFlight();

        mockMvc.perform(patch("/api/flights/" + id + "/cancel")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void cancelAlreadyCancelledFlight_shouldFail() throws Exception {
        int id = createFlight();

        mockMvc.perform(patch("/api/flights/" + id + "/cancel")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/flights/" + id + "/cancel")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isConflict());
    }

    @Test
    void completeWithoutDepart_shouldFail() throws Exception {
        int id = createFlight();

        mockMvc.perform(patch("/api/flights/" + id + "/complete")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isConflict());
    }

    @Test
    void getNonExistingFlight_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/flights/999999")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void createFlight_invalidInput_shouldReturn400() throws Exception {
        CreateFlightRequest request = new CreateFlightRequest(
                origin.getForeignId(),
                destination.getForeignId(),
                "", // invalid
                "B2",
                Instant.now().plusSeconds(3600),
                aircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addCabinCrew() throws Exception {
        int id = createFlight();

        Employee crew2 = employeeRepository.create(
                new Employee(4, Role.FLIGHT_ATTENDANT)
        ).orElseThrow();

        mockMvc.perform(post("/api/flights/" + id + "/cabin-crew")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .param("cabinCrewIds", String.valueOf(crew2.getForeignId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cabinCrewIds.length()").value(2));
    }

    @Test
    void removeCabinCrew() throws Exception {
        int id = createFlight();

        mockMvc.perform(delete("/api/flights/" + id + "/cabin-crew")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .param("cabinCrewIds", String.valueOf(crew.getForeignId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cabinCrewIds.length()").value(0));
    }

    @Test
    void reassignAircraft() throws Exception {
        int id = createFlight();

        Aircraft newAircraft = aircraftRepository.create(
                new Aircraft(2, 160, 5000, 800)
        ).orElseThrow();

        mockMvc.perform(patch("/api/flights/" + id + "/aircraft/" + newAircraft.getForeignId())
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftId").value(newAircraft.getForeignId()));
    }

    @Test
    void setOrigin_gateCodeProvided_updatesOriginAndGate() throws Exception {
        int id = createFlight();

        mockMvc.perform(patch("/api/flights/" + id + "/origin")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .param("airportId", "1")
                        .param("gateCode", "B12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originId").value(1))
                .andExpect(jsonPath("$.departureGateCode").value("B12"));
    }

    @Test
    void deleteFlight() throws Exception {
        int id = createFlight();

        mockMvc.perform(delete("/api/flights/" + id)
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/flights/" + id)
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isNotFound());
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        public ObjectMapper objectMapper() {
            return new ObjectMapper()
                    .registerModule(new JavaTimeModule())
                    .findAndRegisterModules();
        }
    }

    @Test
    void cancelFlight_removesResourceUnavailabilityAndAllowsCrewReuse() throws Exception {
        Instant firstDeparture = Instant.parse("2030-01-02T10:00:00Z");

        CreateFlightRequest firstRequest = new CreateFlightRequest(
                origin.getForeignId(),
                destination.getForeignId(),
                "A1",
                "B2",
                firstDeparture,
                aircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        String response = mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = objectMapper.readTree(response).get("id").asInt();

        mockMvc.perform(patch("/api/flights/" + id + "/cancel")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isOk());

        Aircraft secondAircraft = aircraftRepository.create(
                new Aircraft(2, 180, 5000, 800)
        ).orElseThrow();

        CreateFlightRequest secondRequest = new CreateFlightRequest(
                origin.getForeignId(),
                destination.getForeignId(),
                "B12",
                "A1",
                firstDeparture.plusSeconds(3 * 3600),
                secondAircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondRequest)))
                .andExpect(status().isCreated());
    }

    @Test
    void createFlight_sameCrewDuringMandatoryRest_returns409() throws Exception {
        Instant firstDeparture = Instant.parse("2030-01-01T10:00:00Z");

        Airport farDestination = airportRepository.create(
                new Airport(0, 9, 9000, 0)
        ).orElseThrow();
        farDestination.addGate(new Gate(Objects.hash(9, "A1"), "A1", farDestination));
        farDestination.addGate(new Gate(Objects.hash(9, "B2"), "B2", farDestination));
        airportRepository.update(farDestination);

        Aircraft longHaulAircraft = aircraftRepository.create(
                new Aircraft(9, 250, 12000, 900)
        ).orElseThrow();

        CreateFlightRequest firstRequest = new CreateFlightRequest(
                origin.getForeignId(),
                farDestination.getForeignId(),
                "A1",
                "B2",
                firstDeparture,
                longHaulAircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isCreated());

        Aircraft secondAircraft = aircraftRepository.create(
                new Aircraft(2, 180, 5000, 800)
        ).orElseThrow();

        CreateFlightRequest secondRequest = new CreateFlightRequest(
                origin.getForeignId(),
                destination.getForeignId(),
                "B12",
                "A1",
                firstDeparture.plusSeconds(11 * 3600),
                secondAircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.Reservation-Conflict").exists());
    }

    @Test
    void createFlight_sameCrewAfterShortFlight_returns201() throws Exception {
        Instant firstDeparture = Instant.parse("2030-01-02T10:00:00Z");

        CreateFlightRequest firstRequest = new CreateFlightRequest(
                origin.getForeignId(),
                destination.getForeignId(),
                "A1",
                "B2",
                firstDeparture,
                aircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isCreated());

        Aircraft secondAircraft = aircraftRepository.create(
                new Aircraft(2, 180, 5000, 800)
        ).orElseThrow();

        CreateFlightRequest secondRequest = new CreateFlightRequest(
                origin.getForeignId(),
                destination.getForeignId(),
                "B12",
                "A1",
                firstDeparture.plusSeconds(3 * 3600),
                secondAircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondRequest)))
                .andExpect(status().isCreated());
    }

    @Test
    void cancelFlight_removesResourceUnavailabilityAndAllowsCrewReuseDuringFormerRest() throws Exception {
        Instant firstDeparture = Instant.parse("2030-01-03T10:00:00Z");

        Airport farDestination = airportRepository.create(
                new Airport(0, 10, 9000, 0)
        ).orElseThrow();
        farDestination.addGate(new Gate(Objects.hash(10, "A1"), "A1", farDestination));
        farDestination.addGate(new Gate(Objects.hash(10, "B2"), "B2", farDestination));
        airportRepository.update(farDestination);

        Aircraft longHaulAircraft = aircraftRepository.create(
                new Aircraft(10, 250, 12000, 900)
        ).orElseThrow();

        CreateFlightRequest firstRequest = new CreateFlightRequest(
                origin.getForeignId(),
                farDestination.getForeignId(),
                "A1",
                "B2",
                firstDeparture,
                longHaulAircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        String response = mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = objectMapper.readTree(response).get("id").asInt();

        mockMvc.perform(patch("/api/flights/" + id + "/cancel")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isOk());

        Aircraft secondAircraft = aircraftRepository.create(
                new Aircraft(11, 180, 5000, 800)
        ).orElseThrow();

        CreateFlightRequest secondRequest = new CreateFlightRequest(
                origin.getForeignId(),
                destination.getForeignId(),
                "B12",
                "A1",
                firstDeparture.plusSeconds(11 * 3600),
                secondAircraft.getForeignId(),
                captain.getForeignId(),
                coPilot.getForeignId(),
                List.of(crew.getForeignId())
        );

        mockMvc.perform(post("/api/flights")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondRequest)))
                .andExpect(status().isCreated());
    }
}
