package gestionAssociations.entity;

import gestionAssociations.enums.FormatFichier;
import gestionAssociations.enums.TypeDocument;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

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
    private Long id;

    @Column(name = "nom_fichier", nullable = false, length = 255)
    private String nomFichier;

    // Public URL for downloading the file (auto-generated)
    @Column(name = "url_stockage", nullable = false, length = 500)
    private String urlStockage;

    // Physical path of the file on the server
    @Column(name = "chemin_fichier", length = 500)
    private String cheminFichier;

    @Column(name = "nom_original", length = 255)
    private String nomOriginal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private TypeDocument typeDocument = TypeDocument.AUTRE;

    @Enumerated(EnumType.STRING)
    @Column(name = "format_fichier", nullable = false, length = 10)
    private FormatFichier formatFichier;

    @Column(name = "taille_octets")
    private Long tailleOctets;

    // Automatically set by Hibernate on insert; never updated
    @CreationTimestamp
    @Column(name = "date_upload", updatable = false, nullable = false)
    private LocalDateTime dateUpload;

    @Column(name = "date_expiration_lien")
    private LocalDateTime dateExpirationLien;

    @Column(name = "lien_partage", length = 500)
    private String lienPartage;

    @Column(name = "nombre_telechargements", nullable = false)
    @Builder.Default
    private Integer nombreTelechargements = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean actif = true;

    // Association the document belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_document_association"))
    private AssociationEntity association;

    // User who uploaded the document
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploade_par",
            foreignKey = @ForeignKey(name = "fk_document_user"))
    private UserEntity uploadePar;

    // Optional: linked to a specific member
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id",
            foreignKey = @ForeignKey(name = "fk_document_member"))
    private MemberEntity member;
}