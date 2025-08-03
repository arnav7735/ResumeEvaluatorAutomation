package com.example.resumeuploader.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.mime.ByteArrayBody;
import org.apache.hc.client5.http.entity.mime.FormBodyPart;
import org.apache.hc.client5.http.entity.mime.FormBodyPartBuilder;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


@Service
public class WebhookService {

    @Value("${n8n.webhook.url}")
    private String n8nWebhookUrl;

    public boolean sendToWebhook(MultipartFile file) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost uploadFile = new HttpPost(n8nWebhookUrl);

            // Create strict RFC-compliant multipart entity
            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.setBoundary("----WebKitFormBoundary" + System.currentTimeMillis());
            builder.setCharset(StandardCharsets.UTF_8); // Use UTF-8 instead of ISO-8859-1
            
            // Critical change: Use FormBodyPart with proper content disposition
            FormBodyPart filePart = FormBodyPartBuilder.create()
                .setName("File") // Must match exactly what n8n expects
                .setBody(new ByteArrayBody(
                    file.getBytes(),
                    ContentType.create("application/pdf"),
                    file.getOriginalFilename()
                ))
                .setField("Content-Disposition", 
                    "form-data; name=\"File\"; filename=\"" + file.getOriginalFilename() + "\"")
                .build();
            
            builder.addPart(filePart);
            
            HttpEntity multipart = builder.build();
            uploadFile.setEntity(multipart);

            // Debug output
            System.out.println("=== Sending File ===");
            System.out.println("Filename: " + file.getOriginalFilename());
            System.out.println("Size: " + file.getSize() + " bytes");
            System.out.println("Content-Type Header: " + multipart.getContentType());
            
            return httpClient.execute(uploadFile, response -> {
                int statusCode = response.getCode();
                String responseBody = EntityUtils.toString(response.getEntity());
                System.out.println("=== Response ===");
                System.out.println("Status: " + statusCode);
                System.out.println("Body: " + responseBody);
                
                if (statusCode != 200) {
                    System.err.println("Request failed. Full headers:");
                    Arrays.stream(response.getHeaders())
                        .forEach(h -> System.err.println(h.getName() + ": " + h.getValue()));
                }
                
                return statusCode == 200;
            });

        } catch (IOException e) {
            System.err.println("!!! Critical Error !!!");
            e.printStackTrace();
            return false;
        }
    }
}