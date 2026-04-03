package com.zorvyn.financedashboard.service;

import com.zorvyn.financedashboard.dto.request.RoleUpdateRequest;
import com.zorvyn.financedashboard.dto.request.StatusUpdateRequest;
import com.zorvyn.financedashboard.dto.request.UpdateUserRequest;
import com.zorvyn.financedashboard.dto.response.PagedResponse;
import com.zorvyn.financedashboard.dto.response.UserResponse;
import com.zorvyn.financedashboard.entity.User;
import com.zorvyn.financedashboard.enums.Role;
import com.zorvyn.financedashboard.exception.DuplicateResourceException;
import com.zorvyn.financedashboard.exception.ResourceNotFoundException;
import com.zorvyn.financedashboard.repository.UserRepository;
import com.zorvyn.financedashboard.util.MapperUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public UserService(UserRepository userRepository, CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> getAllUsers(int page, int size, String sort) {
        validatePagination(page, size);
        Pageable pageable = PageRequest.of(page, size, parseSort(sort, "createdAt"));
        Page<UserResponse> responsePage = userRepository.findAll(pageable).map(MapperUtil::toUserResponse);
        return PagedResponse.from(responsePage);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return MapperUtil.toUserResponse(getUser(id));
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = getUser(id);
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("Email already exists");
        }
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        logger.info("User updated: id={}", id);
        return MapperUtil.toUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateRole(Long id, RoleUpdateRequest request) {
        User currentUser = currentUserService.getCurrentUser();
        User user = getUser(id);
        if (currentUser.getId().equals(id)) {
            throw new IllegalArgumentException("Admin cannot change their own role");
        }
        ensureAtLeastOneActiveAdmin(user, request.role(), user.isActive(), false);
        user.setRole(request.role());
        logger.info("User role changed: id={}, newRole={}", id, request.role());
        return MapperUtil.toUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateStatus(Long id, StatusUpdateRequest request) {
        User currentUser = currentUserService.getCurrentUser();
        User user = getUser(id);
        if (currentUser.getId().equals(id) && !request.active()) {
            throw new IllegalArgumentException("Admin cannot deactivate their own account");
        }
        ensureAtLeastOneActiveAdmin(user, user.getRole(), request.active(), false);
        user.setActive(request.active());
        logger.info("User status changed: id={}, active={}", id, request.active());
        return MapperUtil.toUserResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        User currentUser = currentUserService.getCurrentUser();
        User user = getUser(id);
        if (currentUser.getId().equals(id)) {
            throw new IllegalArgumentException("Admin cannot delete their own account");
        }
        ensureAtLeastOneActiveAdmin(user, user.getRole(), user.isActive(), true);
        userRepository.delete(user);
        logger.info("User deleted: id={}", id);
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void ensureAtLeastOneActiveAdmin(User user, Role nextRole, boolean nextActive, boolean deleting) {
        boolean currentlyActiveAdmin = user.getRole() == Role.ADMIN && user.isActive();
        boolean remainsActiveAdmin = !deleting && nextRole == Role.ADMIN && nextActive;
        if (currentlyActiveAdmin && !remainsActiveAdmin && userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1) {
            throw new IllegalArgumentException("System must always have at least one active admin");
        }
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page must be greater than or equal to 0");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Size must be between 1 and 100");
        }
    }

    private Sort parseSort(String sort, String defaultField) {
        String resolvedSort = (sort == null || sort.isBlank()) ? defaultField + ",asc" : sort;
        String[] parts = resolvedSort.split(",");
        String property = parts[0].trim();
        Sort.Direction direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return Sort.by(direction, property);
    }
}
