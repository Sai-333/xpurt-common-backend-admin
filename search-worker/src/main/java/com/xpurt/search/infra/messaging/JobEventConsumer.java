package com.xpurt.search.infra.messaging;

import com.xpurt.common.event.DomainEvent;
import com.xpurt.common.event.JobPublishedEvent;
import com.xpurt.common.infra.adapters.search.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobEventConsumer {
    private final SearchService searchService;

    @KafkaListener(topics = "job-published", groupId = "search-worker")
    public void handleJobPublished(DomainEvent event) {
        if (event instanceof JobPublishedEvent jobEvent) {
            log.info("Received JobPublishedEvent for job {}", jobEvent.getJobId());
            
            Map<String, Object> document = new HashMap<>();
            document.put("id", jobEvent.getJobId().toString());
            document.put("orgId", jobEvent.getOrgId().toString());
            document.put("title", jobEvent.getTitle());
            document.put("description", jobEvent.getDescription());
            
            searchService.indexJob(jobEvent.getJobId().toString(), document);
        }
    }

    @KafkaListener(topics = "job-updated", groupId = "search-worker")
    public void handleJobUpdated(DomainEvent event) {
        // Similar implementation for job updates
        log.info("Received JobUpdatedEvent");
    }
}

