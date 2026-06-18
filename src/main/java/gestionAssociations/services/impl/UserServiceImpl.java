package gestionAssociations.services.impl;

import gestionAssociations.dto.CreateUserDto;
import gestionAssociations.dto.UserAssociationRoleDto;
import gestionAssociations.dto.UserDto;
import gestionAssociations.dto.filter.UserFilter;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.UserMapper;
import gestionAssociations.repository.UserRepository;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.UserAssociationRoleService;
import gestionAssociations.services.UserService;
import gestionAssociations.utils.ValidationUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserServiceImpl implements UserService {

    static final String USER = "User";

    UserAssociationRoleService userAssociationRoleService;
    UserRepository             userRepository;
    UserMapper                 userMapper;
    PasswordEncoder            passwordEncoder;
    SecurityUtils              securityUtils;

    @Override
    public UserDto createUser(CreateUserDto dto) {

        ValidationUtils.validateEmail(dto.getEmail());

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + dto.getEmail());
        }

        UserEntity entity = UserEntity.builder()
                .email(dto.getEmail())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .globalRole(dto.getGlobalRole() != null ? dto.getGlobalRole() : UserEntity.GlobalRole.USER)
                .password(passwordEncoder.encode(dto.getPassword()))
                .active(true)
                .build();

        UserEntity saved = userRepository.save(entity);

        // Automatically assign the user to an association after account creation
        if (dto.getAssociationId() != null && dto.getRoleId() != null) {
            UserAssociationRoleDto roleDto = new UserAssociationRoleDto();
            roleDto.setUserId(saved.getId());
            roleDto.setAssociationId(dto.getAssociationId());
            roleDto.setRoleId(dto.getRoleId());
            userAssociationRoleService.assignRole(roleDto);
        }

        log.info("createUser ok - id: {}", saved.getId());
        return userMapper.toDto(saved);
    }

    @Override
    public UserDto updateUser(Long id, UserDto dto) {

        UserEntity existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));

        // Delegate field mapping to the mapper to avoid manual setter chains
        userMapper.updateEntity(dto, existing);

        // Only SUPER_ADMIN can change the global role
        if (dto.getGlobalRole() != null && securityUtils.isSuperAdmin()) {
            existing.setGlobalRole(dto.getGlobalRole());
        }

        UserEntity updated = userRepository.save(existing);
        log.info("updateUser ok - id: {}", updated.getId());
        return userMapper.toDto(updated);
    }

    @Override
    public UserDto updateMyProfile(UserDto dto) {

        Long currentUserId = securityUtils.getCurrentUserId();
        UserEntity existing = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException(USER, currentUserId));

        // Users can only update their own first and last name
        if (dto.getFirstName() != null) existing.setFirstName(dto.getFirstName());
        if (dto.getLastName()  != null) existing.setLastName(dto.getLastName());

        UserEntity updated = userRepository.save(existing);
        log.info("updateMyProfile ok - id: {}", updated.getId());
        return userMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getMyProfile() {
        Long currentUserId = securityUtils.getCurrentUserId();
        UserEntity entity = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException(USER, currentUserId));
        log.info("getMyProfile ok - id: {}", currentUserId);
        return userMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));
        log.info("getUserById ok - id: {}", id);
        return userMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserByEmail(String email) {
        ValidationUtils.validateEmail(email);
        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(USER, email));
        log.info("getUserByEmail ok - email: {}", email);
        return userMapper.toDto(entity);
    }

    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException(USER, id);
        }
        userRepository.deleteById(id);
        log.info("deleteUser ok - id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> searchUsers(UserFilter filter, Pageable pageable) {

        if (securityUtils.isAdmin()) {
            // Admins can only see users from their own association
            Long adminAssocId = securityUtils.getCurrentUserAssociationId();
            if (adminAssocId == null) {
                return Page.empty(pageable);
            }
            filter = filter.toBuilder()
                    .associationId(adminAssocId)
                    .build();
        }

        return userRepository
                .findAllByFilters(filter, pageable)
                .map(userMapper::toDto);
    }

    @Override
    public void changePassword(Long userId, String newPassword) {

        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }

        // Only SUPER_ADMIN or the user themselves can change a password
        Long currentUserId = securityUtils.getCurrentUserId();
        if (!securityUtils.isSuperAdmin() && !currentUserId.equals(userId)) {
            throw new AccessDeniedException("Access denied: you can only change your own password");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(USER, userId));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("changePassword ok - id: {}", userId);
    }
}