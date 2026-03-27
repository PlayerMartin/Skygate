package cz.muni.fi.pa165.planeservice.presentation.rest;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneLandedDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneRangeCheckDto;
import cz.muni.fi.pa165.planeservice.application.facade.PlaneFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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

    @Mock
    private PlaneFacade planeFacade;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PlaneController controller = new PlaneController(planeFacade);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getAllReturnsPlaneDtos() throws Exception {
        when(planeFacade.getAll()).thenReturn(List.of(
                new PlaneDto(1, "Boeing 737-800", "Boeing", "737-800", 189, 5400, 840, "AVAILABLE", null),
                new PlaneDto(2, "Airbus A320", "Airbus", "A320", 180, 6100, 830, "IN_USE", null)
        ));

        mockMvc.perform(get("/api/planes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"))
                .andExpect(jsonPath("$[0].name").value("Boeing 737-800"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].status").value("IN_USE"))
                .andExpect(jsonPath("$[1].name").value("Airbus A320"));


    }

    @Test
    void getByIdReturnsPlaneDto() throws Exception {
        when(planeFacade.getById(1)).thenReturn(
                new PlaneDto(1, "Boeing 737-800", "Boeing", "737-800", 189, 5400, 840, "AVAILABLE", null)
        );

        mockMvc.perform(get("/api/planes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.name").value("Boeing 737-800"));
    }


    @Test
    void createReturnsCreatedAndMapsRequestToAvailablePlaneDto() throws Exception {
        PlaneDto response = new PlaneDto(5, "Airbus A320", "Airbus", "A320", 180, 6100, 830, "AVAILABLE", null);
        String requestBody = """
                {
                  "id": null,
                  "name": "Airbus A320",
                  "manufacturer": "Airbus",
                  "model": "A320",
                  "capacity": 180,
                  "rangeKm": 6100,
                  "speedKmh": 830
                }
                """;

        when(planeFacade.create(org.mockito.ArgumentMatchers.any(PlaneDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/planes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("Airbus A320"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        ArgumentCaptor<PlaneDto> dtoCaptor = ArgumentCaptor.forClass(PlaneDto.class);
        verify(planeFacade).create(dtoCaptor.capture());
        PlaneDto sentToFacade = dtoCaptor.getValue();
        assertNull(sentToFacade.id());
        assertEquals("AVAILABLE", sentToFacade.status());
        assertEquals("Airbus A320", sentToFacade.name());
        assertNull(sentToFacade.maintenanceUntil());
    }

    @Test
    void updateReturnsUpdatedPlane() throws Exception {
        PlaneDto response = new PlaneDto(7, "Updated Plane", "Boeing", "787", 250, 12000, 900, "IN_USE", null);
        String requestBody = """
                {
                  "id": 7,
                  "name": "Updated Plane",
                  "manufacturer": "Boeing",
                  "model": "787",
                  "capacity": 250,
                  "rangeKm": 12000,
                  "speedKmh": 900
                }
                """;

        when(planeFacade.update(org.mockito.ArgumentMatchers.eq(7), org.mockito.ArgumentMatchers.any(PlaneDto.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/planes/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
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
        when(planeFacade.landed(6)).thenReturn(new PlaneLandedDto(6, "IN_MAINTENANCE", true, "2030-01-01T10:15:30Z"));

        mockMvc.perform(post("/api/planes/6/landed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planeId").value(6))
                .andExpect(jsonPath("$.status").value("IN_MAINTENANCE"))
                .andExpect(jsonPath("$.maintenanceTriggered").value(true))
                .andExpect(jsonPath("$.maintenanceUntil").value("2030-01-01T10:15:30Z"));
    }

    @Test
    void illegalArgumentIsReturnedAsBadRequest() throws Exception {
        doThrow(new IllegalArgumentException("Plane with id 99 does not exist"))
                .when(planeFacade).getById(99);

        mockMvc.perform(get("/api/planes/99"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Plane with id 99 does not exist"));
    }
}
