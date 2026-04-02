package com.cinehub.backend.service.impl;

import com.cinehub.backend.dto.admin.UserRoleUpdateRequest;
import com.cinehub.backend.dto.admin.UserSummaryResponse;
import com.cinehub.backend.exception.BadRequestException;
import com.cinehub.backend.exception.ResourceNotFoundException;
import com.cinehub.backend.model.User;
import com.cinehub.backend.model.enums.Role;
import com.cinehub.backend.repository.UserRepository;
import com.cinehub.backend.service.UserManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserManagementServiceImpl implements UserManagementService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<UserSummaryResponse> getAllUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(this::toUserSummary)
                .toList();
    }

    @Override
    @Transactional
    public UserSummaryResponse updateRole(Long userId, UserRoleUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() == Role.ROLE_ADMIN
                && request.role() == Role.ROLE_USER
                && userRepository.countByRole(Role.ROLE_ADMIN) <= 1) {
            throw new BadRequestException("At least one admin user must remain in the system");
        }

        user.setRole(request.role());
        return toUserSummary(userRepository.save(user));
    }

    private UserSummaryResponse toUserSummary(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.isEmailVerified(),
                user.getCreatedAt()
        );
    }
}
