package com.example.demo.entity;

import com.example.demo.enums.CardCategory;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@MappedSuperclass
@NoArgsConstructor
@Getter
@Setter
public abstract class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String urlImage;
    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    private CardCategory cardType;
}
