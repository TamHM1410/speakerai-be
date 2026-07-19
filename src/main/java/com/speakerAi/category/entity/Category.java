package com.speakerAi.category.entity;

import com.speakerAi.learning.entity.LearningBaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Data @NoArgsConstructor @Entity
@Table(name="categories",uniqueConstraints=@UniqueConstraint(columnNames={"domain_id","code"}))
public class Category extends LearningBaseEntity {
    @Column(name="domain_id",nullable=false) private UUID domainId;
    @Column(name="parent_id") private UUID parentId;
    @Column(nullable=false,length=80) private String code;
    @Column(nullable=false) private String name;
    @Column(columnDefinition="text") private String description;
    @Column(name="order_index",nullable=false) private int orderIndex;
    @Column(nullable=false) private boolean active;
}
