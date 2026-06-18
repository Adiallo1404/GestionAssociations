package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import gestionAssociations.enums.Permission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleDto {

    Long id;

    @NotBlank(message = "Role name is required")
    @Size(max = 50, message = "Role name must not exceed 50 characters")
    String name;

    @Size(max = 255)
    String description;

    @Size(max = 100)
    String externalReference;

    // Set prevents duplicate permissions
    @Builder.Default
    Set<Permission> permissions = new HashSet<>();

    // Set automatically by the server — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    LocalDateTime creationDate;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    LocalDateTime modificationDate;
}