package com.speakerAi.activity.validation;

import com.google.gson.Gson;
import com.speakerAi.activity.entity.ActivityType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ActivityContentValidatorTest {
    private final ActivityContentValidator validator=new ActivityContentValidator(new Gson());

    @Test void validatesAllSprintOneTypes() throws Exception {
        assertDoesNotThrow(()->validator.validate(ActivityType.THEORY,"{\"body\":\"Hello\"}"));
        assertDoesNotThrow(()->validator.validate(ActivityType.MULTIPLE_CHOICE,"{\"question\":\"Q\",\"options\":[\"A\"],\"correctAnswer\":\"A\"}"));
        assertDoesNotThrow(()->validator.validate(ActivityType.SPEAKING,"{\"referenceText\":\"Hello\",\"evaluationCriteria\":[\"FLUENCY\"]}"));
    }

    @Test void removesCorrectAnswerWithoutMutatingStoredContent() throws Exception {
        var stored="{\"question\":\"Q\",\"options\":[\"A\"],\"correctAnswer\":\"A\"}";
        var visible=validator.publicContent(ActivityType.MULTIPLE_CHOICE,stored);
        assertFalse(visible.getAsJsonObject().has("correctAnswer")); assertTrue(stored.contains("correctAnswer"));
    }
}
