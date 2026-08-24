package com.convergeNG.user_service.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class HttpClientConfig {
    
    @Autowired
    private ThirdPartyApiConfig apiConfig;
    
    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(apiConfig.getConnectionTimeout());
        factory.setReadTimeout(apiConfig.getReadTimeout());
        
        return new RestTemplate(factory);
    }
}
