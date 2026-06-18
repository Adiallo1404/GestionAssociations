package gestionAssociations.services;

import gestionAssociations.dto.CreateUserDto;
import gestionAssociations.dto.UserDto;
import gestionAssociations.dto.filter.UserFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    /**
     * Creates a new user account.
     * Throws an exception if a user with the same email already exists.
     *
     * @param dto the user data to create
     * @return the created user
     */
    UserDto createUser(CreateUserDto dto);

    /**
     * Updates an existing user by their ID.
     * Throws an exception if the user is not found.
     *
     * @param id  the ID of the user to update
     * @param dto the updated user data
     * @return the updated user
     */
    UserDto updateUser(Long id, UserDto dto);

    /**
     * Retrieves a user by their ID.
     * Throws an exception if the user is not found.
     *
     * @param id the ID of the user
     * @return the user found
     */
    UserDto getUserById(Long id);

    /**
     * Retrieves a user by their email address.
     * Throws an exception if the user is not found.
     *
     * @param email the email of the user
     * @return the user found
     */
    UserDto getUserByEmail(String email);

    /**
     * Deletes a user by their ID.
     * Throws an exception if the user is not found.
     *
     * @param id the ID of the user to delete
     */
    void deleteUser(Long id);

    /**
     * Returns a paginated list of users matching the given filter criteria.
     *
     * @param filter   the filter criteria
     * @param pageable pagination and sorting information
     * @return a page of matching users
     */
    Page<UserDto> searchUsers(UserFilter filter, Pageable pageable);

    /**
     * Returns the profile of the currently authenticated user.
     *
     * @return the current user's profile
     */
    UserDto getMyProfile();

    /**
     * Updates the profile of the currently authenticated user.
     *
     * @param dto the updated profile data
     * @return the updated profile
     */
    UserDto updateMyProfile(UserDto dto);

    /**
     * Changes the password of a given user.
     * The new password must be encoded before persistence.
     *
     * @param userId      the ID of the user
     * @param newPassword the new raw password to encode and save
     */
    void changePassword(Long userId, String newPassword);
}