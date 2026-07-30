package com.devitalino.mail_archive.dto.response;

import lombok.Builder;

@Builder
public record AuthTokenResponse(
        String accessToken,
        String tokenType,
        String userId,
        String email
) {
}
