package com.lovable.distrubuted_lovable.common_lib.security;

import com.lovable.distrubuted_lovable.common_lib.dto.UserDto;
import com.lovable.distrubuted_lovable.common_lib.security.JwtUserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;

@Component
public class AuthUtil {

    @Value("${jwt.secret-key}")
    private  String jwtSecretKey;
    private SecretKey getSecretKey()
    {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }
    public String generateAccessToken(UserDto user)
    {
        return Jwts.builder().subject(user.username())
                .claim("userId",user.id().toString())
                .claim("name",user.name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()*1000*60*10))
                .signWith(getSecretKey())
                .compact();
    }

    public JwtUserPrincipal verifyAccessToken(String token)
    {
        Claims claims=Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token).getPayload();
        Long userId= Long.valueOf(claims.get("userId",String.class));
        String name= claims.get("userId",String.class);
        String username=claims.getSubject();
        return new JwtUserPrincipal(userId,name,username,null,new ArrayList<>());
    }

    public Long getCurrentUserId()
    {
       Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null || !(authentication.getPrincipal() instanceof JwtUserPrincipal))
        {
            throw  new AuthenticationCredentialsNotFoundException("No Jwt found");
        }
        JwtUserPrincipal user= (JwtUserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return user.userId();

    }
}
