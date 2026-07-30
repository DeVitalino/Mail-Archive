package com.devitalino.mail_archive.gmail;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.mailarchive.api.domain.entity.GoogleToken;
import com.mailarchive.api.domain.entity.User;
import com.mailarchive.api.exception.GmailApiException;
import com.mailarchive.api.repository.GoogleTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class GmailClientFactory {

    private static final String APPLICATION_NAME = "mailarchive API";

    private final GoogleTokenRepository googleTokenRepository;
    private final GoogleOAuthService googleOAuthService;

    public Gmail buildClientFor(User user) {
        GoogleToken token = googleTokenRepository.findByUserId(user.getId())
                .orElseThrow(() -> new GmailApiException("Usuario nao possui tokens Google. Refaça o login OAuth."));

        GoogleToken freshToken = googleOAuthService.ensureFreshToken(token);

        HttpRequestInitializer requestInitializer = request -> {
            request.getHeaders().setAuthorization("Bearer " + freshToken.getAccessToken());
        };

        try {
            return new Gmail.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    requestInitializer)
                    .setApplicationName(APPLICATION_NAME)
                    .build();
        } catch (Exception e) {
            throw new GmailApiException("Falha ao construir cliente da Gmail API", e);
        }
    }
}
