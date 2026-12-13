package com.eventbooking.config;

import com.eventbooking.event.Event;
import com.eventbooking.event.EventRepository;
import com.eventbooking.user.Role;
import com.eventbooking.user.User;
import com.eventbooking.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           EventRepository eventRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@eventbooking.com")) {
            User admin = new User();
            admin.setName("System Admin");
            admin.setEmail("admin@eventbooking.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }

        if (eventRepository.count() == 0) {
            Event e1 = new Event();
            e1.setEventCode("EVT-2026-01");
            e1.setName("Bengaluru Tech Summit 2026");
            e1.setVenue("BIEC, Bengaluru");
            e1.setCategory("Conference");
            e1.setDateTime(LocalDateTime.now().plusDays(10));
            e1.setTicketPrice(new BigDecimal("1499.00"));
            e1.setSeatsAvailable(120);
            eventRepository.save(e1);

            Event e2 = new Event();
            e2.setEventCode("EVT-2026-02");
            e2.setName("Indie Music & Acoustic Night");
            e2.setVenue("Indiranagar Arena, Bengaluru");
            e2.setCategory("Concert");
            e2.setDateTime(LocalDateTime.now().plusDays(5));
            e2.setTicketPrice(new BigDecimal("799.00"));
            e2.setSeatsAvailable(50);
            eventRepository.save(e2);
        }
    }
}
