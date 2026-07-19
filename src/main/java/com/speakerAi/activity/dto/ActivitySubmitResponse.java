package com.speakerAi.activity.dto;
import com.google.gson.JsonElement;
import lombok.*;
import java.math.BigDecimal;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ActivitySubmitResponse { private BigDecimal score; private boolean passed; private int attemptCount; private JsonElement result; }
