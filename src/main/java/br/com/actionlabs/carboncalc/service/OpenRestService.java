package br.com.actionlabs.carboncalc.service;

import br.com.actionlabs.carboncalc.dto.*;
import br.com.actionlabs.carboncalc.mapper.CarbonCalculationResultMapper;
import br.com.actionlabs.carboncalc.model.Calculation;
import br.com.actionlabs.carboncalc.model.CarbonCalculationResult;
import br.com.actionlabs.carboncalc.model.EnergyEmissionFactor;
import br.com.actionlabs.carboncalc.repository.CalculationRepository;
import br.com.actionlabs.carboncalc.repository.EnergyEmissionFactorRepository;
import br.com.actionlabs.carboncalc.repository.SolidWasteEmissionFactorRepository;
import br.com.actionlabs.carboncalc.service.strategy.EnergyEmissionCalculator;
import br.com.actionlabs.carboncalc.service.strategy.SolidWasteEmissionCalculator;
import br.com.actionlabs.carboncalc.service.strategy.TransportationEmissionCalculator;
import org.springframework.stereotype.Service;

@Service
public class OpenRestService {
    private final CalculationRepository calculationRepository;
    private final EnergyEmissionCalculator energyCalculator;
    private final TransportationEmissionCalculator transportationCalculator;
    private final SolidWasteEmissionCalculator solidWasteCalculator;
    private final CarbonCalculationResultMapper calculationMapper;

    public OpenRestService(CalculationRepository calculationRepository, EnergyEmissionCalculator energyCalculator, TransportationEmissionCalculator transportationCalculator, SolidWasteEmissionCalculator solidWasteCalculator, CarbonCalculationResultMapper calculationMapper) {
        this.calculationRepository = calculationRepository;
        this.energyCalculator = energyCalculator;
        this.transportationCalculator = transportationCalculator;
        this.solidWasteCalculator = solidWasteCalculator;
        this.calculationMapper = calculationMapper;
    }

    public StartCalcResponseDTO startCalculation(StartCalcRequestDTO request) {
        Calculation calc = calculationMapper.toModel(request);

        Calculation saved = calculationRepository.save(calc);

        return calculationMapper.toStartCalcResponseDTO(saved);
    }

    public CarbonCalculationResultDTO getResult(String id) {
        Calculation calc = calculationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Calculation not found: " + id));

        double energyEmission = energyCalculator.calculate(calc);
        double transportationEmission = transportationCalculator.calculate(calc);
        double solidWasteEmission = solidWasteCalculator.calculate(calc);
        double totalEmission = energyEmission + transportationEmission + solidWasteEmission;

        CarbonCalculationResult carbonCalculationResult = new CarbonCalculationResult();
        carbonCalculationResult.setEnergy(energyEmission);
        carbonCalculationResult.setTransportation(transportationEmission);
        carbonCalculationResult.setSolidWaste(solidWasteEmission);
        carbonCalculationResult.setTotal(totalEmission);

        return calculationMapper.toCarbonCalculationResultDTO(carbonCalculationResult);
    }

    public UpdateCalcInfoResponseDTO updateInfo(UpdateCalcInfoRequestDTO request) {
        validateInterval(request);

        Calculation calc = calculationRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("Calculation not found: " + request.getId()));

        calc.setEnergyConsumption(request.getEnergyConsumption());
        calc.setSolidWasteTotal(request.getSolidWasteTotal());
        calc.setRecyclePercentage(request.getRecyclePercentage());
        calc.setTransportation(calculationMapper.toTransportationList(request.getTransportation()));

        calculationRepository.save(calc);

        UpdateCalcInfoResponseDTO response = new UpdateCalcInfoResponseDTO();
        response.setSuccess(true);
        return response;
    }

    private void validateInterval(UpdateCalcInfoRequestDTO request){
        if (request.getRecyclePercentage() < 0.0 || request.getRecyclePercentage() > 1.0) {
            throw new IllegalArgumentException("recyclePercentage must be a double between 0 and 1.0");
        }
    }
}
