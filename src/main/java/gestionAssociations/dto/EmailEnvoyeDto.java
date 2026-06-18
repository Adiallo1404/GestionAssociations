package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
public class EmailEnvoyeDto {

    private Long id;

    @Size(max = 100, message = "Sender name must not exceed 100 characters")
    private String nomExpediteur;

    @NotBlank(message = "Recipient is required")
    @Email(message = "Recipient must be a valid email address")
    @Size(max = 255, message = "Recipient must not exceed 255 characters")
    private String destinataire;

    @NotBlank(message = "Subject is required")
    @Size(max = 255, message = "Subject must not exceed 255 characters")
    private String sujet;

    @Size(max = 5000, message = "Content must not exceed 5000 characters")
    private String contenu;

    private Long associationId;

    // Set automatically by the server on creation — not writable by the client
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateEnvoi;

    private String statutEnvoi;
}