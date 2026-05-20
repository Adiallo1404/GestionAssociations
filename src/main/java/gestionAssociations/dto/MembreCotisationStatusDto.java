package gestionAssociations.dto;

import gestionAssociations.entity.CotisationEntity.StatutCotisation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembreCotisationStatusDto {

    // ── Infos membre ──────────────────────────────────────────────
    Long      memberId;
    String    firstName;
    String    lastName;
    String    email;
    String    phone;

    // ── Infos cotisation (null si aucune cotisation sur la période)
    Long             cotisationId;
    BigDecimal       montant;
    String           devise;
    StatutCotisation statut;          // null = pas de cotisation créée
    LocalDate        periodeDebut;
    LocalDate        periodeFin;
    LocalDate        dateEcheance;
    LocalDateTime    datePaiement;
    String           referencePaiement;
    BigDecimal       montantPenalite;

    // ── Champs calculés ───────────────────────────────────────────
    Boolean aCotise;   // true uniquement si statut == PAYEE
    Boolean enRetard;  // true si EN_RETARD, ou échéance dépassée et non PAYEE, ou pas de cotisation
}