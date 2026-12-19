package com.example.demo.dto;

import com.example.demo.entity.Location;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record UserCreate(
    @Pattern(regexp = "mr|miss|dr|") String title,
    @NotBlank @Size(min = 2, max = 50) String firstName,
    @NotBlank @Size(min = 2, max = 50) String lastName,
    @NotBlank @Email String email,
    @Size(min = 2, max = 100) String organization,
    @PastOrPresent LocalDate dateOfBirth,
    String phone,
    String picture,
    @Valid Location location) {

    @AssertTrue
    public boolean isDateValid() {
        return dateOfBirth == null || !dateOfBirth.isBefore(LocalDate.of(1900, 1, 1));
    }
}
