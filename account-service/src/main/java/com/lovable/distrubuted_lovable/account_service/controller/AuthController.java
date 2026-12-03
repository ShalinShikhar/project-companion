package com.lovable.distrubuted_lovable.account_service.controller;


import com.lovable.distrubuted_lovable.account_service.dto.auth.AuthResponse;
import com.lovable.distrubuted_lovable.account_service.dto.auth.LoginRequest;
import com.lovable.distrubuted_lovable.account_service.dto.auth.SignUpRequest;
import com.lovable.distrubuted_lovable.account_service.dto.auth.UserProfileResponse;
import com.lovable.distrubuted_lovable.account_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
//    private final UserService userService;
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody SignUpRequest request)
    {
        return ResponseEntity.ok(authService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request)
    {
        return ResponseEntity.ok(authService.login(request));
    }

//    @GetMapping("/me")
//    public ResponseEntity<UserProfileResponse> getProfile()
//    {
//        long userId=1L;
//        return ResponseEntity.ok(userService.getProfile());
//    }
}
