package com.basit.cz.completespringbootresumeenhancementsystem.controller;

import com.basit.cz.completespringbootresumeenhancementsystem.config.DeepSeekConfig;
import com.basit.cz.completespringbootresumeenhancementsystem.dto.EnhancedResumeResponse;
import com.basit.cz.completespringbootresumeenhancementsystem.service.DeepSeekService;
import com.basit.cz.completespringbootresumeenhancementsystem.service.DocumentParserService;
import com.basit.cz.completespringbootresumeenhancementsystem.service.PdfGeneratorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
public class ResumeApiController {

    private static final Logger logger = LoggerFactory.getLogger(ResumeApiController.class);

    @Autowired
    private DocumentParserService documentParserService;

    @Autowired
    private DeepSeekService deepSeekService;

    @Autowired
    private PdfGeneratorService pdfGeneratorService;

    @Autowired
    private DeepSeekConfig deepSeekConfig;

    @GetMapping("/config-status")
    public ResponseEntity<?> getConfigStatus() {
        Map<String, Object> status = new HashMap<>();

        try {
            boolean urlConfigured = deepSeekConfig.getUrl() != null && !deepSeekConfig.getUrl().isEmpty();
            boolean keyConfigured = deepSeekConfig.getKey() != null &&
                    !deepSeekConfig.getKey().isEmpty() &&
                    !deepSeekConfig.getKey().equals("sk-your-api-key-here");
            boolean modelConfigured = deepSeekConfig.getModel() != null && !deepSeekConfig.getModel().isEmpty();

            status.put("url_configured", urlConfigured);
            status.put("key_configured", keyConfigured);
            status.put("model_configured", modelConfigured);
            status.put("url", urlConfigured ? deepSeekConfig.getUrl() : "Not configured");
            status.put("model", modelConfigured ? deepSeekConfig.getModel() : "Not configured");
            status.put("key_status", keyConfigured ? "Configured" : "Missing or default value");
            status.put("overall_status", urlConfigured && keyConfigured && modelConfigured ? "Ready" : "Configuration needed");

            return ResponseEntity.ok(status);
        } catch (Exception e) {
            status.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(status);
        }
    }

    @PostMapping("/enhance")
    public ResponseEntity<?> enhanceResume(
            @RequestParam("resume") MultipartFile resumeFile,
            @RequestParam("jobDescription") String jobDescription) {

        Map<String, Object> response = new HashMap<>();

        try {
            logger.info("Starting resume enhancement process");

            // Check configuration first
            if (deepSeekConfig.getKey() == null || deepSeekConfig.getKey().isEmpty() ||
                    deepSeekConfig.getKey().equals("sk-your-api-key-here")) {
                response.put("success", false);
                response.put("message", "DeepSeek API key is not configured. Please set the DEEPSEEK_API_KEY environment variable.");
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
            }

            // Validate file
            if (!documentParserService.isValidResumeFile(resumeFile)) {
                response.put("success", false);
                response.put("message", "Invalid file format. Please upload PDF, DOC, DOCX, or TXT files only.");
                return ResponseEntity.badRequest().body(response);
            }

            // Extract text from resume
            logger.info("Extracting text from resume file: {}", resumeFile.getOriginalFilename());
            String resumeText = documentParserService.extractTextFromFile(resumeFile);

            if (resumeText == null || resumeText.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Could not extract text from the resume file. Please ensure the file is not corrupted.");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("Extracted {} characters from resume", resumeText.length());

            // Enhance resume using DeepSeek
            logger.info("Sending resume to DeepSeek for enhancement");
            EnhancedResumeResponse enhancedResume = deepSeekService.enhanceResume(resumeText, jobDescription);

            response.put("success", true);
            response.put("data", enhancedResume);
            logger.info("Resume enhancement completed successfully");
            return ResponseEntity.ok(response);

        } catch (IOException e) {
            logger.error("Error processing resume file", e);
            response.put("success", false);
            response.put("message", "Error processing resume file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        } catch (IllegalStateException e) {
            logger.error("Configuration error", e);
            response.put("success", false);
            response.put("message", "Configuration error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        } catch (Exception e) {
            logger.error("Unexpected error during resume enhancement", e);
            response.put("success", false);
            response.put("message", "Error enhancing resume: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/generate-pdf")
    public ResponseEntity<?> generatePdfFromJson(@RequestBody EnhancedResumeResponse resumeData) {
        try {
            logger.info("Generating PDF from resume data");
            byte[] pdfBytes = pdfGeneratorService.generateResumePdf(resumeData);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "enhanced_resume.pdf");
            headers.setContentLength(pdfBytes.length);

            logger.info("PDF generated successfully, size: {} bytes", pdfBytes.length);
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Error generating PDF", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error generating PDF: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
