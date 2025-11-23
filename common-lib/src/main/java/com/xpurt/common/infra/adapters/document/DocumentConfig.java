package com.xpurt.common.infra.adapters.document;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class DocumentConfig {
    private static final Logger log = LoggerFactory.getLogger(DocumentConfig.class);

    @Bean
    @Primary
    @ConditionalOnProperty(name = "document.type", havingValue = "local", matchIfMissing = true)
    public DocumentGenerationService localPdfService() {
        log.info("Configuring LocalPdfService as the document generation implementation");
        return new LocalPdfService();
    }

    // TODO: Add cloud-based implementations when ready
    // @Bean
    // @Primary
    // @ConditionalOnProperty(name = "document.type", havingValue = "docraptor")
    // public DocumentGenerationService docRaptorService() { ... }
}

