package com.boekenclub.boekenclub.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Ownership {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    User user;

    @ManyToOne
    @JoinColumn(name = "book_id")
    Book book;
}
