package com.xpurt.common.infra.adapters.calendar;

import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
public class MockCalendarService implements CalendarService {
    private static final DateTimeFormatter ICS_DATE_FORMAT = 
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneId.of("UTC"));

    @Override
    public String createEvent(String title, String description, Instant startTime, Instant endTime,
                             List<String> attendees, String organizerEmail) {
        String eventId = UUID.randomUUID().toString();
        log.info("📅 MOCK Calendar event created: {} (ID: {})", title, eventId);
        log.info("   Start: {}, End: {}", startTime, endTime);
        log.info("   Organizer: {}", organizerEmail);
        log.info("   Attendees: {}", attendees);
        return eventId;
    }

    @Override
    public String generateIcsFile(String title, String description, Instant startTime, Instant endTime,
                                 List<String> attendees, String organizerEmail) {
        StringBuilder ics = new StringBuilder();
        ics.append("BEGIN:VCALENDAR\n");
        ics.append("VERSION:2.0\n");
        ics.append("PRODID:-//Xpurt Connect//Interview Scheduler//EN\n");
        ics.append("BEGIN:VEVENT\n");
        ics.append("UID:").append(UUID.randomUUID()).append("\n");
        ics.append("DTSTART:").append(ICS_DATE_FORMAT.format(startTime)).append("\n");
        ics.append("DTEND:").append(ICS_DATE_FORMAT.format(endTime)).append("\n");
        ics.append("SUMMARY:").append(title).append("\n");
        ics.append("DESCRIPTION:").append(description).append("\n");
        ics.append("ORGANIZER:MAILTO:").append(organizerEmail).append("\n");
        for (String attendee : attendees) {
            ics.append("ATTENDEE:MAILTO:").append(attendee).append("\n");
        }
        ics.append("END:VEVENT\n");
        ics.append("END:VCALENDAR\n");
        
        log.info("📄 MOCK ICS file generated for event: {}", title);
        return ics.toString();
    }

    @Override
    public List<TimeSlot> getAvailableSlots(String email, Instant startDate, Instant endDate) {
        log.info("📋 MOCK Getting available slots for {} from {} to {}", email, startDate, endDate);
        
        // Return mock available slots (every hour from 9 AM to 5 PM)
        List<TimeSlot> slots = new ArrayList<>();
        Instant current = startDate;
        while (current.isBefore(endDate)) {
            // Mock: assume all slots are available
            slots.add(TimeSlot.builder()
                    .startTime(current)
                    .endTime(current.plusSeconds(3600)) // 1 hour
                    .available(true)
                    .build());
            current = current.plusSeconds(3600);
        }
        
        log.info("   Found {} available slots", slots.size());
        return slots;
    }
}

