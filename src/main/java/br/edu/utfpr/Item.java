package br.edu.utfpr;

import java.io.Serializable;

public record Item(String id,
                   String name,
                   float totalCalories,
                   float carbohydrates,
                   float proteins,
                   float totalFats) implements Serializable {
}