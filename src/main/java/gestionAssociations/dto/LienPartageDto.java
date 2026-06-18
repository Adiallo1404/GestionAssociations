package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LienPartageDto {

    private Long id;

    // Generated server-side — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String token;

    @NotNull(message = "Expiration date is required")
    @Future(message = "Expiration date must be in the future")
    private LocalDateTime dateExpiration;

    @Min(value = 1, message = "Max access count must be at least 1")
    private Integer nombreAccesMax;

    // Incremented server-side on each access — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer nombreAccesActuel;

    // Managed via dedicated activation endpoint — not writable directly
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean actif;

    @NotNull(message = "Document ID is required")
    private Long documentId;

    // Set from the authenticated user context — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long creeParId;
}