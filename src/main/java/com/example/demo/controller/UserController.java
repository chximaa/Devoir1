package com.example.demo.controller;

import com.example.demo.dto.PageResponse;
import com.example.demo.dto.UserCreate;
import com.example.demo.dto.UserPreview;
import com.example.demo.dto.UserUpdate;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) { this.service = service; }

    @GetMapping
    public PageResponse<UserPreview> list(
            @RequestParam(name = "page", defaultValue = "1") @Min(1) int page,
            @RequestParam(name = "limit", defaultValue = "10") @Min(1) @Max(100) int limit) {
        return service.list(page, limit);
    }

    @GetMapping("/{id}")
    public User get(@PathVariable("id") UUID id) { return service.find(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@Valid @RequestBody UserCreate request) {
        return service.create(request);
    }

    @PatchMapping("/{id}")
    public User update(@PathVariable("id") UUID id, @Valid @RequestBody UserUpdate request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, UUID> delete(@PathVariable("id") UUID id) {
        service.delete(id);
        return Map.of("id", id);
    }
}
