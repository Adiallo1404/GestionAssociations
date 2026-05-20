package gestionAssociations.services;

import gestionAssociations.dto.DepenseProjetDto;
import gestionAssociations.dto.PartenaireProjetDto;
import gestionAssociations.dto.ProjetDto;
import gestionAssociations.dto.filter.ProjetFilter;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProjetService {

    // ── Projets ──────────────────────────────────────────────────────────────
    ProjetDto createProjet(@Valid ProjetDto projetDto);

    ProjetDto updateProjet(Long id, @Valid ProjetDto projetDto);

    ProjetDto getProjetById(Long id);

    ProjetDto deleteProjet(Long id);

    Page<ProjetDto> getProjetsByFilters(ProjetFilter filter, Pageable pageable);

    // ── Dépenses ─────────────────────────────────────────────────────────────
    DepenseProjetDto addDepense(Long projetId, @Valid DepenseProjetDto dto);

    DepenseProjetDto updateDepense(Long depenseId, @Valid DepenseProjetDto dto);

    DepenseProjetDto deleteDepense(Long depenseId);

    List<DepenseProjetDto> getDepensesByProjet(Long projetId);

    // ── Partenaires ──────────────────────────────────────────────────────────
    PartenaireProjetDto addPartenaire(Long projetId, @Valid PartenaireProjetDto dto);

    PartenaireProjetDto updatePartenaire(Long partenaireId, @Valid PartenaireProjetDto dto);

    PartenaireProjetDto deletePartenaire(Long partenaireId);

    List<PartenaireProjetDto> getPartenairesByProjet(Long projetId);
}