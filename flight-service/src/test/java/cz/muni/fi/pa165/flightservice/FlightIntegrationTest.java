package cz.muni.fi.pa165.flightservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import cz.muni.fi.pa165.flightservice.application.messaging.FlightEventPublisher;
import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.repository.AircraftRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.FlightRepository;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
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
import java.time.ZoneId;
import java.util.List;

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
        flightRepository.get(new SearchFilter())
                .forEach(f -> flightRepository.delete(f.getId()));

        origin = airportRepository.create(
                new Airport(0, "VIE", "Vienna", "Vienna", "AT", ZoneId.of("Europe/Vienna"))
        ).orElseThrow();

        destination = airportRepository.create(
                new Airport(0, "PRG", "Prague", "Prague", "CZ", ZoneId.of("Europe/Prague"))
        ).orElseThrow();

        aircraft = aircraftRepository.create(
                new Aircraft(1, "OK-001", "A320", 180, 10, 10)
        ).orElseThrow();

        captain = employeeRepository.create(
                new Employee(0, "John", "Doe", Role.PILOT)
        ).orElseThrow();

        coPilot = employeeRepository.create(
                new Employee(0, "Jane", "Doe", Role.PILOT)
        ).orElseThrow();

        crew = employeeRepository.create(
                new Employee(0, "Crew", "One", Role.FLIGHT_ATTENDANT)
        ).orElseThrow();
    }

    @Test
    void createFlight_thenGet() throws Exception {
        CreateFlightRequest request = new CreateFlightRequest(
                origin.getId(),
                destination.getId(),
                "A1",
                Instant.now().plusSeconds(3600),
                Instant.now().plusSeconds(7200),
                aircraft.getId(),
                captain.getId(),
                coPilot.getId(),
                List.of(crew.getId())
        );

        String response = mockMvc.perform(post("/api/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = objectMapper.readTree(response).get("id").asInt();

        mockMvc.perform(get("/api/flights/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void departFlight() throws Exception {
        int id = createFlight();

        mockMvc.perform(post("/api/flights/" + id + "/depart")
                        .param("passangerCount", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    private int createFlight() throws Exception {
        CreateFlightRequest request = new CreateFlightRequest(
                origin.getId(),
                destination.getId(),
                "A1",
                Instant.now().plusSeconds(3600),
                Instant.now().plusSeconds(7200),
                aircraft.getId(),
                captain.getId(),
                coPilot.getId(),
                List.of(crew.getId())
        );

        String response = mockMvc.perform(post("/api/flights")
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

        mockMvc.perform(patch("/api/flights/" + id + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void cancelAlreadyCancelledFlight_shouldFail() throws Exception {
        int id = createFlight();

        mockMvc.perform(patch("/api/flights/" + id + "/cancel"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/flights/" + id + "/cancel"))
                .andExpect(status().isConflict());
    }

    @Test
    void completeWithoutDepart_shouldFail() throws Exception {
        int id = createFlight();

        mockMvc.perform(patch("/api/flights/" + id + "/complete"))
                .andExpect(status().isConflict());
    }

    @Test
    void getNonExistingFlight_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/flights/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createFlight_invalidInput_shouldReturn400() throws Exception {
        CreateFlightRequest request = new CreateFlightRequest(
                origin.getId(),
                destination.getId(),
                "", // invalid
                Instant.now().plusSeconds(3600),
                Instant.now().plusSeconds(7200),
                aircraft.getId(),
                captain.getId(),
                coPilot.getId(),
                List.of(crew.getId())
        );

        mockMvc.perform(post("/api/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addCabinCrew() throws Exception {
        int id = createFlight();

        Employee crew2 = employeeRepository.create(
                new Employee(0, "Crew", "Two", Role.FLIGHT_ATTENDANT)
        ).orElseThrow();

        mockMvc.perform(post("/api/flights/" + id + "/cabin-crew")
                        .param("cabinCrewIds", String.valueOf(crew2.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cabinCrewIds.length()").value(2));
    }

    @Test
    void removeCabinCrew() throws Exception {
        int id = createFlight();

        mockMvc.perform(delete("/api/flights/" + id + "/cabin-crew")
                        .param("cabinCrewIds", String.valueOf(crew.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cabinCrewIds.length()").value(0));
    }

    @Test
    void reassignAircraft() throws Exception {
        int id = createFlight();

        Aircraft newAircraft = aircraftRepository.create(
                new Aircraft(1, "OK-999", "B737", 160, 10, 10)
        ).orElseThrow();

        mockMvc.perform(patch("/api/flights/" + id + "/aircraft/" + newAircraft.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftId").value(newAircraft.getId()));
    }

    @Test
    void setGateCode() throws Exception {
        int id = createFlight();

        mockMvc.perform(patch("/api/flights/" + id + "/gate-code")
                        .param("gateCode", "B12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gateCode").value("B12"));
    }

    @Test
    void deleteFlight() throws Exception {
        int id = createFlight();

        mockMvc.perform(delete("/api/flights/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/flights/" + id))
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
}