// config/PostmarkConfig.java
package com.wallet.notification_service.config;

import com.postmarkapp.postmark.Postmark;
import com.postmarkapp.postmark.client.ApiClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PostmarkConfig {

    @Value("${postmark.server-token}")
    private String serverToken;

    @Bean
    public ApiClient postmarkClient() {
        return Postmark.getApiClient(serverToken);
    }
}