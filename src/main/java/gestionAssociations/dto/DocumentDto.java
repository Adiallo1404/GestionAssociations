package gestionAssociations.dto;

import gestionAssociations.entity.DocumentEntity.FormatFichier;
import gestionAssociations.entity.DocumentEntity.TypeDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDto {

    Long id;

    String nomFichier;

    String urlStockage;

    String cheminFichier;

    String nomOriginal;

    TypeDocument typeDocument;

    FormatFichier formatFichier;

    Long tailleOctets;

    LocalDateTime dateUpload;

    LocalDateTime dateExpirationLien;

    String lienPartage;

    Integer nombreTelechargements;

    Boolean actif;

    Long associationId;

    String associationName;

    Long uploadeParId;

    Long memberId;
}