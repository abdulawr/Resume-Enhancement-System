package com.basit.cz.completespringbootresumeenhancementsystem.service;

import com.basit.cz.completespringbootresumeenhancementsystem.config.DeepSeekConfig;
import com.basit.cz.completespringbootresumeenhancementsystem.dto.DeepSeekRequest;
import com.basit.cz.completespringbootresumeenhancementsystem.dto.DeepSeekResponse;
import com.basit.cz.completespringbootresumeenhancementsystem.dto.EnhancedResumeResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;

@Service
public class DeepSeekService {

    @Autowired
    private DeepSeekConfig deepSeekConfig;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public EnhancedResumeResponse enhanceResume(String resumeText, String jobDescription) {
        try {
            String prompt = createEnhancementPrompt(resumeText, jobDescription);
            DeepSeekRequest request = createRequest(prompt);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(deepSeekConfig.getKey());

            HttpEntity<DeepSeekRequest> entity = new HttpEntity<>(request, headers);

            System.out.println("----------------------- "+deepSeekConfig.getUrl());

            ResponseEntity<DeepSeekResponse> response = restTemplate.exchange(
                    deepSeekConfig.getUrl(),
                    HttpMethod.POST,
                    entity,
                    DeepSeekResponse.class
            );

            if (response.getBody() != null && !response.getBody().getChoices().isEmpty()) {
                String jsonContent = response.getBody().getChoices().get(0).getMessage().getContent();
                return parseEnhancedResume(jsonContent);
            }

            throw new RuntimeException("Empty response from DeepSeek API");

        } catch (Exception e) {
            throw new RuntimeException("Failed to enhance resume: " + e.getMessage(), e);
        }
    }

    private String createEnhancementPrompt(String resumeText, String jobDescription) {
        return String.format("""
            You are an expert resume writer and career coach. Please analyze the following resume and job description, 
            then enhance the resume to better match the job requirements while keeping it truthful and professional.

            RESUME CONTENT:
            %s

            JOB DESCRIPTION:
            %s

            Please provide your response in the following JSON format:
            {
                "personalInfo": "Enhanced personal information section",
                "summary": "Professional summary tailored to the job",
                "skills": ["skill1", "skill2", "skill3"],
                "experience": [
                    {
                        "company": "Company Name",
                        "position": "Job Title",
                        "duration": "Start - End",
                        "responsibilities": ["responsibility1", "responsibility2"]
                    }
                ],
                "education": [
                    {
                        "institution": "University Name",
                        "degree": "Degree Title",
                        "year": "Graduation Year"
                    }
                ],
                "achievements": ["achievement1", "achievement2"]
            }

            Focus on:
            1. Matching keywords from the job description
            2. Quantifying achievements where possible
            3. Emphasizing relevant experience and skills
            4. Professional language and formatting
            5. ATS-friendly content
            """, resumeText, jobDescription);
    }

    private DeepSeekRequest createRequest(String prompt) {
        DeepSeekRequest request = new DeepSeekRequest();
        request.setModel(deepSeekConfig.getModel());
        request.setMaxTokens(2000);
        request.setTemperature(0.7);
        request.setMessages(Arrays.asList(
                new DeepSeekRequest.Message("user", prompt)
        ));
        return request;
    }

    private EnhancedResumeResponse parseEnhancedResume(String jsonContent) {
        try {
            // Extract JSON from the response (in case it's wrapped in markdown)
            String cleanJson = jsonContent;
            if (jsonContent.contains("```json")) {
                cleanJson = jsonContent.substring(
                        jsonContent.indexOf("```json") + 7,
                        jsonContent.lastIndexOf("```")
                ).trim();
            }

            return objectMapper.readValue(cleanJson, EnhancedResumeResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse enhanced resume JSON: " + e.getMessage(), e);
        }
    }
}