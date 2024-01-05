package com.boekenclub.boekenclub.book;


import com.boekenclub.boekenclub.user.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Book {

    @ManyToOne
    User user;

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    int id;
    String title;
    String author;
    String imgUrl;

    @Column(columnDefinition = "TEXT")
    String summary;
}