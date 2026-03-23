package com.company.recruitment.service;

import com.company.recruitment.dto.PageResponse;
import com.company.recruitment.dto.UserDto;
import com.company.recruitment.dto.UserUpdateRequest;

import java.util.UUID;

public interface UserService {

    UserDto getUserById(UUID id);

    UserDto getUserByEmail(String email);

    PageResponse<UserDto> getAllUsers(int page, int size, String sortBy, String direction);

    PageResponse<UserDto> getUsersByRole(String role, int page, int size);

    UserDto updateUser(UUID id, UserUpdateRequest request);

    void deactivateUser(UUID id);

    void activateUser(UUID id);
}
