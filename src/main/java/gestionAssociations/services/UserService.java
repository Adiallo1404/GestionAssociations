package gestionAssociations.services;

import gestionAssociations.dto.CreateUserDto;
import gestionAssociations.dto.UserDto;
import gestionAssociations.dto.filter.UserFilter;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserDto createUser(@Valid CreateUserDto dto);

    UserDto updateUser(Long id, @Valid UserDto userDto);

    UserDto getUserById(Long id);

    UserDto getUserByEmail(String email);

    UserDto deleteUser(Long id);

    Page<UserDto> searchUsers(UserFilter filter, Pageable pageable);

    UserDto getMyProfile();

    UserDto updateMyProfile(@Valid UserDto userDto);

    void changePassword(Long userId, String newPassword);
}