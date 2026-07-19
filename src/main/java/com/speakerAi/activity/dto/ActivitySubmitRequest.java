package com.speakerAi.activity.dto;
import com.google.gson.JsonElement;
import jakarta.validation.constraints.*;
import lombok.*;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ActivitySubmitRequest { private JsonElement answer; @Min(0) @Max(86400) private int learningSeconds; }
