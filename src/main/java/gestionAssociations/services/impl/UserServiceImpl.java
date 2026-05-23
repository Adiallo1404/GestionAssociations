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
    final UserAssociationRoleService userAssociationRoleService;

    final UserRepository  userRepository;
    final UserMapper      userMapper;
    final PasswordEncoder passwordEncoder;
    final SecurityUtils   securityUtils;


    @Override
    public UserDto createUser(CreateUserDto dto) {

        ValidationUtils.validateEmail(dto.getEmail());

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email déjà utilisé");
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

        // ✅ Lien automatique avec l'association après création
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
    public UserDto updateUser(Long id, UserDto userDto) {

        UserEntity existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));

        existing.setFirstName(userDto.getFirstName());
        existing.setLastName(userDto.getLastName());
        existing.setActive(userDto.getActive());

        // ✅ Seul SUPER_ADMIN peut changer le rôle global
        if (userDto.getGlobalRole() != null && securityUtils.isSuperAdmin()) {
            existing.setGlobalRole(UserEntity.GlobalRole.valueOf(userDto.getGlobalRole()));
        }

        UserEntity updated = userRepository.save(existing);
        log.info("updateUser ok - id: {}", updated.getId());
        return userMapper.toDto(updated);
    }

    @Override
    public UserDto updateMyProfile(UserDto userDto) {

        Long currentUserId = securityUtils.getCurrentUserId();
        UserEntity existing = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException(USER, currentUserId));

        // ✅ USER ne peut modifier que firstName et lastName
        if (userDto.getFirstName() != null) existing.setFirstName(userDto.getFirstName());
        if (userDto.getLastName()  != null) existing.setLastName(userDto.getLastName());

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
        return userMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));
        return userMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserByEmail(String email) {

        // ✅ Validation email
        ValidationUtils.validateEmail(email);

        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(USER, email));
        return userMapper.toDto(entity);
    }

    @Override
    public UserDto deleteUser(Long id) {
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));
        userRepository.delete(entity);
        log.info("deleteUser ok - id: {}", id);
        return userMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> searchUsers(UserFilter filter, Pageable pageable) {

        if (securityUtils.isAdmin()) {  // isAdmin() = ADMIN strict, pas SUPER_ADMIN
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
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(USER, userId));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("changePassword ok - id: {}", userId);
    }
}