package com.xpurt.common.infra.adapters.video;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingDetails {
    private String meetingId;
    private String joinUrl;
    private String hostUrl;
    private String password;
    private Instant startTime;
    private int durationMinutes;
}

