package gestionAssociations.services.impl;

import gestionAssociations.dto.UserDto;
import gestionAssociations.dto.filter.UserFilter;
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

    @Override
    public UserDto createUser(UserDto userDto) {

        /* Mapping du DTO en entité puis persistance en base */
        UserEntity saved = userRepository.save(userMapper.toEntity(userDto));

        log.info("createUser end ok - id: {}, user: {}", saved.getId(), saved);

        return userMapper.toDto(saved);
    }

    @Override
    public UserDto updateUser(Long id, UserDto userDto) {

        /* Vérification de l'existence de l'utilisateur */
        userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(USER, id));

        /* Mise à jour : on force l'id pour éviter toute incohérence */
        userDto.setId(id);
        UserEntity updated = userRepository.save(userMapper.toEntity(userDto));

        log.info("updateUser end ok - id: {}, user: {}", updated.getId(), updated);

        return userMapper.toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {

        /* Récupération de l'utilisateur par son identifiant */
        UserDto userDto = userMapper.toDto(
                userRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(USER, id))
        );

        log.info("getUserById end ok - id: {}, user: {}", userDto.getId(), userDto);

        return userDto;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserByEmail(String email) {

        /* Récupération de l'utilisateur par son adresse email */
        UserDto userDto = userMapper.toDto(
                userRepository.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException(USER, email))
        );

        log.info("getUserByEmail end ok - email: {}, user: {}", userDto.getEmail(), userDto);

        return userDto;
    }

    @Override
    public UserDto deleteUser(Long id) {

        /* Récupération de l'utilisateur avant suppression pour le retourner */
        UserDto deletedUser = getUserById(id);

        /* Suppression de l'entité en base */
        userRepository.deleteById(id);

        log.info("deleteUser end ok - id: {}, user: {}", id, deletedUser);

        return deletedUser;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> getUsersByFilters(UserFilter filter, Pageable pageable) {

        /* Recherche paginée avec les filtres dynamiques QueryDSL */
        Page<UserDto> users = userRepository
                .findAllByFilters(filter, pageable)
                .map(userMapper::toDto);

        log.info("getUsersByFilters end ok - filter: {}, total: {}", filter, users.getTotalElements());

        return users;
    }
}
