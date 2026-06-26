package br.com.actionlabs.carboncalc.service.strategy;

import br.com.actionlabs.carboncalc.model.Calculation;

public interface EmissionCalculator {
    double calculate(Calculation calculation);
}
