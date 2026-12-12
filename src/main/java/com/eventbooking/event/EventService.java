package com.eventbooking.event;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public Event createEvent(Event event) {
        if (event.getEventCode() == null || event.getEventCode().isBlank()) {
            throw new IllegalArgumentException("Event code cannot be blank");
        }
        if (eventRepository.existsByEventCode(event.getEventCode().trim())) {
            throw new IllegalArgumentException("Event code already exists: " + event.getEventCode());
        }
        event.setEventCode(event.getEventCode().trim());
        return eventRepository.save(event);
    }

    public List<Event> getUpcomingEvents() {
        return eventRepository.findByDateTimeAfterOrderByDateTimeAsc(LocalDateTime.now());
    }

    public Event updateEvent(Long id, Event updatedEvent) {
        Event existing = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found with id: " + id));

        if (updatedEvent.getEventCode() == null || updatedEvent.getEventCode().isBlank()) {
            throw new IllegalArgumentException("Event code cannot be blank");
        }

        String trimmedCode = updatedEvent.getEventCode().trim();
        if (eventRepository.existsByEventCodeAndIdNot(trimmedCode, id)) {
            throw new IllegalArgumentException("Event code already exists: " + trimmedCode);
        }

        existing.setEventCode(trimmedCode);
        existing.setName(updatedEvent.getName());
        existing.setVenue(updatedEvent.getVenue());
        existing.setCategory(updatedEvent.getCategory());
        existing.setDateTime(updatedEvent.getDateTime());
        existing.setTicketPrice(updatedEvent.getTicketPrice());
        existing.setSeatsAvailable(updatedEvent.getSeatsAvailable());

        return eventRepository.save(existing);
    }

    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new IllegalArgumentException("Event not found with id: " + id);
        }
        eventRepository.deleteById(id);
    }

    public Event addSeats(Long id, int seats) {
        if (seats <= 0) {
            throw new IllegalArgumentException("Seats to add must be at least 1");
        }
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found with id: " + id));

        event.setSeatsAvailable(event.getSeatsAvailable() + seats);
        return eventRepository.save(event);
    }

    public List<Event> searchEvents(String name, String venue, String category,
                                    LocalDateTime startDate, LocalDateTime endDate,
                                    BigDecimal minPrice, BigDecimal maxPrice) {
        Specification<Event> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%"));
            }
            if (venue != null && !venue.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("venue")), "%" + venue.trim().toLowerCase() + "%"));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dateTime"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dateTime"), endDate));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("ticketPrice"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("ticketPrice"), maxPrice));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return eventRepository.findAll(spec);
    }
}
