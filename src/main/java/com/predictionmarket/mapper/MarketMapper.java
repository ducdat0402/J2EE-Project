package com.predictionmarket.mapper;

import com.predictionmarket.model.dto.response.MarketResponse;
import com.predictionmarket.model.entity.Market;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MarketMapper {

    @Mapping(target = "categoryId", expression = "java(market.getCategory() != null ? market.getCategory().getId() : null)")
    @Mapping(target = "categoryName", expression = "java(market.getCategory() != null ? market.getCategory().getName() : null)")
    @Mapping(target = "creatorId", source = "creator.id")
    @Mapping(target = "creatorUsername", source = "creator.username")
    @Mapping(target = "resolvedOutcomeId", expression = "java(market.getResolvedOutcome() != null ? market.getResolvedOutcome().getId() : null)")
    @Mapping(target = "outcomes", ignore = true)
    MarketResponse toResponse(Market market);
}
