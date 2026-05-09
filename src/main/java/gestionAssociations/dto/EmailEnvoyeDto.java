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

    @NotBlank(message = "Le nom de l'expéditeur est obligatoire")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères")
    String nomExpediteur;

    @NotBlank(message = "Le destinataire est obligatoire")
    @Email(message = "Le destinataire doit être une adresse email valide")
    @Size(max = 255, message = "Le destinataire ne peut pas dépasser 255 caractères")
    String destinataire;

    @NotBlank(message = "Le sujet est obligatoire")
    @Size(max = 255, message = "Le sujet ne peut pas dépasser 255 caractères")
    String sujet;

    @Size(max = 5000, message = "Le corps du message ne peut pas dépasser 5000 caractères")
    String contenu;

    Long associationId;

    LocalDateTime dateEnvoi;

    String statutEnvoi;
}