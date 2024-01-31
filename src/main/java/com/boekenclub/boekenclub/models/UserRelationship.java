package com.boekenclub.boekenclub.models;

import com.boekenclub.boekenclub.models.enums.RelationshipType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Data
public class UserRelationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_one_id")
    @NotNull
    User userOne;

    @ManyToOne
    @JoinColumn(name = "user_two_id")
    @NotNull
    User userTwo;

    @Enumerated (EnumType.STRING)
    RelationshipType relationshipType;
}
