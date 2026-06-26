package br.com.actionlabs.carboncalc.mapper;

import br.com.actionlabs.carboncalc.dto.*;
import br.com.actionlabs.carboncalc.model.Calculation;
import br.com.actionlabs.carboncalc.model.CarbonCalculationResult;
import br.com.actionlabs.carboncalc.model.Transportation;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class CarbonCalculationResultMapper {
    public static final CarbonCalculationResultMapper INSTANCE = Mappers.getMapper(CarbonCalculationResultMapper.class);

    public abstract Calculation toModel(StartCalcRequestDTO request);

    public abstract StartCalcResponseDTO toStartCalcResponseDTO(Calculation calc);

    public abstract List<Transportation> toTransportationList(List<TransportationDTO> transportation);

    public abstract Transportation toTransportation(TransportationDTO dto);

    public abstract CarbonCalculationResultDTO toCarbonCalculationResultDTO(CarbonCalculationResult carbonCalculationResult);
}
