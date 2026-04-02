package com.cinehub.backend.service;

import com.cinehub.backend.dto.admin.UserRoleUpdateRequest;
import com.cinehub.backend.dto.admin.UserSummaryResponse;

import java.util.List;

public interface UserManagementService {

    List<UserSummaryResponse> getAllUsers();

    UserSummaryResponse updateRole(Long userId, UserRoleUpdateRequest request);
}

