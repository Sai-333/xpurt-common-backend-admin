package com.xpurt.common.infra.adapters.resume;

import java.io.InputStream;
import java.util.Map;

public interface ResumeParserService {
    ParsedResume parseResume(InputStream resumeFile, String fileName, String contentType);
}

