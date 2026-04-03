package com.zorvyn.financedashboard.service;

import com.zorvyn.financedashboard.dto.request.UpdateProfileRequest;
import com.zorvyn.financedashboard.dto.response.UserResponse;
import com.zorvyn.financedashboard.entity.User;
import com.zorvyn.financedashboard.exception.DuplicateResourceException;
import com.zorvyn.financedashboard.repository.UserRepository;
import com.zorvyn.financedashboard.util.MapperUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;

    public ProfileService(CurrentUserService currentUserService, UserRepository userRepository) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile() {
        return MapperUtil.toUserResponse(currentUserService.getCurrentUser());
    }

    @Transactional
    public UserResponse updateProfile(UpdateProfileRequest request) {
        User currentUser = currentUserService.getCurrentUser();
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, currentUser.getId())) {
            throw new DuplicateResourceException("Email already exists");
        }
        currentUser.setFullName(request.fullName().trim());
        currentUser.setEmail(email);
        return MapperUtil.toUserResponse(userRepository.save(currentUser));
    }
}
