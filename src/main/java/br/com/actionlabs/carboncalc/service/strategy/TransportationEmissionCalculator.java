package br.com.actionlabs.carboncalc.service.strategy;

import br.com.actionlabs.carboncalc.model.Calculation;
import br.com.actionlabs.carboncalc.model.Transportation;
import br.com.actionlabs.carboncalc.model.TransportationEmissionFactor;
import br.com.actionlabs.carboncalc.repository.TransportationEmissionFactorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransportationEmissionCalculator implements EmissionCalculator {

    private final TransportationEmissionFactorRepository transportationRepository;

    @Override
    public double calculate(Calculation calculation) {
        if (calculation.getTransportation() == null) {
            return 0.0;
        }

        return calculation.getTransportation().stream()
                .mapToDouble(this::calculateItemEmission)
                .sum();
    }

    private double calculateItemEmission(Transportation trans) {
        double factor = transportationRepository.findById(trans.getType())
                .map(TransportationEmissionFactor::getFactor)
                .orElse(0.0);
        return trans.getMonthlyDistance() * factor;
    }
}