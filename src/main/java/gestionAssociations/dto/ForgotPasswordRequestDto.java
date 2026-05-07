package gestionAssociations.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPasswordRequestDto {

    @Email(message = "Format email invalide")
    @NotBlank(message = "Email obligatoire")
    private String email;
}
