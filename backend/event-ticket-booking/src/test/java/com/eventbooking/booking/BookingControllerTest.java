package com.eventbooking.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BookingControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private BookingService bookingService;

    @InjectMocks
    private BookingController bookingController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bookingController).build();
    }

    @Test
    void shouldBookTicketsAndReturn201() throws Exception {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setTickets(2);
        booking.setTotalPrice(new BigDecimal("1000.00"));
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingService.bookTickets(eq(5L), eq(2), eq("raj@example.com")))
                .thenReturn(booking);

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken("raj@example.com", null, List.of());

        mockMvc.perform(post("/api/events/5/book")
                        .principal(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("tickets", 2))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tickets").value(2))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void shouldReturnLoggedInUserBookings() throws Exception {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingService.getUserBookings("raj@example.com")).thenReturn(List.of(booking));

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken("raj@example.com", null, List.of());

        mockMvc.perform(get("/api/bookings/me").principal(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void shouldCancelBookingAndReturn200() throws Exception {
        Booking cancelled = new Booking();
        cancelled.setId(1L);
        cancelled.setStatus(BookingStatus.CANCELLED);

        when(bookingService.cancelBooking(1L, "raj@example.com")).thenReturn(cancelled);

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken("raj@example.com", null, List.of());

        mockMvc.perform(post("/api/bookings/1/cancel").principal(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}
