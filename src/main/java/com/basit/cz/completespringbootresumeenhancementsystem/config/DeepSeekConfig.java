package com.basit.cz.completespringbootresumeenhancementsystem.config;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;


@Configuration
@ConfigurationProperties(prefix = "deepseek.api")
@Validated
public class DeepSeekConfig {

    @NotEmpty(message = "DeepSeek API URL must be configured")
    @Pattern(regexp = "^https://.*", message = "DeepSeek API URL must be a valid HTTPS URL")
    private String url = "https://openrouter.ai/api/v1/chat/completions";

    @NotEmpty(message = "DeepSeek API key must be configured")
    private String key;

    @NotEmpty(message = "DeepSeek model must be configured")
    private String model = "deepseek/deepseek-r1-0528-qwen3-8b";

    private boolean testMode = false;

    // Getters and setters
    public String getUrl() {
        return url != null ? url : "https://openrouter.ai/api/v1/chat/completions";
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getModel() {
        return model != null ? model : "deepseek-chat";
    }

    public void setModel(String model) {
        this.model = model;
    }

    public boolean isTestMode() {
        return testMode;
    }

    public void setTestMode(boolean testMode) {
        this.testMode = testMode;
    }
};
