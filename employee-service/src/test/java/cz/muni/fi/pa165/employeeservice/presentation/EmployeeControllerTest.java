package cz.muni.fi.pa165.employeeservice.presentation;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.muni.fi.pa165.employeeservice.application.dto.AvailabilityCheckDto;
import cz.muni.fi.pa165.employeeservice.application.dto.CrewDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeDetailDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeSummaryDto;
import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.application.exceptions.ReservationException;
import cz.muni.fi.pa165.employeeservice.application.facade.EmployeeFacade;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.presentation.requests.CrewRequirementsRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.EmployeeRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.TimeSlotReservationRequest;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private EmployeeFacade employeeFacade;

    private EmployeeSummaryDto summaryDto;
    private EmployeeDetailDto detailDto;
    private EmployeeRequest employeeRequest;

    @BeforeEach
    void setUp() {
        summaryDto = new EmployeeSummaryDto(1, "John", "Doe", Role.PILOT, Status.ACTIVE);
        detailDto = new EmployeeDetailDto(1, "John", "Doe", Role.PILOT, Status.ACTIVE,
                Set.of(Qualification.SAFETY_TRAINING), Set.of(Language.ENGLISH), List.of());
        employeeRequest = new EmployeeRequest("John", "Doe", Role.PILOT, Status.ACTIVE,
                Set.of(Qualification.SAFETY_TRAINING), Set.of(Language.ENGLISH));
    }

    @Test
    void getAllEmployees_returnsList() throws Exception {
        when(employeeFacade.getAllEmployees()).thenReturn(List.of(summaryDto));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(summaryDto.id()))
                .andExpect(jsonPath("$[0].firstName").value(summaryDto.firstName()));

        verify(employeeFacade).getAllEmployees();
    }

    @Test
    void getEmployeeById_returnsEmployee() throws Exception {
        when(employeeFacade.getEmployeeById(1)).thenReturn(detailDto);

        mockMvc.perform(get("/api/employees/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(detailDto.id()))
                .andExpect(jsonPath("$.firstName").value(detailDto.firstName()));

        verify(employeeFacade).getEmployeeById(1);
    }

    @Test
    void createEmployee_returnsEmployeeDetail() throws Exception {
        when(employeeFacade.createEmployee(any())).thenReturn(detailDto);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeeRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(detailDto.id()))
                .andExpect(jsonPath("$.firstName").value(detailDto.firstName()));

        verify(employeeFacade).createEmployee(any());
    }

    @Test
    void deleteEmployee_callsFacade() throws Exception {
        mockMvc.perform(delete("/api/employees/{id}", 1))
                .andExpect(status().isNoContent());

        verify(employeeFacade).deleteEmployee(1);
    }

    @Test
    void updateEmployee_returnsEmployeeDetail() throws Exception {
        when(employeeFacade.updateEmployee(eq(1), any())).thenReturn(detailDto);

        mockMvc.perform(put("/api/employees/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeeRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(detailDto.id()))
                .andExpect(jsonPath("$.firstName").value(detailDto.firstName()));

        verify(employeeFacade).updateEmployee(eq(1), any());
    }

    @Test
    void addTimeReservation_returnsEmployeeDetail() throws Exception {
        TimeSlotReservationRequest request = new TimeSlotReservationRequest(
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2),
                Reason.SICK_LEAVE
        );
        when(employeeFacade.addTimeReservation(eq(1), any())).thenReturn(detailDto);

        mockMvc.perform(post("/api/employees/{id}/time-reservation", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(detailDto.id()));

        verify(employeeFacade).addTimeReservation(eq(1), any());
    }

    @Test
    void checkAvailability_returnsAvailabilityCheckDto() throws Exception {
        TimeSlotReservationRequest request = new TimeSlotReservationRequest(
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2),
                Reason.SICK_LEAVE
        );
        AvailabilityCheckDto availabilityCheckDto = new AvailabilityCheckDto(true, null);

        when(employeeFacade.checkAvailability(eq(1), any())).thenReturn(availabilityCheckDto);

        mockMvc.perform(post("/api/employees/{id}/availability", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.violationReason").doesNotExist());

        verify(employeeFacade).checkAvailability(eq(1), any());
    }


    @Test
    void findEligibleCrewMembers_returnsCrewDto() throws Exception {
        CrewRequirementsRequest request = new CrewRequirementsRequest(
                new TimeSlotReservationRequest(
                        LocalDateTime.now(),
                        LocalDateTime.now().plusHours(2),
                        Reason.VACATION),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );
        CrewDto crewDto = new CrewDto(
                List.of(summaryDto),
                List.of()
        );

        when(employeeFacade.findEligibleCrewMembers(any())).thenReturn(crewDto);

        mockMvc.perform(post("/api/employees/eligible-crew-members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.pilots[0].id").value(summaryDto.id()));

        verify(employeeFacade).findEligibleCrewMembers(any());
    }

    @Test
    void getEmployeeById_nonExistingEmployee_returns404() throws Exception {
        when(employeeFacade.getEmployeeById(999)).thenThrow(new EmployeeNotFoundException(999));

        mockMvc.perform(get("/api/employees/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Employee with id 999 does not exist"));
    }

    @Test
    void createEmployee_invalidRequest_returns400() throws Exception {
        EmployeeRequest invalidRequest = new EmployeeRequest(
                "",
                "Doe",
                Role.PILOT,
                Status.ACTIVE,
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("firstName: must not be blank"));
    }

    @Test
    void createEmployee_invalidEnum_returns400() throws Exception {
        String invalidEnumJson = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "role": "NOT_A_ROLE",
                  "status": "ACTIVE",
                  "qualifications": ["SAFETY_TRAINING"],
                  "languages": ["ENGLISH"]
                }
                """;

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidEnumJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed request body or invalid enum value"));
    }

    @Test
    void addTimeReservation_invalidInterval_returns400() throws Exception {
        TimeSlotReservationRequest request = new TimeSlotReservationRequest(
                LocalDateTime.of(2026, 6, 1, 12, 0),
                LocalDateTime.of(2026, 6, 1, 8, 0),
                Reason.WORK
        );

        mockMvc.perform(post("/api/employees/{id}/time-reservation", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("validInterval: 'from' must be before 'to'"));
    }

    @Test
    void addTimeReservation_reservationConflict_returns400() throws Exception {
        TimeSlotReservationRequest request = new TimeSlotReservationRequest(
                LocalDateTime.of(2026, 6, 1, 8, 0),
                LocalDateTime.of(2026, 6, 1, 12, 0),
                Reason.WORK
        );
        when(employeeFacade.addTimeReservation(eq(1), any()))
                .thenThrow(new ReservationException("This time slot is already reserved for this employee"));

        mockMvc.perform(post("/api/employees/{id}/time-reservation", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This time slot is already reserved for this employee"));
    }

}
