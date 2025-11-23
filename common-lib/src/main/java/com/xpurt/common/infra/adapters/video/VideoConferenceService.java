package com.xpurt.common.infra.adapters.video;

import java.time.Instant;
import java.util.UUID;

public interface VideoConferenceService {
    MeetingDetails createMeeting(String title, Instant startTime, int durationMinutes);
    String generateJoinUrl(String meetingId, String participantEmail);
    void deleteMeeting(String meetingId);
}

