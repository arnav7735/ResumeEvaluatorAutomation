package com.example.resumeuploader.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.resumeuploader.service.WebhookService;

/**
 * Controller to handle resume uploads.
 */
@Controller
@RequestMapping("/resume")
public class ResumeController {

    private final WebhookService webhookService;

    public ResumeController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @GetMapping("/upload")
    public String showUploadForm() {
        return "upload";
    }

    @PostMapping("/upload")
    public String handleFileUpload(@RequestParam("file") MultipartFile file, Model model) {
        if (file.isEmpty()) {
            model.addAttribute("message", "Please select a file to upload.");
            return "upload";
        }

        boolean success = webhookService.sendToWebhook(file);

        if (success) {
            model.addAttribute("message", "Resume uploaded successfully! It is now being evaluated.");
        } else {
            model.addAttribute("message", "File upload failed. Please try again.");
        }

        return "upload";
    }
}
