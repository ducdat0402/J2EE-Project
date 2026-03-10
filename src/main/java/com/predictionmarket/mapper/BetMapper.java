package com.predictionmarket.mapper;

import com.predictionmarket.model.dto.response.BetResponse;
import com.predictionmarket.model.entity.Bet;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BetMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "marketId", source = "market.id")
    @Mapping(target = "marketTitle", source = "market.title")
    @Mapping(target = "outcomeId", source = "outcome.id")
    @Mapping(target = "outcomeTitle", source = "outcome.title")
    @Mapping(target = "newBalance", ignore = true)
    @Mapping(target = "estimatedPayout", ignore = true)
    BetResponse toResponse(Bet bet);
}
