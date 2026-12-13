package com.eventbooking.booking;

import com.eventbooking.event.Event;
import com.eventbooking.event.EventRepository;
import com.eventbooking.user.User;
import com.eventbooking.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository,
                          EventRepository eventRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Booking bookTickets(Long eventId, int tickets, String userEmail) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found with id: " + eventId));

        if (!event.getDateTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book tickets for a past event");
        }

        if (tickets < 1) {
            throw new IllegalArgumentException("Ticket count must be at least 1");
        }

        if (tickets > event.getSeatsAvailable()) {
            throw new IllegalArgumentException("Not enough seats available");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));

        event.setSeatsAvailable(event.getSeatsAvailable() - tickets);
        eventRepository.save(event);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTickets(tickets);
        booking.setTotalPrice(event.getTicketPrice().multiply(BigDecimal.valueOf(tickets)));
        booking.setBookedAt(LocalDateTime.now());
        booking.setStatus(BookingStatus.CONFIRMED);

        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(String userEmail) {
        return bookingRepository.findByUserEmailOrderByBookedAtDesc(userEmail);
    }

    @Transactional
    public Booking cancelBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with id: " + bookingId));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new SecurityException("You are not authorized to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Booking is already cancelled");
        }

        Event event = booking.getEvent();
        if (!event.getDateTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot cancel booking after the event has started");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        event.setSeatsAvailable(event.getSeatsAvailable() + booking.getTickets());
        eventRepository.save(event);

        return bookingRepository.save(booking);
    }
}
