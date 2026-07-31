package com.devitalino.mail_archive.controller;

import com.mailarchive.api.domain.entity.User;
import com.mailarchive.api.dto.response.AuthTokenResponse;
import com.mailarchive.api.gmail.GoogleOAuthService;
import com.mailarchive.api.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;


@Tag(name = "Autenticacao")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final GoogleOAuthService googleOAuthService;
    private final JwtService jwtService;

    @Operation(summary = "Redireciona para a tela de consentimento OAuth do Google")
    @GetMapping("/login")
    public void login(HttpServletResponse response) throws IOException {
        response.sendRedirect(googleOAuthService.buildAuthorizationUrl());
    }

    @Operation(summary = "Callback OAuth: troca o Authorization Code por tokens e emite o JWT da API")
    @GetMapping("/callback")
    public ResponseEntity<AuthTokenResponse> callback(@RequestParam("code") String code) {
        User user = googleOAuthService.exchangeCodeAndPersistUser(code);
        String jwt = jwtService.generateToken(user.getId(), user.getEmail());

        return ResponseEntity.ok(AuthTokenResponse.builder()
                .accessToken(jwt)
                .tokenType("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .build());
    }
}
