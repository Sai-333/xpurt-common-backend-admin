package com.xpurt.common.infra.adapters.resume;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParsedResume {
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String location;
    private String summary;
    private List<Experience> experiences;
    private List<Education> education;
    private List<String> skills;
    private Map<String, Object> rawData; // Store full parsed JSON
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
    class Experience {
    private String company;
    private String title;
    private String startDate;
    private String endDate;
    private String description;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
    class Education {
    private String institution;
    private String degree;
    private String field;
    private String startDate;
    private String endDate;
}

