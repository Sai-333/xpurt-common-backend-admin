package com.xpurt.common.infra.adapters.document;

import java.io.OutputStream;
import java.util.Map;

public interface DocumentGenerationService {
    void generatePdf(String templateName, Map<String, Object> data, OutputStream outputStream);
    byte[] generatePdfBytes(String templateName, Map<String, Object> data);
}

