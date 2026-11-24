package com.exemple.calcul.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Resultat {
    private String operation;
    private int a;
    private int b;
    private double resultat;
}