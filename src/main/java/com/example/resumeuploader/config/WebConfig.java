package com.example.resumeuploader.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configures Spring MVC settings.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Adds a view controller to redirect the root URL ("/") to the login page.
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("redirect:/auth/login");
    }
}
