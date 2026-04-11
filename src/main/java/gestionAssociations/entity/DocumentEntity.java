package gestionAssociations.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"association", "uploadePar", "member"})

public class DocumentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @NotBlank(message = "Le nom du fichier est obligatoire")
    @Column(name = "nom_fichier", nullable = false, length = 255)
    String nomFichier;

    // URL publique pour télécharger le fichier (générée automatiquement)
    @Column(name = "url_stockage", nullable = false, length = 500)
    String urlStockage;

    // Chemin physique du fichier sur le serveur
    @Column(name = "chemin_fichier", length = 500)
    String cheminFichier;

    @Column(name = "nom_original", length = 255)
    String nomOriginal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    TypeDocument typeDocument = TypeDocument.AUTRE;

    @Enumerated(EnumType.STRING)
    @Column(name = "format_fichier", nullable = false, length = 10)
    FormatFichier formatFichier;

    @Column(name = "taille_octets")
    Long tailleOctets;

    @Column(name = "date_upload", updatable = false)
    LocalDateTime dateUpload;

    @Column(name = "date_expiration_lien")
    LocalDateTime dateExpirationLien;

    @Column(name = "lien_partage", length = 500)
    String lienPartage;

    @Column(name = "nombre_telechargements")
    @Builder.Default
    Integer nombreTelechargements = 0;

    @Column(nullable = false)
    @Builder.Default
    Boolean actif = true;

    // 🔵 Association
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false, foreignKey = @ForeignKey(name = "fk_document_association"))
    AssociationEntity association;

    // 🔵 Uploadé par (UserEntity)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploade_par", foreignKey = @ForeignKey(name = "fk_document_user"))
    UserEntity uploadePar;

    // 🔵 Optionnel : lié à un membre spécifique
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", foreignKey = @ForeignKey(name = "fk_document_member"))
    MemberEntity member;

    @PrePersist
    public void prePersist() {
        this.dateUpload = LocalDateTime.now();
    }

    public enum TypeDocument {
        PROCES_VERBAL,
        STATUTS,
        COMPTABILITE,
        PHOTO_EVENEMENT,
        JUSTIFICATIF_COTISATION,
        AUTRE
    }

    public enum FormatFichier {
        PDF, WORD, EXCEL, PNG, JPG, AUTRE
    }
}
