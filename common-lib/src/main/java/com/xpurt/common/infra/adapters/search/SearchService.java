package com.xpurt.common.infra.adapters.search;

import java.util.List;
import java.util.Map;

public interface SearchService {
    void indexJob(String jobId, Map<String, Object> document);
    void updateJob(String jobId, Map<String, Object> document);
    void deleteJob(String jobId);
    List<Map<String, Object>> searchJobs(String query, Map<String, Object> filters, int page, int size);
}

