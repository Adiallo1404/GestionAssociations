package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import gestionAssociations.entity.UserEntity.GlobalRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    private GlobalRole globalRole;

    // Set automatically by the server on creation — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateCreation;

    // Managed via dedicated activation endpoint — not writable directly
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean active;
}