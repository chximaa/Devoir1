package com.example.demo.dto;

import com.example.demo.entity.User;
import java.util.UUID;

public record UserPreview(UUID id, String title, String firstName, String lastName, String picture) {
    public static UserPreview of(User u) {
        return new UserPreview(u.id, u.title, u.firstName, u.lastName, u.picture);
    }
}
