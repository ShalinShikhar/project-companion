package com.lovable.distrubuted_lovable.account_service.service.impl;

import com.lovable.distrubuted_lovable.account_service.entity.User;
import com.lovable.distrubuted_lovable.account_service.repository.UserRepository;
import com.lovable.distrubuted_lovable.common_lib.error.ResourceNotFoundException;
import com.lovable.distrubuted_lovable.common_lib.security.JwtUserPrincipal;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@FieldDefaults(makeFinal = true,level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    UserRepository userRepository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
       User user=userRepository.findByUsername(username).orElseThrow(()->new ResourceNotFoundException("user",username));
       return new JwtUserPrincipal(user.getId(),user.getName(),user.getUsername(),user.getPassword(),new ArrayList<>());
    }
}
