package gestionAssociations.services;

import gestionAssociations.dto.DepenseProjetDto;
import gestionAssociations.dto.PartenaireProjetDto;
import gestionAssociations.dto.ProjetDto;
import gestionAssociations.dto.filter.ProjetFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProjetService {

    /**
     * Creates a new project for an association.
     * Throws an exception if a project with the same name already exists in the association.
     *
     * @param dto the project data to create
     * @return the created project
     */
    ProjetDto createProjet(ProjetDto dto);

    /**
     * Updates an existing project by its ID.
     * Throws an exception if the project is not found.
     *
     * @param id  the ID of the project to update
     * @param dto the updated project data
     * @return the updated project
     */
    ProjetDto updateProjet(Long id, ProjetDto dto);

    /**
     * Retrieves a project by its ID, including its expenses and partners.
     * Throws an exception if the project is not found.
     *
     * @param id the ID of the project
     * @return the project found
     */
    ProjetDto getProjetById(Long id);

    /**
     * Deletes a project by its ID, including all its expenses and partners.
     * Throws an exception if the project is not found.
     *
     * @param id the ID of the project to delete
     */
    void deleteProjet(Long id);

    /**
     * Returns a paginated list of projects matching the given filter criteria.
     *
     * @param filter   the filter criteria
     * @param pageable pagination and sorting information
     * @return a page of matching projects
     */
    Page<ProjetDto> getProjetsByFilters(ProjetFilter filter, Pageable pageable);

    /**
     * Adds an expense to an existing project.
     * Throws an exception if the project is not found.
     *
     * @param projetId the ID of the project
     * @param dto      the expense data to add
     * @return the created expense
     */
    DepenseProjetDto addDepense(Long projetId, DepenseProjetDto dto);

    /**
     * Updates an existing expense by its ID.
     * Throws an exception if the expense is not found.
     *
     * @param depenseId the ID of the expense to update
     * @param dto       the updated expense data
     * @return the updated expense
     */
    DepenseProjetDto updateDepense(Long depenseId, DepenseProjetDto dto);

    /**
     * Deletes an expense by its ID.
     * Throws an exception if the expense is not found.
     *
     * @param depenseId the ID of the expense to delete
     */
    void deleteDepense(Long depenseId);

    /**
     * Returns all expenses for a given project.
     *
     * @param projetId the ID of the project
     * @return list of expenses
     */
    List<DepenseProjetDto> getDepensesByProjet(Long projetId);

    /**
     * Adds a partner to an existing project.
     * Throws an exception if the project is not found.
     *
     * @param projetId the ID of the project
     * @param dto      the partner data to add
     * @return the created partner
     */
    PartenaireProjetDto addPartenaire(Long projetId, PartenaireProjetDto dto);

    /**
     * Updates an existing partner by its ID.
     * Throws an exception if the partner is not found.
     *
     * @param partenaireId the ID of the partner to update
     * @param dto          the updated partner data
     * @return the updated partner
     */
    PartenaireProjetDto updatePartenaire(Long partenaireId, PartenaireProjetDto dto);

    /**
     * Deletes a partner by its ID.
     * Throws an exception if the partner is not found.
     *
     * @param partenaireId the ID of the partner to delete
     */
    void deletePartenaire(Long partenaireId);

    /**
     * Returns all partners for a given project.
     *
     * @param projetId the ID of the project
     * @return list of partners
     */
    List<PartenaireProjetDto> getPartenairesByProjet(Long projetId);
}