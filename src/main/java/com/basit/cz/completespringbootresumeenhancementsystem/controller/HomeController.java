package com.basit.cz.completespringbootresumeenhancementsystem.controller;

import com.basit.cz.completespringbootresumeenhancementsystem.config.DeepSeekConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private DeepSeekConfig deepSeekConfig;

    @GetMapping("/")
    public String home(Model model) {
        // Add configuration status to model for display
        boolean isConfigured = deepSeekConfig.isTestMode() ||
                (deepSeekConfig.getKey() != null &&
                        !deepSeekConfig.getKey().isEmpty() &&
                        !deepSeekConfig.getKey().equals("sk-your-api-key-here"));

        model.addAttribute("isConfigured", isConfigured);
        model.addAttribute("testMode", deepSeekConfig.isTestMode());
        return "index";
    }

    @GetMapping("/upload")
    public String uploadPage(Model model) {
        // Add configuration status to model
        boolean isConfigured = deepSeekConfig.isTestMode() ||
                (deepSeekConfig.getKey() != null &&
                        !deepSeekConfig.getKey().isEmpty() &&
                        !deepSeekConfig.getKey().equals("sk-your-api-key-here"));

        model.addAttribute("isConfigured", isConfigured);
        model.addAttribute("testMode", deepSeekConfig.isTestMode());
        return "upload";
    }

    @GetMapping("/preview")
    public String previewPage() {
        return "preview";
    }

    @GetMapping("/config")
    public String configPage(Model model) {
        boolean urlConfigured = deepSeekConfig.getUrl() != null && !deepSeekConfig.getUrl().isEmpty();
        boolean keyConfigured = deepSeekConfig.getKey() != null &&
                !deepSeekConfig.getKey().isEmpty() &&
                !deepSeekConfig.getKey().equals("sk-your-api-key-here");
        boolean modelConfigured = deepSeekConfig.getModel() != null && !deepSeekConfig.getModel().isEmpty();

        model.addAttribute("urlConfigured", urlConfigured);
        model.addAttribute("keyConfigured", keyConfigured);
        model.addAttribute("modelConfigured", modelConfigured);
        model.addAttribute("testMode", deepSeekConfig.isTestMode());
        model.addAttribute("url", urlConfigured ? deepSeekConfig.getUrl() : "Not configured");
        model.addAttribute("model", modelConfigured ? deepSeekConfig.getModel() : "Not configured");
        model.addAttribute("keyStatus", keyConfigured ? "Configured" : "Missing or default value");
        model.addAttribute("overallStatus", (keyConfigured || deepSeekConfig.isTestMode()) && urlConfigured && modelConfigured ? "Ready" : "Configuration needed");

        return "config";
    }
}