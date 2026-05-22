package cz.muni.fi.pa165.employeeservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import cz.muni.fi.pa165.employeeservice.application.messaging.EmployeeEventPublisher;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.infrastructure.persistence.EmployeeJpaRepository;
import cz.muni.fi.pa165.employeeservice.presentation.requests.EmployeeRequest;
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

import java.util.Set;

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

    @BeforeEach
    void setUp() {
        employeeJpaRepository.deleteAll();

        pilot = new Employee("John", "Pilot", Status.ACTIVE, Role.PILOT);
        pilot.addQualification(Qualification.SAFETY_TRAINING);
        pilot.addLanguage(Language.ENGLISH);
        pilot = employeeJpaRepository.save(pilot);

        Employee flightAttendant = new Employee("Alice", "Cabin", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
        flightAttendant.addQualification(Qualification.SAFETY_TRAINING);
        flightAttendant.addLanguage(Language.ENGLISH);
        employeeJpaRepository.save(flightAttendant);

        Employee terminatedPilot = new Employee("Bob", "Retired", Status.TERMINATED, Role.PILOT);
        terminatedPilot.addQualification(Qualification.SAFETY_TRAINING);
        terminatedPilot.addLanguage(Language.ENGLISH);
        employeeJpaRepository.save(terminatedPilot);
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
}