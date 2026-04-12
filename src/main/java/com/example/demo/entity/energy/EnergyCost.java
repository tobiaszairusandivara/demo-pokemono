package com.example.demo.entity.energy;

import com.example.demo.enums.ElementType;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Embeddable
public class EnergyCost {
    @Enumerated(EnumType.STRING)
    private ElementType energyType;
    private int amount;
}
