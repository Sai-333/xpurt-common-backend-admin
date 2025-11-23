package com.xpurt.common.infra.adapters.calendar;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Slf4j
@Configuration
public class CalendarConfig {

    @Bean
    @Primary
    @ConditionalOnProperty(name = "calendar.type", havingValue = "mock", matchIfMissing = true)
    public CalendarService mockCalendarService() {
        log.info("Configuring MockCalendarService as the calendar implementation (generates ICS files)");
        return new MockCalendarService();
    }

    // TODO: Add real implementations when ready
    // @Bean
    // @Primary
    // @ConditionalOnProperty(name = "calendar.type", havingValue = "google")
    // public CalendarService googleCalendarService() { ... }
}

