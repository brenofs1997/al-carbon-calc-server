package br.com.actionlabs.carboncalc.rest;

import br.com.actionlabs.carboncalc.service.OpenRestService;
import br.com.actionlabs.carboncalc.dto.*;
import br.com.actionlabs.carboncalc.enums.TransportationType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class OpenRestControllerTest {
    @Mock
    private OpenRestService service;

    @InjectMocks
    private OpenRestController openRestController;

    @Test
    @DisplayName("Should return 200 OK and StartCalcResponseDTO when starting calculation")
    void shouldReturnOkWhenStartingCalculation() {
        StartCalcRequestDTO request = new StartCalcRequestDTO();
        request.setName("John Doe");
        request.setEmail("test@email.com");
        request.setPhoneNumber("11999999999");
        request.setUf("SP");

        StartCalcResponseDTO expectedResponse = new StartCalcResponseDTO();
        expectedResponse.setId("6a3ca6700290582026e12eeb");

        Mockito.when(service.startCalculation(any(StartCalcRequestDTO.class)))
                .thenReturn(expectedResponse);

        ResponseEntity<StartCalcResponseDTO> responseEntity = openRestController.startCalculation(request);

        assertNotNull(responseEntity);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertEquals("6a3ca6700290582026e12eeb", responseEntity.getBody().getId());

        Mockito.verify(service, Mockito.times(1)).startCalculation(request);
    }

    @Test
    @DisplayName("Should return 200 OK and UpdateCalcInfoResponseDTO when updating info")
    void shouldReturnOkWhenUpdatingInfo() {
        TransportationDTO transDTO = new TransportationDTO();
        transDTO.setType(TransportationType.CAR);
        transDTO.setMonthlyDistance(500);

        UpdateCalcInfoRequestDTO request = new UpdateCalcInfoRequestDTO();
        request.setId("6a3ca6700290582026e12eeb");
        request.setEnergyConsumption(150);
        request.setTransportation(Collections.singletonList(transDTO));
        request.setSolidWasteTotal(30);
        request.setRecyclePercentage(0.5);

        UpdateCalcInfoResponseDTO expectedResponse = new UpdateCalcInfoResponseDTO();

        Mockito.when(service.updateInfo(any(UpdateCalcInfoRequestDTO.class)))
                .thenReturn(expectedResponse);

        ResponseEntity<UpdateCalcInfoResponseDTO> responseEntity = openRestController.updateInfo(request);

        assertNotNull(responseEntity);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());

        Mockito.verify(service, Mockito.times(1)).updateInfo(request);
    }

    @Test
    @DisplayName("Should return 200 OK and CarbonCalculationResultDTO when retrieving result")
    void shouldReturnOkWhenGettingResult() {
        String id = "6a3ca6700290582026e12eeb";

        CarbonCalculationResultDTO expectedResult = new CarbonCalculationResultDTO();
        expectedResult.setEnergy(15.0);
        expectedResult.setTransportation(50.0);
        expectedResult.setSolidWaste(10.0);
        expectedResult.setTotal(75.0);

        Mockito.when(service.getResult(id)).thenReturn(expectedResult);

        ResponseEntity<CarbonCalculationResultDTO> responseEntity = openRestController.getResult(id);

        assertNotNull(responseEntity);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertEquals(15.0, responseEntity.getBody().getEnergy());
        assertEquals(50.0, responseEntity.getBody().getTransportation());
        assertEquals(10.0, responseEntity.getBody().getSolidWaste());
        assertEquals(75.0, responseEntity.getBody().getTotal());

        Mockito.verify(service, Mockito.times(1)).getResult(id);
    }
}
