package com.example.resumeuploader.service;

import java.io.IOException;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.resumeuploader.model.User;

/**
 * Service to interact with Supabase for authentication.
 */
@Service
public class SupabaseAuthService {

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.anon-key}")
    private String supabaseAnonKey;

    /**
     * Registers a new user in Supabase.
     *
     * @param user The user to register.
     * @return true if registration is successful, false otherwise.
     */
    public boolean signUp(User user) {
        String url = supabaseUrl + "/auth/v1/signup";
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost request = new HttpPost(url);

            // Set headers
            request.setHeader("apikey", supabaseAnonKey);
            request.setHeader("Content-Type", "application/json");

            // Set request body
            JSONObject json = new JSONObject();
            json.put("email", user.getEmail());
            json.put("password", user.getPassword());
            request.setEntity(new StringEntity(json.toString()));

            // Execute request
            return httpClient.execute(request, (ClassicHttpResponse response) -> {
                int statusCode = response.getCode();
                String responseBody = EntityUtils.toString(response.getEntity());
                System.out.println("Signup Status Code: " + statusCode);
                System.out.println("Signup Response: " + responseBody);

                // Supabase returns 201 for successful signup
                return statusCode == 200 || statusCode == 201;
            });
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Logs a user in using Supabase.
     *
     * @param user The user credentials.
     * @return true if login is successful, false otherwise.
     */
    public boolean signIn(User user) {
        String url = supabaseUrl + "/auth/v1/token?grant_type=password";
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost request = new HttpPost(url);

            // Set headers
            request.setHeader("apikey", supabaseAnonKey);
            request.setHeader("Content-Type", "application/json");

            // Set request body
            JSONObject json = new JSONObject();
            json.put("email", user.getEmail());
            json.put("password", user.getPassword());
            request.setEntity(new StringEntity(json.toString()));

            // Execute request
            return httpClient.execute(request, (ClassicHttpResponse response) -> {
                int statusCode = response.getCode();
                String responseBody = EntityUtils.toString(response.getEntity());
                System.out.println("Login Status Code: " + statusCode);
                System.out.println("Login Response: " + responseBody);

                return statusCode == 200;
            });
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
