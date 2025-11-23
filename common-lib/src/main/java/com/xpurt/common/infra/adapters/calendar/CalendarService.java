package com.xpurt.common.infra.adapters.calendar;

import java.time.Instant;
import java.util.List;

public interface CalendarService {
    String createEvent(String title, String description, Instant startTime, Instant endTime, 
                      List<String> attendees, String organizerEmail);
    String generateIcsFile(String title, String description, Instant startTime, Instant endTime,
                           List<String> attendees, String organizerEmail);
    List<TimeSlot> getAvailableSlots(String email, Instant startDate, Instant endDate);
}

