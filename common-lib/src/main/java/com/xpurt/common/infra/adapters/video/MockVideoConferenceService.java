package com.xpurt.common.infra.adapters.video;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.UUID;

public class MockVideoConferenceService implements VideoConferenceService {
    private static final Logger log = LoggerFactory.getLogger(MockVideoConferenceService.class);
    private final String baseUrl;

    public MockVideoConferenceService(String baseUrl) {
        this.baseUrl = baseUrl != null ? baseUrl : "http://localhost:8080/meetings";
    }

    @Override
    public MeetingDetails createMeeting(String title, Instant startTime, int durationMinutes) {
        String meetingId = UUID.randomUUID().toString();
        String joinUrl = String.format("%s/%s/join", baseUrl, meetingId);
        String hostUrl = String.format("%s/%s/host", baseUrl, meetingId);
        
        log.info("🎥 MOCK Video meeting created: {} (ID: {})", title, meetingId);
        log.info("   Join URL: {}", joinUrl);
        log.info("   Start: {}, Duration: {} minutes", startTime, durationMinutes);
        
        return new MeetingDetails(meetingId, joinUrl, hostUrl, "mock123", startTime, durationMinutes);
    }

    @Override
    public String generateJoinUrl(String meetingId, String participantEmail) {
        String joinUrl = String.format("%s/%s/join?email=%s", baseUrl, meetingId, participantEmail);
        log.info("🔗 MOCK Join URL generated for meeting {}: {}", meetingId, joinUrl);
        return joinUrl;
    }

    @Override
    public void deleteMeeting(String meetingId) {
        log.info("🗑️ MOCK Video meeting deleted: {}", meetingId);
    }
}

