package com.example.demo.entity.trainer;

import com.example.demo.entity.Card;
import com.example.demo.enums.TrainerType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "trainer_cards")
public class TrainerCard extends Card {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TrainerType trainerType;
    //CHECK
    private String effect;
}
