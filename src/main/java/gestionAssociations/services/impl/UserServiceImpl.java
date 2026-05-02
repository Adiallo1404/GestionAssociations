package gestionAssociations.services.impl;

import gestionAssociations.dto.CreateUserDto;
import gestionAssociations.dto.UserDto;
import gestionAssociations.dto.filter.UserFilter;
import org.springframework.security.crypto.password.PasswordEncoder;
import gestionAssociations.entity.UserEntity;
import gestionAssociations.exception.ResourceNotFoundException;
import gestionAssociations.mapper.UserMapper;
import gestionAssociations.repository.UserRepository;
import gestionAssociations.services.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserServiceImpl implements UserService {

    static final String USER = "User";

    final UserRepository userRepository;
    final UserMapper userMapper;
    final PasswordEncoder passwordEncoder;

    @Override
    public UserDto createUser(CreateUserDto dto) {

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

        log.info("createUser ok - id: {}", saved.getId());

        return userMapper.toDto(saved);
    }

    @Override
    public UserDto updateUser(Long id, UserDto userDto) {

        UserEntity existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));

        /* Mise à jour champ par champ (IMPORTANT) */

        existing.setFirstName(userDto.getFirstName());
        existing.setLastName(userDto.getLastName());
        existing.setActive(userDto.getActive());

        if (userDto.getGlobalRole() != null) {
            existing.setGlobalRole(UserEntity.GlobalRole.valueOf(userDto.getGlobalRole()));
        }

        UserEntity updated = userRepository.save(existing);

        log.info("updateUser ok - id: {}", updated.getId());

        return userMapper.toDto(updated);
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
