package com.eventbooking.booking;

import com.eventbooking.event.Event;
import com.eventbooking.event.EventRepository;
import com.eventbooking.user.User;
import com.eventbooking.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void shouldBookTicketsDeductSeatsAndCalculateTotalPrice() {
        User user = new User();
        user.setEmail("raj@example.com");

        Event event = new Event();
        event.setId(1L);
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setSeatsAvailable(10);
        event.setDateTime(LocalDateTime.now().plusDays(3));

        when(userRepository.findByEmail("raj@example.com")).thenReturn(Optional.of(user));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking booking = bookingService.bookTickets(1L, 3, "raj@example.com");

        assertNotNull(booking);
        assertEquals(3, booking.getTickets());
        assertEquals(new BigDecimal("1500.00"), booking.getTotalPrice());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(7, event.getSeatsAvailable());
        verify(eventRepository).save(event);
    }

    @Test
    void shouldRejectBookingWhenTicketsLessThanOneOrExceedsAvailableSeats() {
        Event event = new Event();
        event.setId(1L);
        event.setSeatsAvailable(5);
        event.setDateTime(LocalDateTime.now().plusDays(3));

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        assertThrows(IllegalArgumentException.class, () ->
                bookingService.bookTickets(1L, 0, "raj@example.com"));
        assertThrows(IllegalArgumentException.class, () ->
                bookingService.bookTickets(1L, 6, "raj@example.com"));

        assertEquals(5, event.getSeatsAvailable());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldRejectBookingForPastEvent() {
        Event pastEvent = new Event();
        pastEvent.setId(1L);
        pastEvent.setSeatsAvailable(20);
        pastEvent.setDateTime(LocalDateTime.now().minusHours(2));

        when(eventRepository.findById(1L)).thenReturn(Optional.of(pastEvent));

        assertThrows(IllegalArgumentException.class, () ->
                bookingService.bookTickets(1L, 2, "raj@example.com"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldCancelBookingRestoreSeatsAndMarkCancelled() {
        User user = new User();
        user.setEmail("raj@example.com");

        Event event = new Event();
        event.setSeatsAvailable(8);
        event.setDateTime(LocalDateTime.now().plusDays(2));

        Booking booking = new Booking();
        booking.setId(10L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTickets(2);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking cancelled = bookingService.cancelBooking(10L, "raj@example.com");

        assertEquals(BookingStatus.CANCELLED, cancelled.getStatus());
        assertEquals(10, event.getSeatsAvailable());
    }

    @Test
    void shouldRejectCancellationByDifferentUserOrPastEventOrAlreadyCancelled() {
        User owner = new User();
        owner.setEmail("owner@example.com");

        Event futureEvent = new Event();
        futureEvent.setDateTime(LocalDateTime.now().plusDays(1));

        Booking booking = new Booking();
        booking.setId(10L);
        booking.setUser(owner);
        booking.setEvent(futureEvent);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));

        assertThrows(SecurityException.class, () ->
                bookingService.cancelBooking(10L, "other@example.com"));

        booking.setStatus(BookingStatus.CANCELLED);
        assertThrows(IllegalArgumentException.class, () ->
                bookingService.cancelBooking(10L, "owner@example.com"));

        booking.setStatus(BookingStatus.CONFIRMED);
        futureEvent.setDateTime(LocalDateTime.now().minusMinutes(10));
        assertThrows(IllegalArgumentException.class, () ->
                bookingService.cancelBooking(10L, "owner@example.com"));
    }
}
