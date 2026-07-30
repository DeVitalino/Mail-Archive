package com.devitalino.mail_archive.gmail;

import com.google.api.client.googleapis.auth.oauth2.*;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.mailarchive.api.config.GoogleOAuthProperties;
import com.mailarchive.api.domain.entity.GoogleToken;
import com.mailarchive.api.domain.entity.User;
import com.mailarchive.api.repository.GoogleTokenRepository;
import com.mailarchive.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleOAuthService {

    private final GoogleOAuthProperties properties;
    private final UserRepository userRepository;
    private final GoogleTokenRepository googleTokenRepository;

    private GoogleAuthorizationCodeFlow buildFlow() throws java.io.IOException, java.security.GeneralSecurityException {
        GoogleClientSecrets.Details details = new GoogleClientSecrets.Details()
                .setClientId(properties.getClientId())
                .setClientSecret(properties.getClientSecret());
        GoogleClientSecrets clientSecrets = new GoogleClientSecrets().setWeb(details);

        return new GoogleAuthorizationCodeFlow.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                clientSecrets,
                properties.getScopes())
                .setAccessType("offline")
                .setApprovalPrompt("force") // garante que o refresh_token seja sempre retornado
                .build();
    }


    public String buildAuthorizationUrl() {
        try {
            return buildFlow().newAuthorizationUrl()
                    .setRedirectUri(properties.getRedirectUri())
                    .build();
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao montar URL de autorizacao Google", e);
        }
    }

    public User exchangeCodeAndPersistUser(String authorizationCode) {
        try {
            GoogleAuthorizationCodeFlow flow = buildFlow();

            GoogleTokenResponse tokenResponse = new GoogleAuthorizationCodeTokenRequest(
                    flow.getTransport(),
                    flow.getJsonFactory(),
                    properties.getClientId(),
                    properties.getClientSecret(),
                    authorizationCode,
                    properties.getRedirectUri())
                    .execute();

            var parsedIdToken = tokenResponse.parseIdToken();
            if (parsedIdToken == null) {
                throw new IllegalStateException(
                        "Google nao retornou id_token. Verifique se o escopo 'openid' esta habilitado.");
            }
            var idToken = parsedIdToken.getPayload();
            String googleUserId = idToken.getSubject();
            String email = (String) idToken.get("email");
            String name = (String) idToken.get("name");

            User user = userRepository.findByGoogleUserId(googleUserId)
                    .map(existing -> {
                        existing.setEmail(email);
                        existing.setName(name);
                        return existing;
                    })
                    .orElseGet(() -> User.builder()
                            .googleUserId(googleUserId)
                            .email(email)
                            .name(name)
                            .build());
            final User savedUser = userRepository.save(user);

            GoogleToken googleToken = googleTokenRepository.findByUserId(savedUser.getId())
                    .orElseGet(() -> GoogleToken.builder().user(savedUser).build());

            googleToken.setAccessToken(tokenResponse.getAccessToken());
            if (tokenResponse.getRefreshToken() != null) {
                googleToken.setRefreshToken(tokenResponse.getRefreshToken());
            }
            googleToken.setScope(tokenResponse.getScope());
            googleToken.setExpiresAt(Instant.now().plusSeconds(tokenResponse.getExpiresInSeconds()));
            googleTokenRepository.save(googleToken);

            log.info("Usuario {} autenticado com sucesso via OAuth 2.0", email);
            return savedUser;
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao trocar Authorization Code por tokens", e);
        }
    }

    public GoogleToken ensureFreshToken(GoogleToken googleToken) {
        if (!googleToken.isExpired()) {
            return googleToken;
        }
        try {
            GoogleTokenResponse refreshResponse = new GoogleRefreshTokenRequest(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    googleToken.getRefreshToken(),
                    properties.getClientId(),
                    properties.getClientSecret())
                    .execute();

            googleToken.setAccessToken(refreshResponse.getAccessToken());
            googleToken.setExpiresAt(Instant.now().plusSeconds(refreshResponse.getExpiresInSeconds()));
            return googleTokenRepository.save(googleToken);
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao renovar Access Token do Google", e);
        }
    }
}