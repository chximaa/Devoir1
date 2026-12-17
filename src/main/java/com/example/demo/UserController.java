package com.example.demo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserRepository repo;

    public UserController(UserRepository repo) { this.repo = repo; }

    private User find(UUID id) {
        return repo.findById(id).orElseThrow(NotFoundException::new);
    }

    @GetMapping
    public PageResponse<UserPreview> list(
            @RequestParam(name = "page", defaultValue = "1") @Min(1) int page,
            @RequestParam(name = "limit", defaultValue = "10") @Min(1) @Max(100) int limit) {
        var result = repo.findAll(PageRequest.of(page - 1, limit, Sort.by("registerDate")));
        return new PageResponse<>(result.map(UserPreview::of).getContent(),
                result.getTotalElements(), page, limit);
    }

    @GetMapping("/{id}")
    public User get(@PathVariable("id") UUID id) { return find(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@Valid @RequestBody UserCreate b) {
        if (repo.existsByEmail(b.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        var u = new User();
        u.title = b.title() == null ? "" : b.title();
        u.firstName = b.firstName();
        u.lastName = b.lastName();
        u.email = b.email();
        u.organization = b.organization();
        u.dateOfBirth = b.dateOfBirth();
        u.phone = b.phone();
        u.picture = b.picture();
        u.location = b.location();
        return repo.save(u);
    }

    @PatchMapping("/{id}")
    public User update(@PathVariable("id") UUID id, @Valid @RequestBody UserUpdate b) {
        var u = find(id);
        if (b.title() != null) u.title = b.title();
        if (b.firstName() != null) u.firstName = b.firstName();
        if (b.lastName() != null) u.lastName = b.lastName();
        if (b.organization() != null) u.organization = b.organization();
        if (b.dateOfBirth() != null) u.dateOfBirth = b.dateOfBirth();
        if (b.phone() != null) u.phone = b.phone();
        if (b.picture() != null) u.picture = b.picture();
        if (b.location() != null) u.location = b.location();
        return repo.save(u);
    }

    @DeleteMapping("/{id}")
    public Map<String, UUID> delete(@PathVariable("id") UUID id) {
        repo.delete(find(id));
        return Map.of("id", id);
    }
}
