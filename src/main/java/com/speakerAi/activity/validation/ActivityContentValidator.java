package com.speakerAi.activity.validation;

import com.google.gson.*;
import com.speakerAi.activity.dto.publiccontent.MultipleChoiceActivityContentResponse;
import com.speakerAi.activity.dto.publiccontent.MultipleChoiceOptionResponse;
import com.speakerAi.activity.dto.publiccontent.PublicActivityContent;
import com.speakerAi.activity.dto.publiccontent.SpeakingActivityContentResponse;
import com.speakerAi.activity.dto.publiccontent.TheoryActivityContentResponse;
import com.speakerAi.activity.entity.ActivityType;
import com.speakerAi.activity.model.internal.InternalMultipleChoiceContent;
import com.speakerAi.activity.model.internal.InternalMultipleChoiceOption;
import com.speakerAi.activity.model.internal.InternalSpeakingContent;
import com.speakerAi.activity.model.internal.InternalTheoryContent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ActivityContentValidator {
    public void validate(ActivityType type, String content) {
        JsonObject parsedContent = parseObject(content);
        switch (type) {
            case THEORY -> readTheory(parsedContent);
            case MULTIPLE_CHOICE -> readMultipleChoice(parsedContent);
            case SPEAKING -> readSpeaking(parsedContent);
        }
    }

    public PublicActivityContent publicContent(ActivityType type, String content) {
        JsonObject parsedContent = parseObject(content);
        return switch (type) {
            case THEORY -> toPublicTheory(readTheory(parsedContent));
            case MULTIPLE_CHOICE -> toPublicMultipleChoice(readMultipleChoice(parsedContent));
            case SPEAKING -> toPublicSpeaking(readSpeaking(parsedContent));
        };
    }

    private InternalTheoryContent readTheory(JsonObject content) {
        return InternalTheoryContent.builder()
                .body(requireText(content, "body", "referenceText"))
                .build();
    }

    private InternalMultipleChoiceContent readMultipleChoice(JsonObject content) {
        String question = requireText(content, "question");
        if (!isArray(content, "options") || content.getAsJsonArray("options").isEmpty()) {
            throw new IllegalArgumentException("MULTIPLE_CHOICE requires at least one option");
        }

        List<InternalMultipleChoiceOption> options = new ArrayList<>();
        JsonArray storedOptions = content.getAsJsonArray("options");
        for (int index = 0; index < storedOptions.size(); index++) {
            JsonElement storedOption = storedOptions.get(index);
            options.add(readOption(storedOption, index));
        }

        JsonElement storedAnswer = content.has("correctOptionId")
                ? content.get("correctOptionId")
                : content.get("correctAnswer");
        String correctOptionId = resolveCorrectOptionId(storedAnswer, options);
        if (correctOptionId == null) {
            throw new IllegalArgumentException("MULTIPLE_CHOICE requires a correct option matching the option list");
        }

        return InternalMultipleChoiceContent.builder()
                .question(question)
                .options(List.copyOf(options))
                .correctOptionId(correctOptionId)
                .build();
    }

    private InternalMultipleChoiceOption readOption(JsonElement storedOption, int index) {
        String fallbackId = optionId(index);
        if (storedOption.isJsonPrimitive() && storedOption.getAsJsonPrimitive().isString()) {
            return InternalMultipleChoiceOption.builder()
                    .id(fallbackId)
                    .text(requireNonBlank(storedOption.getAsString(), "option text"))
                    .build();
        }
        if (!storedOption.isJsonObject()) {
            throw new IllegalArgumentException("MULTIPLE_CHOICE options must be text or objects containing id and text");
        }
        JsonObject object = storedOption.getAsJsonObject();
        return InternalMultipleChoiceOption.builder()
                .id(object.has("id") ? requireText(object, "id") : fallbackId)
                .text(requireText(object, "text"))
                .build();
    }

    private String resolveCorrectOptionId(JsonElement storedAnswer, List<InternalMultipleChoiceOption> options) {
        if (storedAnswer == null || storedAnswer.isJsonNull() || !storedAnswer.isJsonPrimitive()) {
            return null;
        }
        JsonPrimitive primitive = storedAnswer.getAsJsonPrimitive();
        if (primitive.isNumber()) {
            int answerIndex = primitive.getAsInt();
            return answerIndex >= 0 && answerIndex < options.size() ? options.get(answerIndex).getId() : null;
        }
        String answer = primitive.getAsString();
        return options.stream()
                .filter(option -> option.getId().equals(answer) || option.getText().equals(answer))
                .map(InternalMultipleChoiceOption::getId)
                .findFirst()
                .orElse(null);
    }

    private InternalSpeakingContent readSpeaking(JsonObject content) {
        if (!isArray(content, "evaluationCriteria")) {
            throw new IllegalArgumentException("SPEAKING requires evaluationCriteria");
        }
        List<String> criteria = new ArrayList<>();
        for (JsonElement criterion : content.getAsJsonArray("evaluationCriteria")) {
            if (!criterion.isJsonPrimitive() || !criterion.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("SPEAKING evaluationCriteria must contain text values");
            }
            criteria.add(requireNonBlank(criterion.getAsString(), "evaluation criterion"));
        }
        return InternalSpeakingContent.builder()
                .referenceText(requireText(content, "referenceText"))
                .audioUrl(optionalText(content, "audioUrl"))
                .evaluationCriteria(List.copyOf(criteria))
                .build();
    }

    private TheoryActivityContentResponse toPublicTheory(InternalTheoryContent content) {
        return TheoryActivityContentResponse.builder()
                .body(content.getBody())
                .build();
    }

    private MultipleChoiceActivityContentResponse toPublicMultipleChoice(InternalMultipleChoiceContent content) {
        List<MultipleChoiceOptionResponse> options = content.getOptions().stream()
                .map(option -> MultipleChoiceOptionResponse.builder()
                        .id(option.getId())
                        .text(option.getText())
                        .build())
                .toList();
        return MultipleChoiceActivityContentResponse.builder()
                .question(content.getQuestion())
                .options(options)
                .build();
    }

    private SpeakingActivityContentResponse toPublicSpeaking(InternalSpeakingContent content) {
        return SpeakingActivityContentResponse.builder()
                .referenceText(content.getReferenceText())
                .audioUrl(content.getAudioUrl())
                .build();
    }

    private JsonObject parseObject(String content) {
        try {
            JsonElement parsed = JsonParser.parseString(content);
            if (parsed.isJsonObject()) {
                return parsed.getAsJsonObject();
            }
        } catch (JsonParseException ignored) {
            // A stable client-safe validation error is returned below.
        }
        throw new IllegalArgumentException("Activity content must be a valid JSON object");
    }

    private boolean isArray(JsonObject object, String field) {
        return object.has(field) && object.get(field).isJsonArray();
    }

    private String requireText(JsonObject content, String... alternatives) {
        for (String field : alternatives) {
            String value = optionalText(content, field);
            if (value != null) {
                return value;
            }
        }
        throw new IllegalArgumentException("Missing required text field: " + String.join(" or ", alternatives));
    }

    private String optionalText(JsonObject content, String field) {
        if (!content.has(field) || content.get(field).isJsonNull() || !content.get(field).isJsonPrimitive()) {
            return null;
        }
        JsonPrimitive primitive = content.getAsJsonPrimitive(field);
        return primitive.isString() && !primitive.getAsString().isBlank() ? primitive.getAsString() : null;
    }

    private String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required " + field);
        }
        return value;
    }

    private String optionId(int index) {
        return index < 26 ? String.valueOf((char) ('A' + index)) : Integer.toString(index + 1);
    }
}
