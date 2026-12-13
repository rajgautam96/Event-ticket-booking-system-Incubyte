package com.eventbooking.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EventControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private EventService eventService;

    @InjectMocks
    private EventController eventController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(eventController).build();
    }

    @Test
    void shouldCreateEventAndReturn201() throws Exception {
        Event event = new Event();
        event.setId(1L);
        event.setEventCode("EVT-101");
        event.setName("Tech Conf");
        event.setVenue("Bengaluru");
        event.setCategory("Conference");
        event.setDateTime(LocalDateTime.now().plusDays(10));
        event.setTicketPrice(new BigDecimal("999.00"));
        event.setSeatsAvailable(200);

        when(eventService.createEvent(any(Event.class))).thenReturn(event);

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(event)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventCode").value("EVT-101"));
    }

    @Test
    void shouldReturnUpcomingEventsList() throws Exception {
        Event event = new Event();
        event.setEventCode("EVT-102");
        event.setName("Jazz Night");

        when(eventService.getUpcomingEvents()).thenReturn(List.of(event));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventCode").value("EVT-102"));
    }

    @Test
    void shouldAddSeatsToEvent() throws Exception {
        Event updated = new Event();
        updated.setId(1L);
        updated.setSeatsAvailable(150);

        when(eventService.addSeats(eq(1L), eq(50))).thenReturn(updated);

        mockMvc.perform(post("/api/events/1/add-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("seats", 50))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seatsAvailable").value(150));
    }
}
