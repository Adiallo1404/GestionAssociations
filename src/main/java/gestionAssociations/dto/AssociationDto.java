package gestionAssociations.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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
public class AssociationDto {

    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @Size(max = 150, message = "City must not exceed 150 characters")
    private String city;

    @Pattern(
            regexp = "^[A-Z]{3}$",
            message = "Reference currency must be a three-letter currency code"
    )
    private String referenceCurrency;

    @jakarta.validation.constraints.Positive
    private Long parentAssociationId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dateCreation;
}