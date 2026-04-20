package cz.muni.fi.pa165.planeservice.presentation.rest;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneLandedDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneModelDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneRangeCheckDto;
import cz.muni.fi.pa165.planeservice.application.facade.PlaneFacade;
import cz.muni.fi.pa165.planeservice.domain.exception.PlaneModelNotFoundException;
import cz.muni.fi.pa165.planeservice.domain.exception.PlaneNotFoundException;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PlaneControllerTest {

    private static final PlaneModelDto BOEING_737_DTO = new PlaneModelDto(1, "Boeing", "737-800", 189, 5400, 840);
    private static final PlaneModelDto AIRBUS_A320_DTO = new PlaneModelDto(2, "Airbus", "A320", 180, 6100, 830);

    @Mock
    private PlaneFacade planeFacade;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PlaneController controller = new PlaneController(planeFacade);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getAllReturnsPlaneDtos() throws Exception {
        when(planeFacade.getAll()).thenReturn(List.of(
                new PlaneDto(1, "OK-ABC", BOEING_737_DTO, PlaneStatus.AVAILABLE, null),
                new PlaneDto(2, "D-AIZY", AIRBUS_A320_DTO, PlaneStatus.IN_USE, null)
        ));

        mockMvc.perform(get("/api/planes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].registrationCode").value("OK-ABC"))
                .andExpect(jsonPath("$[0].model.manufacturer").value("Boeing"))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].registrationCode").value("D-AIZY"))
                .andExpect(jsonPath("$[1].status").value("IN_USE"));
    }

    @Test
    void getByIdReturnsPlaneDto() throws Exception {
        when(planeFacade.getById(1)).thenReturn(
                new PlaneDto(1, "OK-ABC", BOEING_737_DTO, PlaneStatus.AVAILABLE, null)
        );

        mockMvc.perform(get("/api/planes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.registrationCode").value("OK-ABC"))
                .andExpect(jsonPath("$.model.manufacturer").value("Boeing"))
                .andExpect(jsonPath("$.model.name").value("737-800"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void createReturnsCreatedPlane() throws Exception {
        PlaneDto response = new PlaneDto(5, "OK-NEW", AIRBUS_A320_DTO, PlaneStatus.AVAILABLE, null);

        when(planeFacade.create("OK-NEW", 2)).thenReturn(response);

        mockMvc.perform(post("/api/planes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationCode": "OK-NEW",
                                  "modelId": 2
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.registrationCode").value("OK-NEW"))
                .andExpect(jsonPath("$.model.manufacturer").value("Airbus"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        verify(planeFacade).create("OK-NEW", 2);
    }

    @Test
    void updateReturnsUpdatedPlane() throws Exception {
        PlaneDto response = new PlaneDto(7, "D-UPDT", BOEING_737_DTO, PlaneStatus.IN_USE, null);

        when(planeFacade.update(7, "D-UPDT", 1)).thenReturn(response);

        mockMvc.perform(put("/api/planes/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationCode": "D-UPDT",
                                  "modelId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.registrationCode").value("D-UPDT"))
                .andExpect(jsonPath("$.status").value("IN_USE"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/planes/3"))
                .andExpect(status().isNoContent());

        verify(planeFacade).delete(3);
    }

    @Test
    void canReachReturnsRangeCheckDto() throws Exception {
        when(planeFacade.canReach(4, 5000)).thenReturn(new PlaneRangeCheckDto(4, 5000, 6100, true));

        mockMvc.perform(get("/api/planes/4/can-reach").param("distanceKm", "5000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planeId").value(4))
                .andExpect(jsonPath("$.distanceKm").value(5000))
                .andExpect(jsonPath("$.rangeKm").value(6100))
                .andExpect(jsonPath("$.canReach").value(true));
    }

    @Test
    void landedReturnsLandingResult() throws Exception {
        Instant maintenanceUntil = Instant.parse("2030-01-01T10:15:30Z");
        when(planeFacade.landed(6)).thenReturn(new PlaneLandedDto(6, PlaneStatus.IN_MAINTENANCE, true, maintenanceUntil));

        mockMvc.perform(post("/api/planes/6/landed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planeId").value(6))
                .andExpect(jsonPath("$.status").value("IN_MAINTENANCE"))
                .andExpect(jsonPath("$.maintenanceTriggered").value(true))
                .andExpect(jsonPath("$.maintenanceUntil").value("2030-01-01T10:15:30Z"));
    }

    @Test
    void notFoundIsReturned404() throws Exception {
        doThrow(new PlaneNotFoundException(99))
                .when(planeFacade).getById(99);

        mockMvc.perform(get("/api/planes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Plane with id 99 does not exist"));
    }

    @Test
    void planeModelNotFoundIsReturned404() throws Exception {
        when(planeFacade.create("OK-NEW", 999))
                .thenThrow(new PlaneModelNotFoundException(999));

        mockMvc.perform(post("/api/planes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationCode": "OK-NEW",
                                  "modelId": 999
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Plane model with id 999 does not exist"));
    }

    @Test
    void illegalArgumentIsReturnedAsBadRequest() throws Exception {
        doThrow(new IllegalArgumentException("Plane with id 1 is already in use"))
                .when(planeFacade).takeOff(1);

        mockMvc.perform(post("/api/planes/1/take-off"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Plane with id 1 is already in use"));
    }
}
