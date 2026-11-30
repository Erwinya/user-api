package com.halukkilincer.userapi.service;

import com.halukkilincer.userapi.dto.CreateUserRequest;
import com.halukkilincer.userapi.dto.UpdateUserRequest;
import com.halukkilincer.userapi.dto.UserPageResponse;
import com.halukkilincer.userapi.dto.UserResponse;
import com.halukkilincer.userapi.entity.User;
import com.halukkilincer.userapi.exception.ConflictException;
import com.halukkilincer.userapi.exception.NotFoundException;
import com.halukkilincer.userapi.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserPageResponse findAll(String name, String email, int page, int size) {
        String nameFilter = normalizeFilter(name);
        String emailFilter = normalizeFilter(email);
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());

        Page<User> users;
        if (nameFilter != null && emailFilter != null) {
            users = userRepository.findByNameContainingIgnoreCaseAndEmailContainingIgnoreCase(
                    nameFilter, emailFilter, pageable);
        } else if (nameFilter != null) {
            users = userRepository.findByNameContainingIgnoreCase(nameFilter, pageable);
        } else if (emailFilter != null) {
            users = userRepository.findByEmailContainingIgnoreCase(emailFilter, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }
        return UserPageResponse.from(users);
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return UserResponse.from(requireUser(id));
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String email = request.email();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already in use: " + email);
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(email);
        return save(user, email);
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = requireUser(id);
        String email = request.email();
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("Email already in use: " + email);
        }
        user.setName(request.name());
        user.setEmail(email);
        return save(user, email);
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("User not found: " + id);
        }
        userRepository.deleteById(id);
    }

    private User requireUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    private UserResponse save(User user, String email) {
        try {
            return UserResponse.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Email already in use: " + email, ex);
        }
    }

    private static String normalizeFilter(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
