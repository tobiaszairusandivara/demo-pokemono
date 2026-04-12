package com.example.demo.entity.pokemon;

import com.example.demo.entity.energy.EnergyCost;
import com.example.demo.enums.EffectType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class Movement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer damage;
    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    private EffectType effectType;

    @ElementCollection
    private List<EnergyCost> energyCosts;

    @ManyToOne
    @JoinColumn(name = "pokemon_card_id")
    private PokemonCard pokemonCard;
}
