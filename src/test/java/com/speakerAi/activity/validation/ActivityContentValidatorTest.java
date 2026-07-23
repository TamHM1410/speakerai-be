package com.speakerAi.activity.validation;

import com.google.gson.Gson;
import com.speakerAi.activity.dto.publiccontent.MultipleChoiceActivityContentResponse;
import com.speakerAi.activity.dto.publiccontent.SpeakingActivityContentResponse;
import com.speakerAi.activity.entity.ActivityType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ActivityContentValidatorTest {
    private final ActivityContentValidator validator=new ActivityContentValidator();

    @Test void validatesAllSprintOneTypes() throws Exception {
        assertDoesNotThrow(()->validator.validate(ActivityType.THEORY,"{\"body\":\"Hello\"}"));
        assertDoesNotThrow(()->validator.validate(ActivityType.MULTIPLE_CHOICE,"{\"question\":\"Q\",\"options\":[\"A\"],\"correctAnswer\":\"A\"}"));
        assertDoesNotThrow(()->validator.validate(ActivityType.SPEAKING,"{\"referenceText\":\"Hello\",\"evaluationCriteria\":[\"FLUENCY\"]}"));
    }

    @Test void removesCorrectAnswerWithoutMutatingStoredContent() throws Exception {
        var stored="{\"question\":\"Q\",\"options\":[{\"id\":\"A\",\"text\":\"Hello\",\"correct\":true}],\"correctOptionId\":\"A\",\"correctAnswer\":\"A\",\"internalPrompt\":\"secret\"}";
        var visible=(MultipleChoiceActivityContentResponse) validator.publicContent(ActivityType.MULTIPLE_CHOICE,stored);

        assertEquals("Q", visible.getQuestion());
        assertEquals("A", visible.getOptions().getFirst().getId());
        assertEquals("Hello", visible.getOptions().getFirst().getText());
        String publicJson = new Gson().toJson(visible);
        assertFalse(publicJson.contains("correct"));
        assertFalse(publicJson.contains("internalPrompt"));
        assertTrue(stored.contains("correctAnswer"));
    }

    @Test void hidesSpeakingEvaluatorConfigurationAndModelInstructions() {
        var stored="{\"referenceText\":\"Hello\",\"audioUrl\":\"/hello.mp3\",\"evaluationCriteria\":[\"FLUENCY\"],\"evaluatorConfiguration\":{\"threshold\":0.8},\"modelInstructions\":\"secret\"}";

        var visible=(SpeakingActivityContentResponse) validator.publicContent(ActivityType.SPEAKING,stored);

        assertEquals("Hello", visible.getReferenceText());
        assertEquals("/hello.mp3", visible.getAudioUrl());
        String publicJson = new Gson().toJson(visible);
        assertFalse(publicJson.contains("evaluationCriteria"));
        assertFalse(publicJson.contains("evaluatorConfiguration"));
        assertFalse(publicJson.contains("modelInstructions"));
    }

    @Test void rejectsAnswerThatDoesNotMatchAnOption() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate(
                ActivityType.MULTIPLE_CHOICE,
                "{\"question\":\"Q\",\"options\":[{\"id\":\"A\",\"text\":\"Hello\"}],\"correctOptionId\":\"B\"}"
        ));
    }
}
