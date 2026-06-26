package br.com.actionlabs.carboncalc.service;

import br.com.actionlabs.carboncalc.dto.*;
import br.com.actionlabs.carboncalc.enums.TransportationType;
import br.com.actionlabs.carboncalc.mapper.CarbonCalculationResultMapper;
import br.com.actionlabs.carboncalc.model.Calculation;
import br.com.actionlabs.carboncalc.model.CarbonCalculationResult;
import br.com.actionlabs.carboncalc.model.Transportation;
import br.com.actionlabs.carboncalc.repository.CalculationRepository;
import br.com.actionlabs.carboncalc.service.strategy.EnergyEmissionCalculator;
import br.com.actionlabs.carboncalc.service.strategy.SolidWasteEmissionCalculator;
import br.com.actionlabs.carboncalc.service.strategy.TransportationEmissionCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class OpenRestServiceTest {

    @Mock
    private CalculationRepository calculationRepository;
    @Mock
    private EnergyEmissionCalculator energyCalculator;
    @Mock
    private TransportationEmissionCalculator transportationCalculator;
    @Mock
    private SolidWasteEmissionCalculator solidWasteCalculator;
    @Mock
    private CarbonCalculationResultMapper calculationMapper;

    @InjectMocks
    private OpenRestService openRestService;

    @Test
    @DisplayName("Should successfully start calculation")
    void shouldStartCalculationSuccessfully() {

        StartCalcRequestDTO request = new StartCalcRequestDTO();
        Calculation mockCalc = new Calculation();
        Calculation savedCalc = new Calculation();
        StartCalcResponseDTO expectedResponse = new StartCalcResponseDTO();
        expectedResponse.setId("6a3ca6700290582026e12eeb");

        Mockito.when(calculationMapper.toModel(request)).thenReturn(mockCalc);
        Mockito.when(calculationRepository.save(mockCalc)).thenReturn(savedCalc);
        Mockito.when(calculationMapper.toStartCalcResponseDTO(savedCalc)).thenReturn(expectedResponse);

        StartCalcResponseDTO response = openRestService.startCalculation(request);

        assertNotNull(response);
        assertEquals("6a3ca6700290582026e12eeb", response.getId());

        Mockito.verify(calculationMapper, Mockito.times(1)).toModel(request);
        Mockito.verify(calculationRepository, Mockito.times(1)).save(mockCalc);
        Mockito.verify(calculationMapper, Mockito.times(1)).toStartCalcResponseDTO(savedCalc);
    }

    @Test
    @DisplayName("Should orchestrate emissions collection and return accurate result DTO")
    void shouldGetResultSuccessfully() {

        String id = "6a3ca6700290582026e12eeb";
        Calculation mockCalc = new Calculation();
        mockCalc.setId(id);

        CarbonCalculationResultDTO expectedDto = new CarbonCalculationResultDTO();
        expectedDto.setEnergy(100.0);
        expectedDto.setTransportation(200.0);
        expectedDto.setSolidWaste(50.0);
        expectedDto.setTotal(350.0);

        Mockito.when(calculationRepository.findById(id)).thenReturn(Optional.of(mockCalc));
        Mockito.when(energyCalculator.calculate(mockCalc)).thenReturn(100.0);
        Mockito.when(transportationCalculator.calculate(mockCalc)).thenReturn(200.0);
        Mockito.when(solidWasteCalculator.calculate(mockCalc)).thenReturn(50.0);

        Mockito.when(calculationMapper.toCarbonCalculationResultDTO(any(CarbonCalculationResult.class)))
                .thenReturn(expectedDto);

        CarbonCalculationResultDTO response = openRestService.getResult(id);

        assertNotNull(response);
        assertEquals(100.0, response.getEnergy());
        assertEquals(200.0, response.getTransportation());
        assertEquals(50.0, response.getSolidWaste());
        assertEquals(350.0, response.getTotal());

        Mockito.verify(calculationRepository, Mockito.times(1)).findById(id);
        Mockito.verify(energyCalculator, Mockito.times(1)).calculate(mockCalc);
        Mockito.verify(transportationCalculator, Mockito.times(1)).calculate(mockCalc);
        Mockito.verify(solidWasteCalculator, Mockito.times(1)).calculate(mockCalc);
        Mockito.verify(calculationMapper, Mockito.times(1)).toCarbonCalculationResultDTO(any(CarbonCalculationResult.class));
    }

    @Test
    @DisplayName("Should successfully update info when payload is valid")
    void shouldUpdateInfoSuccessfully() {
        String id = "6a3ca6700290582026e12eeb";

        TransportationDTO transDTO = new TransportationDTO();
        transDTO.setType(TransportationType.CAR);
        transDTO.setMonthlyDistance(500);

        UpdateCalcInfoRequestDTO request = new UpdateCalcInfoRequestDTO();
        request.setId(id);
        request.setEnergyConsumption(150);
        request.setTransportation(Collections.singletonList(transDTO));
        request.setSolidWasteTotal(30);
        request.setRecyclePercentage(0.5);

        Calculation existingCalc = new Calculation();
        List<Transportation> mockTransList = Collections.singletonList(new Transportation(TransportationType.CAR, 500));

        Mockito.when(calculationRepository.findById(id)).thenReturn(Optional.of(existingCalc));
        Mockito.when(calculationMapper.toTransportationList(request.getTransportation())).thenReturn(mockTransList);
        Mockito.when(calculationRepository.save(existingCalc)).thenReturn(existingCalc);

        UpdateCalcInfoResponseDTO response = openRestService.updateInfo(request);

        assertNotNull(response);
        assertTrue(response.isSuccess());

        assertEquals(150, existingCalc.getEnergyConsumption());
        assertEquals(30, existingCalc.getSolidWasteTotal());
        assertEquals(0.5, existingCalc.getRecyclePercentage());
        assertEquals(mockTransList, existingCalc.getTransportation());

        Mockito.verify(calculationRepository, Mockito.times(1)).findById(id);
        Mockito.verify(calculationMapper, Mockito.times(1)).toTransportationList(request.getTransportation());
        Mockito.verify(calculationRepository, Mockito.times(1)).save(existingCalc);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when recyclePercentage is out of bounds")
    void shouldThrowExceptionWhenRecyclePercentageIsInvalid() {

        UpdateCalcInfoRequestDTO request = new UpdateCalcInfoRequestDTO();
        request.setId("6a3ca6700290582026e12eeb");
        request.setRecyclePercentage(1.2);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            openRestService.updateInfo(request);
        });

        assertEquals("recyclePercentage must be a double between 0 and 1.0", exception.getMessage());
        Mockito.verifyNoInteractions(calculationRepository);
        Mockito.verifyNoInteractions(calculationMapper);
    }
}