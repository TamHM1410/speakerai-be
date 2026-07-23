package com.speakerAi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
//@PropertySource(value = "classpath:translate-config.yml", factory = YamlPropertySourceFactory.class)
public class TranslateConfig {

    @Bean
    public RestClient libreTranslateRestClient(
            RestClient.Builder builder,
            @Value("${libretranslate.base-url:http://localhost:5051}") String baseUrl
    ) {
        return builder.baseUrl(baseUrl).build();
    }

    @Bean
    public RestClient whisperRestClient(
            RestClient.Builder builder,
            @Value("${whisper.base-url:http://localhost:8000}") String baseUrl
    ) {
        return builder.baseUrl(baseUrl).build();
    }

    @Bean
    public RestClient ollamaRestClient(
            RestClient.Builder builder,
            @Value("${ollama.base-url:http://localhost:11434}") String baseUrl
    ) {
        return builder.baseUrl(baseUrl).build();
    }
}
