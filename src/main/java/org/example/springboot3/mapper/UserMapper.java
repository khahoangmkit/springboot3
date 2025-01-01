package org.example.springboot3.mapper;

import org.example.springboot3.dto.request.UserCreationRequest;
import org.example.springboot3.dto.request.UserUpdateRequest;
import org.example.springboot3.dto.response.UserResponse;
import org.example.springboot3.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toUser(UserCreationRequest user);

//    @Mapping(source = "password", target = "lastName")
//    @Mapping( target = "lastName", ignore = true)
    UserResponse toUserResponse(User user);
    void updateUser(@MappingTarget User user, UserUpdateRequest request);
}
