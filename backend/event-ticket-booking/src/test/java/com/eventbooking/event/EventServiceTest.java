package com.eventbooking.event;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    @Test
    void shouldCreateEventWhenEventCodeIsUnique() {
        Event event = new Event();
        event.setEventCode("EVT-101");
        event.setName("Rock Concert");
        event.setVenue("Bengaluru Arena");
        event.setCategory("Concert");
        event.setDateTime(LocalDateTime.now().plusDays(5));
        event.setTicketPrice(new BigDecimal("1500.00"));
        event.setSeatsAvailable(100);

        when(eventRepository.existsByEventCode("EVT-101")).thenReturn(false);
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        Event created = eventService.createEvent(event);

        assertNotNull(created);
        assertEquals("EVT-101", created.getEventCode());
        verify(eventRepository).save(event);
    }

    @Test
    void shouldRejectCreateEventWhenEventCodeAlreadyExists() {
        Event event = new Event();
        event.setEventCode("EVT-101");

        when(eventRepository.existsByEventCode("EVT-101")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> eventService.createEvent(event));
        verify(eventRepository, never()).save(any());
    }

    @Test
    void shouldRejectUpdateEventWhenNewEventCodeAlreadyExistsForAnotherEvent() {
        Event existing = new Event();
        existing.setId(1L);
        existing.setEventCode("EVT-101");

        Event updateReq = new Event();
        updateReq.setEventCode("EVT-102");

        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(eventRepository.existsByEventCodeAndIdNot("EVT-102", 1L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> eventService.updateEvent(1L, updateReq));
        verify(eventRepository, never()).save(any());
    }

    @Test
    void shouldReturnOnlyUpcomingEvents() {
        Event upcoming = new Event();
        upcoming.setEventCode("EVT-202");
        upcoming.setDateTime(LocalDateTime.now().plusDays(2));

        when(eventRepository.findByDateTimeAfterOrderByDateTimeAsc(any(LocalDateTime.class)))
                .thenReturn(List.of(upcoming));

        List<Event> result = eventService.getUpcomingEvents();

        assertEquals(1, result.size());
        assertEquals("EVT-202", result.get(0).getEventCode());
    }

    @Test
    void shouldAddSeatsToExistingEvent() {
        Event event = new Event();
        event.setId(1L);
        event.setSeatsAvailable(50);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        Event updated = eventService.addSeats(1L, 30);

        assertEquals(80, updated.getSeatsAvailable());
    }

    @Test
    void shouldRejectAddingZeroOrNegativeSeats() {
        assertThrows(IllegalArgumentException.class, () -> eventService.addSeats(1L, 0));
        assertThrows(IllegalArgumentException.class, () -> eventService.addSeats(1L, -10));
    }
}
