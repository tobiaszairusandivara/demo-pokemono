package com.example.demo.entity;

import com.example.demo.entity.energy.EnergyCard;
import com.example.demo.entity.pokemon.PokemonCard;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PlayerSessionState {
    private Player player;
    private Deck playerDeck;

    private List<Card> prizes;
    private List<Card> hand;
    private List<Card> discardPile;

    private PokemonCard activePokemonCard;
    private List<PokemonCard> bench;
    private List<EnergyCard> attachedEnergies;
}
