package cz.muni.fi.pa165.planeservice;

import cz.muni.fi.pa165.planeservice.application.messaging.PlaneEventPublisher;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import cz.muni.fi.pa165.planeservice.infrastructure.persistence.PlaneJpaRepository;
import cz.muni.fi.pa165.planeservice.infrastructure.persistence.PlaneModelJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest(properties = {"spring.jms.listener.auto-startup=false"})
@AutoConfigureMockMvc
@AutoConfigureJsonTesters
class PlaneIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlaneModelJpaRepository planeModelJpaRepository;

    @Autowired
    private PlaneJpaRepository planeJpaRepository;

    @MockitoBean
    private PlaneEventPublisher eventPublisher;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private PlaneModel model;

    @BeforeEach
    void setUp() {
        planeJpaRepository.deleteAll();
        planeModelJpaRepository.deleteAll();

        model = planeModelJpaRepository.save(
                new PlaneModel(null, "Boeing", "737-800", 189, 5400, 840));
    }

    private int createPlane(String registrationCode) throws Exception {
        String response = mockMvc.perform(post("/api/planes")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationCode": "%s",
                                  "modelId": %d
                                }
                                """.formatted(registrationCode, model.getId())))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return com.fasterxml.jackson.databind.ObjectMapper
                .class.getDeclaredConstructor().newInstance()
                .readTree(response).get("id").asInt();
    }

    @Test
    void createPlane_thenGetById() throws Exception {
        String response = mockMvc.perform(post("/api/planes")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationCode": "OK-ABC",
                                  "modelId": %d
                                }
                                """.formatted(model.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registrationCode").value("OK-ABC"))
                .andExpect(jsonPath("$.model.manufacturer").value("Boeing"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(response).get("id").asInt();

        mockMvc.perform(get("/api/planes/" + id)
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.registrationCode").value("OK-ABC"));
    }

    @Test
    void getAll_returnsCreatedPlanes() throws Exception {
        createPlane("OK-001");
        createPlane("OK-002");

        mockMvc.perform(get("/api/planes")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updatePlane() throws Exception {
        int id = createPlane("OK-OLD");

        PlaneModel airbus = planeModelJpaRepository.save(
                new PlaneModel(null, "Airbus", "A320", 180, 6100, 830));

        mockMvc.perform(put("/api/planes/" + id)
                        .with(jwt().jwt(token -> token.claim("scope", "test_write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationCode": "OK-UPD",
                                  "modelId": %d
                                }
                                """.formatted(airbus.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationCode").value("OK-UPD"))
                .andExpect(jsonPath("$.model.manufacturer").value("Airbus"));
    }

    @Test
    void deletePlane() throws Exception {
        int id = createPlane("OK-DEL");

        mockMvc.perform(delete("/api/planes/" + id)
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/planes/" + id)
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void takeOff_thenLanded() throws Exception {
        int id = createPlane("OK-FLY");

        mockMvc.perform(post("/api/planes/" + id + "/take-off")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_USE"));

        mockMvc.perform(post("/api/planes/" + id + "/landed")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isOk());
    }

    @Test
    void takeOff_alreadyInUse_shouldFail() throws Exception {
        int id = createPlane("OK-DUP");

        mockMvc.perform(post("/api/planes/" + id + "/take-off")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/planes/" + id + "/take-off")
                        .with(jwt().jwt(token -> token.claim("scope", "test_write"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void canReach() throws Exception {
        int id = createPlane("OK-RNG");

        mockMvc.perform(get("/api/planes/" + id + "/can-reach")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read")))
                        .param("distanceKm", "3000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canReach").value(true))
                .andExpect(jsonPath("$.rangeKm").value(5400));

        mockMvc.perform(get("/api/planes/" + id + "/can-reach")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read")))
                        .param("distanceKm", "9999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canReach").value(false));
    }

    @Test
    void getNonExistingPlane_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/planes/999999")
                        .with(jwt().jwt(token -> token.claim("scope", "test_read"))))
                .andExpect(status().isNotFound());
    }
}
