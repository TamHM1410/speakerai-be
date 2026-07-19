package com.speakerAi.speech.service;

import com.speakerAi.speech.dto.response.AudioEvaluationResponse;
import com.speakerAi.speech.dto.response.OllamaEvaluationResponse;
import com.speakerAi.speech.dto.response.WhisperTranscriptResponse;
import com.speakerAi.speech.dto.response.SpeakingActivityEvaluation;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import com.speakerAi.theory.entity.TheoryTopic;
import com.speakerAi.theory.repository.TheoryTopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SpeechEvaluationService {

    private final RestClient whisperRestClient;
    private final RestClient ollamaRestClient;
    private final TheoryTopicRepository theoryTopicRepository;

    @Value("${whisper.model:Systran/faster-whisper-base}")
    private String whisperModel;

    @Value("${ollama.model:gwen}")
    private String model;

    public SpeakingActivityEvaluation evaluateSpeakingActivity(MultipartFile file,String referenceText,List<String> criteria) {
        WhisperPayload whisper=transcribe(file,"en",referenceText,"json",0.0,null,false,null,true);
        Map<String,Object> body=Map.of("model",model,"stream",false,"messages",List.of(
                Map.of("role","system","content","Return strict JSON only with score (0-100), feedbackEnglish, feedbackVietnamese, criteriaScores. Evaluate spoken transcript against the reference and criteria."),
                Map.of("role","user","content","Reference: "+referenceText+"\nCriteria: "+criteria+"\nTranscript: "+whisper.transcript())));
        @SuppressWarnings("unchecked") Map<String,Object> response=ollamaRestClient.post().uri("/api/chat").contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(Map.class);
        if(response==null) throw new IllegalStateException("Ollama returned an empty response");
        Object message=response.get("message");Object content=message instanceof Map<?,?> map?map.get("content"):response.get("response");
        if(content==null) throw new IllegalStateException("Ollama returned no evaluation content");
        JsonObject parsed=new Gson().fromJson(content.toString(),JsonObject.class);
        BigDecimal score=parsed.get("score").getAsBigDecimal();
        if(score.compareTo(BigDecimal.ZERO)<0||score.compareTo(BigDecimal.valueOf(100))>0) throw new IllegalStateException("Invalid speaking score");
        Map<String,BigDecimal> criterionScores=new java.util.LinkedHashMap<>();
        if(parsed.has("criteriaScores")) parsed.getAsJsonObject("criteriaScores").entrySet().forEach(e->criterionScores.put(e.getKey(),e.getValue().getAsBigDecimal()));
        return SpeakingActivityEvaluation.builder().transcript(whisper.transcript()).score(score)
                .feedbackEnglish(parsed.has("feedbackEnglish")?parsed.get("feedbackEnglish").getAsString():"")
                .feedbackVietnamese(parsed.has("feedbackVietnamese")?parsed.get("feedbackVietnamese").getAsString():"")
                .criteriaScores(criterionScores).build();
    }

    public AudioEvaluationResponse evaluateAudio(
            MultipartFile file,
            UUID topicId,
            boolean includeRaw,
            String language,
            String prompt,
            String responseFormat,
            Double temperature,
            List<String> timestampGranularities,
            Boolean stream,
            String hotwords,
            Boolean vadFilter
    ) {
        TheoryTopic topic = resolveTopic(topicId);
        WhisperPayload whisperPayload = transcribe(
                file,
                language,
                prompt,
                responseFormat,
                temperature,
                timestampGranularities,
                stream,
                hotwords,
                vadFilter
        );
        OllamaPayload ollamaPayload = evaluateTranscript(whisperPayload.transcript(), topic);

        WhisperTranscriptResponse whisperResponse = includeRaw
                ? new WhisperTranscriptResponse(whisperPayload.transcript(), whisperPayload.raw())
                : null;
        OllamaEvaluationResponse ollamaResponse = includeRaw
                ? new OllamaEvaluationResponse(
                ollamaPayload.evaluationEnglish(),
                ollamaPayload.evaluationVietnamese(),
                ollamaPayload.raw()
        )
                : null;

        return new AudioEvaluationResponse(
                whisperPayload.transcript(),
                ollamaPayload.evaluationEnglish(),
                ollamaPayload.evaluationVietnamese(),
                topic.getTitle(),
                whisperResponse,
                ollamaResponse
        );
    }

    private TheoryTopic resolveTopic(UUID topicId) {
        if (topicId == null) {
            return TheoryTopic.builder()
                    .title("General English speaking")
                    .category("general")
                    .level("any")
                    .build();
        }

        return theoryTopicRepository.findById(topicId)
                .orElseThrow(() -> new IllegalArgumentException("Topic not found: " + topicId));
    }

    private WhisperPayload transcribe(
            MultipartFile file,
            String language,
            String prompt,
            String responseFormat,
            Double temperature,
            List<String> timestampGranularities,
            Boolean stream,
            String hotwords,
            Boolean vadFilter
    ) {
        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();
        bodyBuilder.part("file", new MultipartFileResource(file))
                .filename(file.getOriginalFilename() != null ? file.getOriginalFilename() : "audio");
        bodyBuilder.part("model", whisperModel);
        if (language != null && !language.isBlank()) {
            bodyBuilder.part("language", language);
        }
        if (prompt != null && !prompt.isBlank()) {
            bodyBuilder.part("prompt", prompt);
        }
        bodyBuilder.part("response_format", responseFormat != null && !responseFormat.isBlank() ? responseFormat : "json");
        if (temperature != null) {
            bodyBuilder.part("temperature", temperature);
        }
        if (timestampGranularities != null && !timestampGranularities.isEmpty()) {
            bodyBuilder.part("timestamp_granularities", timestampGranularities);
        }
        if (stream != null) {
            bodyBuilder.part("stream", stream);
        }
        if (hotwords != null && !hotwords.isBlank()) {
            bodyBuilder.part("hotwords", hotwords);
        }
        if (vadFilter != null) {
            bodyBuilder.part("vad_filter", vadFilter);
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> response = whisperRestClient.post()
                .uri("http://localhost:8000/v1/audio/transcriptions")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(bodyBuilder.build())
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException("Whisper returned an empty response");
        }

        String transcript = extractTranscript(response);
        return new WhisperPayload(transcript, response);
    }

    private OllamaPayload evaluateTranscript(String transcript, TheoryTopic topic) {
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content",
                                "You are an English speaking evaluator. Score the transcript against the given topic. Focus on relevance to topic, pronunciation, fluency, grammar, and vocabulary. Return strict JSON with keys evaluationEnglish and evaluationVietnamese."
                        ),
                        Map.of(
                                "role", "user",
                                "content",
                                """
                                        Topic title: %s
                                        Topic category: %s
                                        Topic level: %s
                                        
                                        Evaluate this transcript by the topic above and return JSON only:
                                        %s
                                        """.formatted(topic.getTitle(), topic.getCategory(), topic.getLevel(), transcript)
                        )
                ),
                "stream", false
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> response = ollamaRestClient.post()
                .uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException("Ollama returned an empty response");
        }

        return extractEvaluation(response);
    }

    private String extractTranscript(Map<String, Object> response) {
        Object transcript = firstNonNull(response, "text", "transcript", "result", "message");
        return transcript != null ? transcript.toString() : response.toString();
    }

    private OllamaPayload extractEvaluation(Map<String, Object> response) {
        Object message = response.get("message");
        if (message instanceof Map<?, ?> messageMap) {
            Object content = messageMap.get("content");
            if (content != null) {
                return parseEvaluationContent(content.toString(), response);
            }
        }

        Object eval = firstNonNull(response, "response", "content", "output");
        return eval != null ? parseEvaluationContent(eval.toString(), response) : parseEvaluationContent(response.toString(), response);
    }

    private OllamaPayload parseEvaluationContent(String content, Map<String, Object> raw) {
        String english = content;
        String vietnamese = content;

        Object parsed = tryParseJson(content);
        if (parsed instanceof Map<?, ?> map) {
            Object englishValue = map.get("evaluationEnglish");
            Object vietnameseValue = map.get("evaluationVietnamese");
            if (englishValue != null) {
                english = englishValue.toString();
            }
            if (vietnameseValue != null) {
                vietnamese = vietnameseValue.toString();
            }
        }

        return new OllamaPayload(english, vietnamese, raw);
    }

    private Object tryParseJson(String content) {
        try {
            return new com.google.gson.Gson().fromJson(content, Map.class);
        } catch (Exception ex) {
            return null;
        }
    }

    private Object firstNonNull(Map<String, Object> map, String... keys) {
        for (String key : keys) {
            Object value = map.get(key);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private record WhisperPayload(String transcript, Map<String, Object> raw) {
    }

    private record OllamaPayload(String evaluationEnglish, String evaluationVietnamese, Map<String, Object> raw) {
    }

    private static final class MultipartFileResource extends ByteArrayResource {
        private final String filename;

        private MultipartFileResource(MultipartFile file) {
            super(readBytes(file));
            this.filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "audio";
        }

        @Override
        public String getFilename() {
            return filename;
        }

        private static byte[] readBytes(MultipartFile file) {
            try {
                return file.getBytes();
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to read uploaded audio file", ex);
            }
        }
    }
}
