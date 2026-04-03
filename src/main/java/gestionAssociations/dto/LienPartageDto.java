package gestionAssociations.dto;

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

    Long id;

    String token;

    LocalDateTime dateExpiration;

    Integer nombreAccesMax;

    Integer nombreAccesActuel;

    Boolean actif;

    Long documentId;

    Long creeParId;
}