package com.example.demo.service;

import com.example.demo.dto.PageResponse;
import com.example.demo.dto.UserCreate;
import com.example.demo.dto.UserPreview;
import com.example.demo.dto.UserUpdate;
import com.example.demo.entity.User;
import com.example.demo.exception.DuplicateEmailException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.UserRepository;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository repo;

    public UserService(UserRepository repo) { this.repo = repo; }

    public User find(UUID id) {
        return repo.findById(id).orElseThrow(NotFoundException::new);
    }

    public PageResponse<UserPreview> list(int page, int limit) {
        var result = repo.findAll(PageRequest.of(page - 1, limit, Sort.by("registerDate")));
        return new PageResponse<>(result.map(UserPreview::of).getContent(),
                result.getTotalElements(), page, limit);
    }

    @Transactional
    public User create(UserCreate request) {
        if (repo.existsByEmail(request.email()))
            throw new DuplicateEmailException();
        var user = new User();
        user.title = request.title() == null ? "" : request.title();
        user.firstName = request.firstName();
        user.lastName = request.lastName();
        user.email = request.email();
        user.organization = request.organization();
        user.dateOfBirth = request.dateOfBirth();
        user.phone = request.phone();
        user.picture = request.picture();
        user.location = request.location();
        return repo.save(user);
    }

    @Transactional
    public User update(UUID id, UserUpdate request) {
        var user = find(id);
        if (request.title() != null) user.title = request.title();
        if (request.firstName() != null) user.firstName = request.firstName();
        if (request.lastName() != null) user.lastName = request.lastName();
        if (request.organization() != null) user.organization = request.organization();
        if (request.dateOfBirth() != null) user.dateOfBirth = request.dateOfBirth();
        if (request.phone() != null) user.phone = request.phone();
        if (request.picture() != null) user.picture = request.picture();
        if (request.location() != null) user.location = request.location();
        return repo.save(user);
    }

    @Transactional
    public void delete(UUID id) {
        repo.delete(find(id));
    }
}
