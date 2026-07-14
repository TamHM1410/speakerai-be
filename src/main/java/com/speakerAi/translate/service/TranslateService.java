package com.speakerAi.translate.service;

import com.speakerAi.translate.dto.request.TranslateRequest;
import com.speakerAi.translate.dto.response.TranslateResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class TranslateService {

    private final RestClient restClient;

    @Value("${libretranslate.api-key:}")
    private String apiKey;

    public TranslateService(
            @Qualifier("libreTranslateRestClient") RestClient restClient
    ) {
        this.restClient = restClient;
    }

    public TranslateResponse translate(TranslateRequest request) {
        Map<String, Object> body = Map.of(
                "q", request.text(),
                "source", request.source(),
                "target", request.target(),
                "format", "text",
                "api_key", apiKey == null ? "" : apiKey
        );

        LibreTranslateResponse response = restClient.post()
                .uri("http://localhost:5001/translate")
                .body(body)
                .retrieve()
                .body(LibreTranslateResponse.class);

        if (response == null || response.translatedText() == null) {
            throw new IllegalStateException("LibreTranslate returned an empty response");
        }

        return new TranslateResponse(
                response.translatedText(),
                request.source(),
                request.target()
        );
    }

    public record LibreTranslateResponse(String translatedText) {
    }
}