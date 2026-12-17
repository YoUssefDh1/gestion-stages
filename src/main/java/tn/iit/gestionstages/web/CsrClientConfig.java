package tn.iit.gestionstages.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Entry point of the CSR client: Spring Boot only serves {@code index.html} automatically at the site root,
 * so {@code /app} and {@code /app/} are forwarded to the single-page application shell.
 * Everything after that is rendered in the browser from {@code /api/**} JSON (hash-based routing).
 */
@Configuration
public class CsrClientConfig implements WebMvcConfigurer {

    private static final String CSR_SHELL = "forward:/app/index.html";

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/app").setViewName(CSR_SHELL);
        registry.addViewController("/app/").setViewName(CSR_SHELL);
    }
}
