package com.speakerAi.activity.validation;

import com.google.gson.*;
import com.speakerAi.activity.entity.ActivityType;
import org.springframework.stereotype.Component;
import java.util.Set;

@Component
public class ActivityContentValidator {
    private static final Set<String> PRIVATE_FIELDS=Set.of("correctAnswer","correctAnswers","answer","solution");
    private final Gson gson;
    public ActivityContentValidator(Gson gson){this.gson=gson;}

    public void validate(ActivityType type,String content) { validate(type,parseObject(content)); }

    public JsonElement publicContent(ActivityType type,String content) {
        JsonObject copy=parseObject(content).deepCopy();
        validate(type,copy);
        PRIVATE_FIELDS.forEach(copy::remove);
        return copy;
    }

    private void validate(ActivityType type,JsonObject content) {
        switch(type) {
            case THEORY -> requireText(content,"body","referenceText");
            case MULTIPLE_CHOICE -> {
                requireText(content,"question");
                if(!isArray(content,"options")||content.getAsJsonArray("options").isEmpty()||!content.has("correctAnswer"))
                    throw new IllegalArgumentException("MULTIPLE_CHOICE requires options and correctAnswer");
            }
            case SPEAKING -> {
                requireText(content,"referenceText");
                if(!isArray(content,"evaluationCriteria")) throw new IllegalArgumentException("SPEAKING requires evaluationCriteria");
            }
        }
    }

    private JsonObject parseObject(String content) {
        try { JsonElement parsed=JsonParser.parseString(content);if(parsed.isJsonObject())return parsed.getAsJsonObject(); }
        catch(JsonParseException ignored) { }
        throw new IllegalArgumentException("Activity content must be a valid JSON object");
    }
    private boolean isArray(JsonObject object,String field){return object.has(field)&&object.get(field).isJsonArray();}
    private void requireText(JsonObject content,String... alternatives){for(String field:alternatives)if(content.has(field)&&content.get(field).isJsonPrimitive()&&!content.get(field).getAsString().isBlank())return;throw new IllegalArgumentException("Missing required text field: "+String.join(" or ",alternatives));}
}
