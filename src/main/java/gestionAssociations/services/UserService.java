package gestionAssociations.services;

import gestionAssociations.dto.UserDto;
import gestionAssociations.dto.filter.UserFilter;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserDto createUser(@Valid UserDto userDto);

    UserDto updateUser(Long id, @Valid UserDto userDto);

    UserDto getUserById(Long id);

    UserDto getUserByEmail(String email);

    UserDto deleteUser(Long id);

    Page<UserDto> getUsersByFilters(UserFilter filter, Pageable pageable);
}