package cz.muni.fi.pa165.flightservice.unitTests;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import cz.muni.fi.pa165.flightservice.application.service.FlightService;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.flightservice.presentation.FlightController;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FlightController.class)
class FlightControllerTest {

	@Autowired
	private MockMvc mockMvc;

	private final ObjectMapper objectMapper = new ObjectMapper()
			.registerModule(new JavaTimeModule())
			.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

	@MockitoBean
	private FlightService flightService;

	@Test
	void get_filterProvided_bindsFilterAndReturnsFlights() throws Exception {
		// Arrange
		when(flightService.get(any(SearchFilter.class))).thenReturn(List.of(FlightTestData.dto()));

		// Act + Assert
		mockMvc.perform(get("/api/flights")
						.queryParam("aircraftID", "100")
						.queryParam("originAirportID", "1")
						.queryParam("destinationAirportID", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(42))
				.andExpect(jsonPath("$[0].gateCode").value("A10"))
				.andExpect(jsonPath("$[0].aircraftId").value(100));

		ArgumentCaptor<SearchFilter> captor = ArgumentCaptor.forClass(SearchFilter.class);
		verify(flightService).get(captor.capture());
		assertEquals(100, captor.getValue().getAircraftID());
		assertEquals(1, captor.getValue().getOriginAirportID());
		assertEquals(2, captor.getValue().getDestinationAirportID());
	}

	@Test
	void getById_flightMissing_returns404() throws Exception {
		// Arrange
		when(flightService.get(42)).thenReturn(null);

		// Act + Assert
		mockMvc.perform(get("/api/flights/42"))
				.andExpect(status().isNotFound());
	}

	@Test
	void create_validBody_returnsCreatedFlight() throws Exception {
		// Arrange
		when(flightService.create(any())).thenReturn(FlightTestData.dto());

		// Act + Assert
		mockMvc.perform(post("/api/flights")
						.contentType(APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(FlightTestData.createDto())))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(42))
				.andExpect(jsonPath("$.originId").value(1))
				.andExpect(jsonPath("$.destinationId").value(2));
	}

	@Test
	void depart_flightMissing_returns404() throws Exception {
		// Arrange
		when(flightService.depart(42)).thenReturn(null);

		// Act + Assert
		mockMvc.perform(patch("/api/flights/42/depart"))
				.andExpect(status().isNotFound());
	}

	@Test
	void create_serviceThrowsIllegalArgument_returns400() throws Exception {
		// Arrange
		when(flightService.create(any())).thenThrow(new IllegalArgumentException("bad input"));

		// Act + Assert
		mockMvc.perform(post("/api/flights")
						.contentType(APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(FlightTestData.createDto())))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$['Argument-Error:']").value("bad input"));
	}

	@Test
	void depart_serviceThrowsIllegalState_returns400() throws Exception {
		// Arrange
		when(flightService.depart(42)).thenThrow(new IllegalStateException("invalid transition"));

		// Act + Assert
		mockMvc.perform(patch("/api/flights/42/depart"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$['State-Error']").value("invalid transition"));
	}
}
