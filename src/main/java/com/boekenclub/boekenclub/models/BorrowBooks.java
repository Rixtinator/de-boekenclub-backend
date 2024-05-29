package com.boekenclub.boekenclub.models;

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
    @JoinColumn(name = "to_borrow_user_id")
    User toBorrowUser;

    @ManyToOne
    @JoinColumn(name = "borrowing_user_id")
    User borrowingUser;
}
