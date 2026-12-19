package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;
    public String title = "";
    public String firstName;
    public String lastName;
    @Column(unique = true)
    public String email;
    public String organization;
    public LocalDate dateOfBirth;
    public Instant registerDate = Instant.now();
    public String phone;
    public String picture;
    @Embedded
    public Location location;
}
