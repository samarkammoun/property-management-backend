package com.touneslina.user.controller;

import com.touneslina.user.config.JwtService;
import com.touneslina.user.dto.AuthenticationRequest;
import com.touneslina.user.dto.AuthenticationResponse;
import com.touneslina.user.dto.TokenRequest;
import com.touneslina.user.service.AuthenticationService;
import com.touneslina.user.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@RequestBody RegisterRequest request){
        return ResponseEntity.ok(authenticationService.register(request));
    }

    @PostMapping("/authenticate")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody AuthenticationRequest request) throws Exception {
        return ResponseEntity.ok(authenticationService.authenticate(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refreshToken(@RequestBody TokenRequest request) {
        String refreshToken = request.getRefreshToken();
        System.out.println("refreshToken :"+refreshToken);
        try {
            String username = jwtService.extractMail(refreshToken);
            UserDetails user = userDetailsService.loadUserByUsername(username);
            System.out.println("Extracted username/email from refresh token: " + username);
            System.out.println("Loaded user from DB: " + user.getUsername());

            boolean valid = jwtService.validateToken(refreshToken, user);
            System.out.println("Is refresh token valid? " + valid);

            if (jwtService.validateToken(refreshToken, user)) {
                String newAccessToken = jwtService.generateToken(user);
                return ResponseEntity.ok(new AuthenticationResponse(newAccessToken, refreshToken));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        } catch (Exception e) {
            System.out.println("Authentication failed: " + e.getMessage());
            throw e;
        }
    }


}
