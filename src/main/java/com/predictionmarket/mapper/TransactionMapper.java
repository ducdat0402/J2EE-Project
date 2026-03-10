package com.predictionmarket.mapper;

import com.predictionmarket.model.dto.response.TransactionResponse;
import com.predictionmarket.model.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TransactionMapper {

    @Mapping(target = "userId", source = "user.id")
    TransactionResponse toResponse(Transaction transaction);
}
