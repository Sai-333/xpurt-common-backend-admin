package com.xpurt.common.infra.adapters.resume;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Slf4j
@Configuration
public class ResumeParserConfig {

    @Bean
    @Primary
    @ConditionalOnProperty(name = "resume.parser.type", havingValue = "mock", matchIfMissing = true)
    public ResumeParserService mockResumeParserService() {
        log.info("Configuring MockResumeParserService as the resume parser (returns sample data)");
        return new MockResumeParserService();
    }

    // TODO: Add real implementations when ready
    // @Bean
    // @Primary
    // @ConditionalOnProperty(name = "resume.parser.type", havingValue = "affinda")
    // public ResumeParserService affindaResumeParserService() { ... }
}

