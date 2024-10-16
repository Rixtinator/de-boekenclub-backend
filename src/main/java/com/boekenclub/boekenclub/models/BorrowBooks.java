package com.boekenclub.boekenclub.models;

import com.boekenclub.boekenclub.models.enums.BorrowSituation;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Data
public class BorrowBooks {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ownership_id")
    @NotNull
    Ownership ownership;

    @ManyToOne
    @JoinColumn(name = "borrow_user")
    User toBorrowUser;

    @Enumerated (EnumType.STRING)
    BorrowSituation borrowSituation;
}
