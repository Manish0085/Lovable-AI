package com.lovable.lovable_ai.config;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for Stripe payment integration.
 *
 * Initializes the Stripe API key used by the application
 * to communicate with Stripe services.
 */
@Slf4j
@Configuration
public class PaymentConfig {

    @Value("${stripe.secret}")
    private String stripeSecret;

    /**
     * Initializes the Stripe SDK with the configured API key.
     */
    @PostConstruct
    public void init() {
        if (stripeSecret == null || stripeSecret.isBlank()) {
            throw new IllegalStateException(
                    "Stripe secret key is not configured"
            );
        }

        Stripe.apiKey = stripeSecret;

        log.info("Stripe payment configuration initialized successfully");
    }
}