package com.lovable.distrubuted_lovable.account_service.mapper;

import com.lovable.distrubuted_lovable.account_service.dto.auth.SignUpRequest;
import com.lovable.distrubuted_lovable.account_service.dto.auth.UserProfileResponse;
import com.lovable.distrubuted_lovable.account_service.entity.User;
import com.lovable.distrubuted_lovable.common_lib.dto.UserDto;
import com.lovable.distrubuted_lovable.common_lib.security.JwtUserPrincipal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "userId", target = "id")
    UserProfileResponse toUserProfileResponse(JwtUserPrincipal user);

    User toEntity(SignUpRequest request);

    UserDto toUserDto(User user);

    @Mapping(source = "userId", target = "id")
    UserDto toUserDto(JwtUserPrincipal userPrincipal);

}
