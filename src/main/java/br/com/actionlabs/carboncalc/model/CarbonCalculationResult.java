package br.com.actionlabs.carboncalc.model;

import lombok.Data;

@Data
public class CarbonCalculationResult {
    private double energy;
    private double transportation;
    private double solidWaste;
    private double total;
}
