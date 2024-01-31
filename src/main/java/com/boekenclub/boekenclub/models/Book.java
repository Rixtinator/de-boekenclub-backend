package com.boekenclub.boekenclub.models;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Entity
@Data
@NoArgsConstructor
public class Book {
//
//    @OneToMany(mappedBy = "book")
//    Set<Ownership> ownership;

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    int id;
    String title;
    String author;
    String imgUrl;

    @Column(columnDefinition = "TEXT")
    String summary;
}