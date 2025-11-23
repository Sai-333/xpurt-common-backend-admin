package com.xpurt.common.infra.adapters.document;

import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.Map;

@Slf4j
public class LocalPdfService implements DocumentGenerationService {
    // TODO: Add dependency: com.itextpdf:itext7-core:8.x or org.apache.pdfbox:pdfbox:3.x

    @Override
    public void generatePdf(String templateName, Map<String, Object> data, OutputStream outputStream) {
        log.info("📄 Generating PDF from template: {} with data: {}", templateName, data);
        
        // TODO: Implement PDF generation using iText or PDFBox
        // For now, create a simple text-based mock PDF
        try {
            String content = String.format("Document: %s\nData: %s", templateName, data);
            outputStream.write(content.getBytes());
            log.info("✅ PDF generated successfully");
        } catch (Exception e) {
            log.error("Failed to generate PDF", e);
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    @Override
    public byte[] generatePdfBytes(String templateName, Map<String, Object> data) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        generatePdf(templateName, data, outputStream);
        return outputStream.toByteArray();
    }
}

