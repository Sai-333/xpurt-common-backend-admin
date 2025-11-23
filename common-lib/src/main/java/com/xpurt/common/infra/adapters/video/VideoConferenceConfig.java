package com.xpurt.common.infra.adapters.video;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class VideoConferenceConfig {
    private static final Logger log = LoggerFactory.getLogger(VideoConferenceConfig.class);

    @Bean
    @Primary
    @ConditionalOnProperty(name = "video.type", havingValue = "mock", matchIfMissing = true)
    public VideoConferenceService mockVideoConferenceService(
            @Value("${video.mock.base-url:http://localhost:8080/meetings}") String baseUrl) {
        log.info("Configuring MockVideoConferenceService as the video conference implementation");
        return new MockVideoConferenceService(baseUrl);
    }

    // TODO: Add real implementations when ready
    // @Bean
    // @Primary
    // @ConditionalOnProperty(name = "video.type", havingValue = "zoom")
    // public VideoConferenceService zoomVideoConferenceService() { ... }
    
    // @Bean
    // @Primary
    // @ConditionalOnProperty(name = "video.type", havingValue = "google-meet")
    // public VideoConferenceService googleMeetVideoConferenceService() { ... }
}

