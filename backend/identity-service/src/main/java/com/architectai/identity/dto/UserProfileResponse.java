package com.architectai.identity.dto;

import java.util.UUID;

public record UserProfileResponse(UUID id, String email, String name) {
}
