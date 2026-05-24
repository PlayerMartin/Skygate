package cz.muni.fi.pa165.flightservice.unitTests;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import cz.muni.fi.pa165.flightservice.application.facade.FlightFacade;
import cz.muni.fi.pa165.flightservice.application.messaging.FlightEventPublisher;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import jakarta.jms.ConnectionFactory;
import cz.muni.fi.pa165.flightservice.presentation.rest.FlightController;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FlightController.class)
class FlightControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private FlightFacade flightFacade;
    @MockitoBean
    private FlightEventPublisher flightEventPublisher;
    @MockitoBean
    private ConnectionFactory connectionFactory;

    @Test
    void get_filterProvided_bindsFilterAndReturnsFlights() throws Exception {
        when(flightFacade.get(any(SearchFilter.class))).thenReturn(List.of(FlightTestData.dto()));

        mockMvc.perform(get("/api/flights")
                .with(jwt().jwt(token -> token.claim("scope", "test_read")))
                .queryParam("aircraftID", "100")
                .queryParam("originAirportID", "1")
                .queryParam("destinationAirportID", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(42))
                .andExpect(jsonPath("$[0].departureGateCode").value("A10"))
                .andExpect(jsonPath("$[0].aircraftId").value(100));

        ArgumentCaptor<SearchFilter> captor = ArgumentCaptor.forClass(SearchFilter.class);
        verify(flightFacade).get(captor.capture());
        assertEquals(100, captor.getValue().getAircraftID());
        assertEquals(1, captor.getValue().getOriginAirportID());
        assertEquals(2, captor.getValue().getDestinationAirportID());
    }

    @Test
    void getById_flightMissing_returns404() throws Exception {
        when(flightFacade.get(42)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/flights/42")
                .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_validBody_returnsCreatedFlight() throws Exception {
        when(flightFacade.create(any())).thenReturn(FlightTestData.dto());

        mockMvc.perform(post("/api/flights")
                .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(FlightTestData.createRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.originId").value(1))
                .andExpect(jsonPath("$.destinationId").value(2));
    }

    @Test
    void depart_flightMissing_returns404() throws Exception {
        when(flightFacade.depart(42, 0)).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/flights/42/depart")
                .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                .param("passengerCount", "0"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_serviceThrowsIllegalArgument_returns400() throws Exception {
        when(flightFacade.create(any())).thenThrow(new IllegalArgumentException("bad input"));

        mockMvc.perform(post("/api/flights")
                .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(FlightTestData.createRequest())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['Argument-Error:']").value("bad input"));
    }

    @Test
    void depart_serviceThrowsIllegalState_returns409() throws Exception {
        when(flightFacade.depart(42, 0)).thenThrow(new IllegalStateException("invalid transition"));

        mockMvc.perform(post("/api/flights/42/depart")
                .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                .param("passengerCount", "0"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$['State-Error']").value("invalid transition"));
    }
}
