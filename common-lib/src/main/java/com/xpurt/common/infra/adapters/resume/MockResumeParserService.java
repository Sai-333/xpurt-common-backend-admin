package com.xpurt.common.infra.adapters.resume;

import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class MockResumeParserService implements ResumeParserService {

    @Override
    public ParsedResume parseResume(InputStream resumeFile, String fileName, String contentType) {
        log.info("📄 MOCK Resume parsing for file: {} (type: {})", fileName, contentType);
        
        // Return mock parsed data - in real implementation, this would parse the actual file
        // For development, you can manually set profile data or use sample data
        
        List<Map<String, Object>> mockExperiences = new ArrayList<>();
        Map<String, Object> exp1 = new HashMap<>();
        exp1.put("company", "Sample Company");
        exp1.put("title", "Software Engineer");
        exp1.put("startDate", "2020-01");
        exp1.put("endDate", "2022-12");
        mockExperiences.add(exp1);
        
        List<Map<String, Object>> mockEducation = new ArrayList<>();
        Map<String, Object> edu1 = new HashMap<>();
        edu1.put("institution", "Sample University");
        edu1.put("degree", "Bachelor of Science");
        edu1.put("field", "Computer Science");
        mockEducation.add(edu1);
        
        Map<String, Object> rawData = new HashMap<>();
        rawData.put("experiences", mockExperiences);
        rawData.put("education", mockEducation);
        rawData.put("skills", List.of("Java", "Spring Boot", "PostgreSQL"));
        
        return ParsedResume.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .location("San Francisco, CA")
                .summary("Experienced software engineer with expertise in Java and Spring Boot")
                .skills(List.of("Java", "Spring Boot", "PostgreSQL", "Docker", "Kubernetes"))
                .rawData(rawData)
                .build();
    }
}

