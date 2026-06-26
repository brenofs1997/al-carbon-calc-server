package br.com.actionlabs.carboncalc.service.strategy;

import br.com.actionlabs.carboncalc.model.Calculation;
import br.com.actionlabs.carboncalc.model.EnergyEmissionFactor;
import br.com.actionlabs.carboncalc.repository.EnergyEmissionFactorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EnergyEmissionCalculator implements EmissionCalculator{
    private final EnergyEmissionFactorRepository energyRepository;

    @Override
    public double calculate(Calculation calculation) {
        return energyRepository.findById(calculation.getUf())
                .map(EnergyEmissionFactor::getFactor)
                .orElse(0.0) * calculation.getEnergyConsumption();
    }
}
