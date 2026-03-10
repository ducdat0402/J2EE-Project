package com.predictionmarket.mapper;

import com.predictionmarket.model.dto.response.CategoryResponse;
import com.predictionmarket.model.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CategoryMapper {

    CategoryResponse toResponse(Category category);
}
