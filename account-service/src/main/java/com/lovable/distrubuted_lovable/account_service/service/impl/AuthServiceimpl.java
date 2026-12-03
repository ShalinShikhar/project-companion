package com.lovable.distrubuted_lovable.account_service.service.impl;


import com.lovable.distrubuted_lovable.account_service.dto.auth.AuthResponse;
import com.lovable.distrubuted_lovable.account_service.dto.auth.LoginRequest;
import com.lovable.distrubuted_lovable.account_service.dto.auth.SignUpRequest;
import com.lovable.distrubuted_lovable.account_service.entity.User;
import com.lovable.distrubuted_lovable.account_service.mapper.UserMapper;
import com.lovable.distrubuted_lovable.account_service.repository.UserRepository;
import com.lovable.distrubuted_lovable.account_service.service.AuthService;
import com.lovable.distrubuted_lovable.common_lib.error.BadRequestException;
import com.lovable.distrubuted_lovable.common_lib.security.AuthUtil;
import com.lovable.distrubuted_lovable.common_lib.security.JwtUserPrincipal;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true,level = AccessLevel.PRIVATE)
public class AuthServiceimpl implements AuthService {

    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    AuthUtil authUtil;
    AuthenticationManager authenticationManager;
    @Override
    public AuthResponse signup(SignUpRequest request) {
        userRepository.findByUsername(request.username()).ifPresent(user->{
            throw new BadRequestException("User already exist with username"+request.username());

        });
        User user=userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        JwtUserPrincipal jwtUserPrincipal=new JwtUserPrincipal(user.getId(), user.getName(),user.getUsername(),null, new ArrayList<>());
        String token=authUtil.generateAccessToken(userMapper.toUserDto(user));
        return new AuthResponse(token,userMapper.toUserProfileResponse(jwtUserPrincipal));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication=authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(),request.password())
        );
        JwtUserPrincipal principal =
                (JwtUserPrincipal) authentication.getPrincipal();
        String token=authUtil.generateAccessToken(userMapper.toUserDto(principal));
        return new AuthResponse(token,userMapper.toUserProfileResponse(principal));
    }
}
