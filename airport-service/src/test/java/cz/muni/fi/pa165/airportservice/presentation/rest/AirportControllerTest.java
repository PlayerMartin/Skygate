package cz.muni.fi.pa165.airportservice.presentation.rest;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDistanceDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportLocalTimeDto;
import cz.muni.fi.pa165.airportservice.application.dto.CreateAirportDto;
import cz.muni.fi.pa165.airportservice.application.exception.AirportNotFoundException;
import cz.muni.fi.pa165.airportservice.application.facade.AirportFacade;
import cz.muni.fi.pa165.airportservice.application.messaging.AirportEventPublisher;
import cz.muni.fi.pa165.airportservice.presentation.rest.requests.CreateAirportRequest;
import cz.muni.fi.pa165.airportservice.util.ObjectConverter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import jakarta.jms.ConnectionFactory;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AirportController.class)
class AirportControllerTest {

    private static final AirportDto BRQ_DTO = new AirportDto(
            1, "Czech Republic", "Brno", "BRQ", "Europe/Prague", 120, 340, 4, List.of()
    );
    private static final AirportDto VIE_DTO = new AirportDto(
            2, "Austria", "Vienna", "VIE", "Europe/Vienna", 180, 310, 2, List.of()
    );
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AirportFacade airportFacade;
    @MockitoBean
    private JwtDecoder jwtDecoder;
    @MockitoBean
    private AirportEventPublisher airportEventPublisher;
    @MockitoBean
    private ConnectionFactory connectionFactory;

    @Test
    void getAll_airportsExist_returnsOkWithList() throws Exception {
        when(airportFacade.getAll()).thenReturn(List.of(BRQ_DTO, VIE_DTO));

        String responseJson = mockMvc.perform(get("/api/airports")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read")))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        AirportDto[] response = ObjectConverter.convertJsonToObject(responseJson, AirportDto[].class);

        assertThat(response).hasSize(2);
        assertThat(response[0]).isEqualTo(BRQ_DTO);
        assertThat(response[1]).isEqualTo(VIE_DTO);
    }

    @Test
    void getById_airportFound_returnsOkWithAirport() throws Exception {
        when(airportFacade.getById(1)).thenReturn(BRQ_DTO);

        String responseJson = mockMvc.perform(get("/api/airports/{id}", 1)
                        .with(jwt().jwt(token -> token.claim("scope", "test_read")))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        AirportDto response = ObjectConverter.convertJsonToObject(responseJson, AirportDto.class);

        assertThat(response).isEqualTo(BRQ_DTO);
    }

    @Test
    void getById_airportNotFound_returnsNotFound() throws Exception {
        when(airportFacade.getById(99))
                .thenThrow(new AirportNotFoundException("Airport with id 99 does not exist"));

        String responseJson = mockMvc.perform(get("/api/airports/{id}", 99)
                        .with(jwt().jwt(token -> token.claim("scope", "test_read")))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        Map response = ObjectConverter.convertJsonToObject(responseJson, Map.class);

        assertThat(response.get("error")).isEqualTo("Airport with id 99 does not exist");
    }

    @Test
    void getLocalTime_airportFound_returnsOk() throws Exception {
        AirportLocalTimeDto localTimeDto = new AirportLocalTimeDto(
                1, "BRQ", "Europe/Prague", "2026-03-27T14:30:00+01:00[Europe/Prague]"
        );
        when(airportFacade.getLocalTime(1)).thenReturn(localTimeDto);

        String responseJson = mockMvc.perform(get("/api/airports/{id}/local-time", 1)
                        .with(jwt().jwt(token -> token.claim("scope", "test_read")))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        AirportLocalTimeDto response = ObjectConverter.convertJsonToObject(responseJson, AirportLocalTimeDto.class);

        assertThat(response).isEqualTo(localTimeDto);
    }

    @Test
    void getDistanceBetween_validParams_returnsOk() throws Exception {
        AirportDistanceDto distanceDto = new AirportDistanceDto(1, 2, 67.08);
        when(airportFacade.getDistanceBetween(1, 2)).thenReturn(distanceDto);

        String responseJson = mockMvc.perform(get("/api/airports/distance")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read")))
                        .param("fromId", "1")
                        .param("toId", "2")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        AirportDistanceDto response = ObjectConverter.convertJsonToObject(responseJson, AirportDistanceDto.class);

        assertThat(response).isEqualTo(distanceDto);
    }

    @Test
    void create_validRequest_returnsCreated() throws Exception {
        when(airportFacade.create(any(CreateAirportDto.class))).thenReturn(BRQ_DTO);

        CreateAirportRequest request = new CreateAirportRequest(
                "Czech Republic", "Brno", "BRQ", "Europe/Prague", 120, 340
        );

        String responseJson = mockMvc.perform(post("/api/airports")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .content(ObjectConverter.convertObjectToJson(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        AirportDto response = ObjectConverter.convertJsonToObject(responseJson, AirportDto.class);

        assertThat(response).isEqualTo(BRQ_DTO);
    }

    @Test
    void delete_existingId_returnsNoContent() throws Exception {
        doNothing().when(airportFacade).delete(1);

        mockMvc.perform(delete("/api/airports/{id}", 1)
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void addWaitingPassengers_existingId_returnsOkWithUpdatedAirport() throws Exception {
        AirportDto updatedAirport = new AirportDto(
                1, "Czech Republic", "Brno", "BRQ", "Europe/Prague", 120, 340, 9, List.of()
        );
        when(airportFacade.addWaitingPassengers(1, 4)).thenReturn(updatedAirport);

        String responseJson = mockMvc.perform(patch("/api/airports/{id}/waiting-passengers/add", 1)
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .param("n", "4")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        AirportDto response = ObjectConverter.convertJsonToObject(responseJson, AirportDto.class);

        assertThat(response).isEqualTo(updatedAirport);
    }

    @Test
    void addWaitingPassengers_negativeAmount_returnsBadRequest() throws Exception {
        String responseJson = mockMvc.perform(patch("/api/airports/{id}/waiting-passengers/add", 1)
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .param("n", "-1")
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        Map response = ObjectConverter.convertJsonToObject(responseJson, Map.class);

        assertThat(response.get("error"))
                .isEqualTo("Number of waiting passengers to add must not be negative");
        verifyNoInteractions(airportFacade);
    }

    @Test
    void resetWaitingPassengers_existingId_returnsOkWithUpdatedAirport() throws Exception {
        AirportDto updatedAirport = new AirportDto(
                1, "Czech Republic", "Brno", "BRQ", "Europe/Prague", 120, 340, 0, List.of()
        );
        when(airportFacade.resetWaitingPassengers(1)).thenReturn(updatedAirport);

        String responseJson = mockMvc.perform(patch("/api/airports/{id}/waiting-passengers/reset", 1)
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        AirportDto response = ObjectConverter.convertJsonToObject(responseJson, AirportDto.class);

        assertThat(response).isEqualTo(updatedAirport);
    }
}
