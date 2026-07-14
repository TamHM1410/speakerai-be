package com.speakerAi.speech.controller;

import com.speakerAi.speech.dto.response.AudioEvaluationResponse;
import com.speakerAi.speech.service.SpeechEvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/speech")
@RequiredArgsConstructor
public class SpeechEvaluationController {

    private final SpeechEvaluationService speechEvaluationService;

    @PostMapping(value = "/evaluate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AudioEvaluationResponse> evaluate(
            @RequestParam("file") MultipartFile file,
            @RequestParam(name = "topicId", required = false) UUID topicId,
            @RequestParam(name = "includeRaw", defaultValue = "false") boolean includeRaw,
            @RequestParam(name = "language", required = false) String language,
            @RequestParam(name = "prompt", required = false) String prompt,
            @RequestParam(name = "responseFormat", required = false) String responseFormat,
            @RequestParam(name = "temperature", required = false) Double temperature,
            @RequestParam(name = "timestampGranularities", required = false) List<String> timestampGranularities,
            @RequestParam(name = "stream", required = false) Boolean stream,
            @RequestParam(name = "hotwords", required = false) String hotwords,
            @RequestParam(name = "vadFilter", required = false) Boolean vadFilter
    ) {

        AudioEvaluationResponse audioEvaluationResponse = speechEvaluationService.evaluateAudio(
                file,
                topicId,
                includeRaw,
                language,
                prompt,
                responseFormat,
                temperature,
                timestampGranularities,
                stream,
                hotwords,
                vadFilter
        );
        return ResponseEntity.ok(audioEvaluationResponse);
    }
}
