package com.speakerAi.domain.entity;

import com.speakerAi.learning.entity.LearningBaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Data @NoArgsConstructor @Entity @Table(name = "learning_domains")
public class LearningDomain extends LearningBaseEntity {
    @Column(nullable=false,unique=true,length=80) private String code;
    @Column(nullable=false) private String name;
    @Column(columnDefinition="text") private String description;
    @Column(name="icon_url",columnDefinition="text") private String iconUrl;
    @Column(name="order_index",nullable=false) private int orderIndex;
    @Column(nullable=false) private boolean active;
}
