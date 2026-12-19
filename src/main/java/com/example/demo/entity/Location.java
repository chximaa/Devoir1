package com.example.demo.entity;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.*;

@Embeddable
public record Location(
    @NotNull @Size(min = 5, max = 100) String street,
    @NotNull @Size(min = 2, max = 30) String city,
    @NotNull @Size(min = 2, max = 30) String state,
    @NotNull @Size(min = 2, max = 30) String country,
    @NotNull @Pattern(regexp = "^[+-](0?\\d|1[0-4]):[0-5]\\d$") String timezone) {}
