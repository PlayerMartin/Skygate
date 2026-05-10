package cz.muni.fi.pa165.airportservice;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.messaging.AirportEventPublisher;
import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.airportservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.airportservice.infrastructure.persistence.AirportJpaRepository;
import cz.muni.fi.pa165.airportservice.presentation.rest.requests.CreateAirportRequest;
import cz.muni.fi.pa165.airportservice.presentation.rest.requests.UpdateAirportRequest;
import cz.muni.fi.pa165.airportservice.util.ObjectConverter;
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

import java.nio.charset.StandardCharsets;
import java.time.ZoneId;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = {"spring.jms.listener.auto-startup=false"})
@AutoConfigureMockMvc
class AirportIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AirportRepository airportRepository;

    @Autowired
    private AirportJpaRepository airportJpaRepository;

    @MockitoBean
    private AirportEventPublisher airportEventPublisher;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    private Airport brno;
    private Airport vienna;

    @BeforeEach
    void setUp() {
        airportJpaRepository.deleteAll();

        brno = airportRepository.create(new Airport(
                null,
                "Czech Republic",
                "Brno",
                "BRQ",
                ZoneId.of("Europe/Prague"),
                120,
                340
        ));

        vienna = airportRepository.create(new Airport(
                null,
                "Austria",
                "Vienna",
                "VIE",
                ZoneId.of("Europe/Vienna"),
                180,
                310
        ));
    }

    @Test
    void createAirport_thenGetById() throws Exception {
        CreateAirportRequest request = new CreateAirportRequest(
                "Slovakia",
                "Bratislava",
                "BTS",
                "Europe/Bratislava",
                210,
                290
        );

        String response = mockMvc.perform(post("/api/airports")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.airportCode").value("BTS"))
                .andExpect(jsonPath("$.waitingPassengerCount").value(0))
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        AirportDto created = ObjectConverter.convertJsonToObject(response, AirportDto.class);
        int id = created.id();

        mockMvc.perform(get("/api/airports/" + id)
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.city").value("Bratislava"));
    }

    @Test
    void getAll_returnsPersistedAirports() throws Exception {
        mockMvc.perform(get("/api/airports")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getById_nonExistingAirport_returns404() throws Exception {
        mockMvc.perform(get("/api/airports/999999")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Airport with id 999999 does not exist"));
    }

    @Test
    void createAirport_invalidInput_returns400() throws Exception {
        CreateAirportRequest request = new CreateAirportRequest(
                "",
                "Bratislava",
                "BTS",
                "Europe/Bratislava",
                210,
                290
        );

        mockMvc.perform(post("/api/airports")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateAirport_changesPersistedValues() throws Exception {
        UpdateAirportRequest request = new UpdateAirportRequest(
                brno.getId(),
                "Czechia",
                "Brno-Turany",
                "BRQ",
                "Europe/Prague",
                125,
                345
        );

        mockMvc.perform(put("/api/airports/" + brno.getId())
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.country").value("Czechia"))
                .andExpect(jsonPath("$.city").value("Brno-Turany"))
                .andExpect(jsonPath("$.xCoordinate").value(125));
    }

    @Test
    void getDistanceBetween_returnsComputedDistance() throws Exception {
        mockMvc.perform(get("/api/airports/distance")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read")))
                        .param("fromId", String.valueOf(brno.getId()))
                        .param("toId", String.valueOf(vienna.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fromAirportId").value(brno.getId()))
                .andExpect(jsonPath("$.toAirportId").value(vienna.getId()))
                .andExpect(jsonPath("$.distance").value(67.08203932499369));
    }

    @Test
    void getLocalTime_returnsAirportTimezone() throws Exception {
        mockMvc.perform(get("/api/airports/" + brno.getId() + "/local-time")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.airportId").value(brno.getId()))
                .andExpect(jsonPath("$.airportCode").value("BRQ"))
                .andExpect(jsonPath("$.timeZone").value("Europe/Prague"));
    }

    @Test
    void addWaitingPassengers_updatesCount() throws Exception {
        mockMvc.perform(patch("/api/airports/" + brno.getId() + "/waiting-passengers/add")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .param("n", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.waitingPassengerCount").value(4));
    }

    @Test
    void resetWaitingPassengers_setsCountToZero() throws Exception {
        mockMvc.perform(patch("/api/airports/" + brno.getId() + "/waiting-passengers/add")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .param("n", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.waitingPassengerCount").value(6));

        mockMvc.perform(patch("/api/airports/" + brno.getId() + "/waiting-passengers/reset")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.waitingPassengerCount").value(0));
    }

    @Test
    void deleteAirport_thenGetByIdReturns404() throws Exception {
        mockMvc.perform(delete("/api/airports/" + brno.getId())
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/airports/" + brno.getId())
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isNotFound());
    }
}
