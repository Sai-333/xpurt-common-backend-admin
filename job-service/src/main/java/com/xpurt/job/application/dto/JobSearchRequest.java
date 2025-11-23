package com.xpurt.job.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobSearchRequest {
    private String query;
    private String location;
    private String remoteType;
    private Integer salaryMin;
    private Integer salaryMax;
    private List<String> skills;
    private String employmentType;
    private Integer page = 0;
    private Integer size = 20;
}

