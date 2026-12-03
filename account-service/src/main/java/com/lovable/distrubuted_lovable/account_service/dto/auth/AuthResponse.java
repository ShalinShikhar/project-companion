package com.lovable.distrubuted_lovable.account_service.dto.auth;

public record AuthResponse(String token,UserProfileResponse user)
{
}
//dummy new AuthResponse("",)//all args constructor