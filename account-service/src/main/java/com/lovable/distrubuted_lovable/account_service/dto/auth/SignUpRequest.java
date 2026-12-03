package com.lovable.distrubuted_lovable.account_service.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SignUpRequest (
        @Email @NotNull String username,
        @Size(min=1,max=30) String name,
        @Size(min=4)String password
){
}
