package com.lovable.lovable_ai.config;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentConfig {


    @Value("${stripe:secret}")
    private String stripeSecret;

    @PostConstruct
    public void init() {
        Stripe.apiKey = this.stripeSecret;
    }

}
