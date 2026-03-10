package com.predictionmarket.mapper;

import com.predictionmarket.model.dto.response.UserResponse;
import com.predictionmarket.model.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserResponse toResponse(User user);
}
