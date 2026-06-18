package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailCodeDto {

    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Code is required")
    @Size(max = 10, message = "Code must not exceed 10 characters")
    private String code;

    // Set automatically by the server on creation — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateEnvoi;

    // Set automatically by the server — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateExpiration;

    @NotNull(message = "User is required")
    private Long userId;
}