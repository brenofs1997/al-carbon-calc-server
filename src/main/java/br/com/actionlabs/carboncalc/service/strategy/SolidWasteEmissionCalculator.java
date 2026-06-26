package br.com.actionlabs.carboncalc.service.strategy;

import br.com.actionlabs.carboncalc.model.Calculation;
import br.com.actionlabs.carboncalc.model.SolidWasteEmissionFactor;
import br.com.actionlabs.carboncalc.repository.SolidWasteEmissionFactorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SolidWasteEmissionCalculator implements EmissionCalculator {

    private final SolidWasteEmissionFactorRepository solidWasteRepository;

    @Override
    public double calculate(Calculation calculation) {
        if (calculation.getSolidWasteTotal() <= 0) {
            return 0.0;
        }

        SolidWasteEmissionFactor wasteFactor = solidWasteRepository.findById(calculation.getUf())
                .orElseThrow(() -> new RuntimeException("Solid waste emission factor not found for UF: " + calculation.getUf()));

        double recyclableWeight = calculation.getSolidWasteTotal() * calculation.getRecyclePercentage();
        double nonRecyclableWeight = calculation.getSolidWasteTotal() * (1.0 - calculation.getRecyclePercentage());

        return (recyclableWeight * wasteFactor.getRecyclableFactor())
                + (nonRecyclableWeight * wasteFactor.getNonRecyclableFactor());
    }
}