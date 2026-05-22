package cz.muni.fi.pa165.employeeservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import cz.muni.fi.pa165.employeeservice.application.messaging.EmployeeEventPublisher;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.infrastructure.persistence.EmployeeJpaRepository;
import cz.muni.fi.pa165.employeeservice.presentation.requests.CrewRequirementsRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.EmployeeRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.TimeSlotReservationRequest;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Set;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = {"spring.jms.listener.auto-startup=false"})
@AutoConfigureMockMvc
class EmployeeIntegrationTest {

    private static final String TEST_READ_SCOPE = "test_read";
    private static final String TEST_WRITE_SCOPE = "test_write";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeJpaRepository employeeJpaRepository;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private EmployeeEventPublisher employeeEventPublisher;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .findAndRegisterModules();

    private Employee pilot;
    private Employee flightAttendant;
    private Employee terminatedPilot;

    @BeforeEach
    void setUp() {
        employeeJpaRepository.deleteAll();

        pilot = new Employee("John", "Pilot", Status.ACTIVE, Role.PILOT);
        pilot.addQualification(Qualification.SAFETY_TRAINING);
        pilot.addLanguage(Language.ENGLISH);
        pilot = employeeJpaRepository.save(pilot);

        flightAttendant = new Employee("Alice", "Cabin", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
        flightAttendant.addQualification(Qualification.SAFETY_TRAINING);
        flightAttendant.addLanguage(Language.ENGLISH);
        flightAttendant = employeeJpaRepository.save(flightAttendant);

        terminatedPilot = new Employee("Bob", "Retired", Status.TERMINATED, Role.PILOT);
        terminatedPilot.addQualification(Qualification.SAFETY_TRAINING);
        terminatedPilot.addLanguage(Language.ENGLISH);
        terminatedPilot = employeeJpaRepository.save(terminatedPilot);
    }

    @Test
    void getAll_returnsPersistedEmployees() throws Exception {
        mockMvc.perform(get("/api/employees")
                        .with(jwt().jwt(token -> token.claim("scope", TEST_READ_SCOPE))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void createEmployee_thenGetById() throws Exception {
        EmployeeRequest request = new EmployeeRequest(
                "Nina",
                "Stone",
                Role.FLIGHT_ATTENDANT,
                Status.ACTIVE,
                Set.of(Qualification.CPR_CERTIFICATION),
                Set.of(Language.ENGLISH)
        );

        String response = mockMvc.perform(post("/api/employees")
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Nina"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        int createdId = objectMapper.readTree(response).get("id").asInt();

        mockMvc.perform(get("/api/employees/{id}", createdId)
                        .with(jwt().jwt(token -> token.claim("scope", TEST_READ_SCOPE))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.lastName").value("Stone"));
    }

    @Test
    void updateEmployee_changesPersistedValues() throws Exception {
        EmployeeRequest request = new EmployeeRequest(
                "Janet",
                "Updated",
                Role.FLIGHT_ATTENDANT,
                Status.ON_LEAVE,
                Set.of(Qualification.CPR_CERTIFICATION),
                Set.of(Language.GERMAN)
        );

        mockMvc.perform(put("/api/employees/{id}", pilot.getId())
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Janet"))
                .andExpect(jsonPath("$.role").value("FLIGHT_ATTENDANT"))
                .andExpect(jsonPath("$.status").value("ON_LEAVE"))
                .andExpect(jsonPath("$.languages[0]").value("GERMAN"));
    }

    @Test
    void deleteEmployee_thenGetByIdReturns404() throws Exception {
        mockMvc.perform(delete("/api/employees/{id}", pilot.getId())
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE))))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/employees/{id}", pilot.getId())
                        .with(jwt().jwt(token -> token.claim("scope", TEST_READ_SCOPE))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee with id " + pilot.getId() + " does not exist"));
    }

    @Test
    void checkAvailability_returnsViolationWhenMandatoryRestIsMissing() throws Exception {
        pilot.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 6, 1, 8, 0),
                LocalDateTime.of(2026, 6, 1, 16, 0),
                Reason.WORK
        ));
        pilot = employeeJpaRepository.save(pilot);

        TimeSlotReservationRequest request = new TimeSlotReservationRequest(
                LocalDateTime.of(2026, 6, 1, 22, 0),
                LocalDateTime.of(2026, 6, 2, 1, 0),
                Reason.WORK
        );

        mockMvc.perform(post("/api/employees/{id}/availability", pilot.getId())
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.violationReason")
                        .value("Employee does not have required mandatory rest before this reservation"));
    }

    @Test
    void addTimeReservation_addsMandatoryRestReservation() throws Exception {
        TimeSlotReservationRequest request = new TimeSlotReservationRequest(
                LocalDateTime.of(2026, 6, 3, 8, 0),
                LocalDateTime.of(2026, 6, 3, 12, 0),
                Reason.WORK
        );

        mockMvc.perform(post("/api/employees/{id}/time-reservation", flightAttendant.getId())
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timeSlotReservationDtos.length()").value(2))
                .andExpect(jsonPath("$.timeSlotReservationDtos[*].reason", hasItem("REST")));
    }

    @Test
    void findEligibleCrewMembers_returnsOnlyMatchingEmployees() throws Exception {
        CrewRequirementsRequest request = new CrewRequirementsRequest(
                new TimeSlotReservationRequest(
                        LocalDateTime.of(2026, 6, 5, 9, 0),
                        LocalDateTime.of(2026, 6, 5, 11, 0),
                        Reason.VACATION
                ),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        mockMvc.perform(post("/api/employees/eligible-crew-members")
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pilots.length()").value(1))
                .andExpect(jsonPath("$.pilots[0].id").value(pilot.getId()))
                .andExpect(jsonPath("$.flightAttendants.length()").value(1))
                .andExpect(jsonPath("$.flightAttendants[0].id").value(flightAttendant.getId()));
    }

    @Test
    void getEmployeeById_nonExistingEmployee_returns404() throws Exception {
        mockMvc.perform(get("/api/employees/{id}", 999999)
                        .with(jwt().jwt(token -> token.claim("scope", TEST_READ_SCOPE))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Employee with id 999999 does not exist"));
    }

    @Test
    void updateEmployee_nonExistingEmployee_returns404() throws Exception {
        EmployeeRequest request = new EmployeeRequest(
                "Janet",
                "Updated",
                Role.FLIGHT_ATTENDANT,
                Status.ON_LEAVE,
                Set.of(Qualification.CPR_CERTIFICATION),
                Set.of(Language.GERMAN)
        );

        mockMvc.perform(put("/api/employees/{id}", 999999)
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee with id 999999 does not exist"));
    }

    @Test
    void deleteEmployee_nonExistingEmployee_returns404() throws Exception {
        mockMvc.perform(delete("/api/employees/{id}", 999999)
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee with id 999999 does not exist"));
    }

    @Test
    void createEmployee_invalidRequest_returns400() throws Exception {
        String invalidJson = """
                {
                  "firstName": "",
                  "lastName": "Doe",
                  "role": "PILOT",
                  "status": "ACTIVE",
                  "qualifications": ["SAFETY_TRAINING"],
                  "languages": ["ENGLISH"]
                }
                """;

        mockMvc.perform(post("/api/employees")
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("firstName: must not be blank"));
    }

    @Test
    void createEmployee_invalidEnum_returns400() throws Exception {
        String invalidJson = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "role": "INVALID_ROLE",
                  "status": "ACTIVE",
                  "qualifications": ["SAFETY_TRAINING"],
                  "languages": ["ENGLISH"]
                }
                """;

        mockMvc.perform(post("/api/employees")
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed request body or invalid enum value"));
    }

    @Test
    void addTimeReservation_overlappingReservation_returns400() throws Exception {
        flightAttendant.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 6, 3, 9, 0),
                LocalDateTime.of(2026, 6, 3, 11, 0),
                Reason.SICK_LEAVE
        ));
        flightAttendant = employeeJpaRepository.save(flightAttendant);

        TimeSlotReservationRequest request = new TimeSlotReservationRequest(
                LocalDateTime.of(2026, 6, 3, 10, 0),
                LocalDateTime.of(2026, 6, 3, 12, 0),
                Reason.WORK
        );

        mockMvc.perform(post("/api/employees/{id}/time-reservation", flightAttendant.getId())
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("This time slot is already reserved for this employee"));
    }

    @Test
    void checkAvailability_terminatedEmployee_returnsUnavailable() throws Exception {
        TimeSlotReservationRequest request = new TimeSlotReservationRequest(
                LocalDateTime.of(2026, 6, 10, 8, 0),
                LocalDateTime.of(2026, 6, 10, 12, 0),
                Reason.WORK
        );

        mockMvc.perform(post("/api/employees/{id}/availability", terminatedPilot.getId())
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.violationReason").value("Employee is terminated"));
    }

    @Test
    void addTimeReservation_nonExistingEmployee_returns404() throws Exception {
        TimeSlotReservationRequest request = new TimeSlotReservationRequest(
                LocalDateTime.of(2026, 6, 3, 8, 0),
                LocalDateTime.of(2026, 6, 3, 12, 0),
                Reason.WORK
        );

        mockMvc.perform(post("/api/employees/{id}/time-reservation", 999999)
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee with id 999999 does not exist"));
    }

    @Test
    void findEligibleCrewMembers_excludesBusyEmployees() throws Exception {
        pilot.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 6, 5, 9, 30),
                LocalDateTime.of(2026, 6, 5, 10, 30),
                Reason.SICK_LEAVE
        ));
        pilot = employeeJpaRepository.save(pilot);

        CrewRequirementsRequest request = new CrewRequirementsRequest(
                new TimeSlotReservationRequest(
                        LocalDateTime.of(2026, 6, 5, 9, 0),
                        LocalDateTime.of(2026, 6, 5, 11, 0),
                        Reason.VACATION
                ),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        mockMvc.perform(post("/api/employees/eligible-crew-members")
                        .with(jwt().jwt(token -> token.claim("scope", TEST_WRITE_SCOPE)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pilots.length()").value(0))
                .andExpect(jsonPath("$.flightAttendants.length()").value(1))
                .andExpect(jsonPath("$.flightAttendants[0].id").value(flightAttendant.getId()));
    }
}
