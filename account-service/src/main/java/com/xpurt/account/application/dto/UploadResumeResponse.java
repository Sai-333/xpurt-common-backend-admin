package com.xpurt.account.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResumeResponse {
    private String resumeUrl;
    private Map<String, Object> resumeParsed;
}

