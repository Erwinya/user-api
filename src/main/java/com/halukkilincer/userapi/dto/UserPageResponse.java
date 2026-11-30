package com.halukkilincer.userapi.dto;

import com.halukkilincer.userapi.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;

public record UserPageResponse(
        List<UserResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static UserPageResponse from(Page<User> users) {
        return new UserPageResponse(
                users.getContent().stream().map(UserResponse::from).toList(),
                users.getNumber(),
                users.getSize(),
                users.getTotalElements(),
                users.getTotalPages()
        );
    }
}
