package gestionAssociations.dto;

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

    Long id;

    @NotBlank(message = "Le destinataire est obligatoire")
    @Email(message = "Le destinataire doit être une adresse email valide")
    @Size(max = 255, message = "Le destinataire ne peut pas dépasser 255 caractères")

    String destinataire;

    @NotBlank(message = "Le sujet est obligatoire")
    @Size(max = 255, message = "Le sujet ne peut pas dépasser 255 caractères")
    String sujet;

    @Size(max = 5000, message = "Le corps du message ne peut pas dépasser 2500 caractères")
    String contenu;

    Long associationId;

    LocalDateTime dateEnvoi;
}