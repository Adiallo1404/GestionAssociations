package gestionAssociations.ai.tool;

import gestionAssociations.dto.DepenseProjetDto;
import gestionAssociations.dto.PartenaireProjetDto;
import gestionAssociations.dto.ProjetDto;
import gestionAssociations.dto.filter.ProjetFilter;
import gestionAssociations.enums.Permission;
import gestionAssociations.enums.StatutProjet;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.ProjetService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProjectTools {

    ProjetService projetService;
    SecurityUtils securityUtils;

    private static final int MAX_PAGE_SIZE = 50;
    private static final int DEFAULT_PAGE_SIZE = 20;

    @Tool(
            name = "get_association_projects",
            description = """
                    Retrieves a paginated list of projects belonging to
                    the current association, including their status,
                    dates and project managers.
                    """
    )
    public ProjectPage getAssociationProjects(
            @ToolParam(description = "Page number, starting at zero")
            int page,

            @ToolParam(description = "Page size, between 1 and 50")
            int size,

            ToolContext toolContext
    ) {
        Long associationId = getAuthorizedAssociationId(
                toolContext,
                Permission.PROJECT_READ
        );

        ProjetFilter filter = ProjetFilter.builder()
                .associationId(associationId)
                .build();

        return findProjects(filter, associationId, page, size);
    }

    @Tool(
            name = "search_association_projects",
            description = """
                    Searches projects in the current association by name
                    and status. Use an empty name to disable name filtering
                    and ALL to retrieve projects regardless of status.
                    """
    )
    public ProjectPage searchAssociationProjects(
            @ToolParam(description = "Project name or empty string")
            String name,

            @ToolParam(description = "Project status: ALL, FUTUR, EN_COURS or TERMINE")
            ProjectStatusFilter status,

            @ToolParam(description = "Page number, starting at zero")
            int page,

            @ToolParam(description = "Page size, between 1 and 50")
            int size,

            ToolContext toolContext
    ) {
        Long associationId = getAuthorizedAssociationId(
                toolContext,
                Permission.PROJECT_READ
        );

        ProjetFilter filter = ProjetFilter.builder()
                .associationId(associationId)
                .nom(normalize(name))
                .statut(resolveStatus(status))
                .build();

        return findProjects(filter, associationId, page, size);
    }

    @Tool(
            name = "get_project_details",
            description = """
                    Retrieves detailed information about a project
                    belonging to the current association, including
                    its description, status, dates and project manager.
                    """
    )
    public ProjectDetails getProjectDetails(
            @ToolParam(description = "Unique project ID")
            Long projectId,

            ToolContext toolContext
    ) {
        Long associationId = getAuthorizedAssociationId(
                toolContext,
                Permission.PROJECT_READ
        );

        ProjetDto project = getAuthorizedProject(
                projectId,
                associationId
        );

        return toProjectDetails(project);
    }

    @Tool(
            name = "get_project_expenses",
            description = """
                    Retrieves a paginated list of expenses associated
                    with a project, including labels, amounts,
                    expense dates and descriptions.
                    Requires administrative financial permissions.
                    """
    )
    public ExpensePage getProjectExpenses(
            @ToolParam(description = "Unique project ID")
            Long projectId,

            @ToolParam(description = "Page number, starting at zero")
            int page,

            @ToolParam(description = "Page size, between 1 and 50")
            int size,

            ToolContext toolContext
    ) {
        Long associationId = getAuthorizedAssociationId(
                toolContext,
                Permission.PROJECT_READ,
                Permission.PROJECT_EXPENSE_READ,
                Permission.ASSOCIATION_FINANCIAL_READ
        );

        validatePage(page);

        ProjetDto project = getAuthorizedProject(
                projectId,
                associationId
        );

        List<DepenseProjetDto> expenses =
                projetService.getDepensesByProjet(projectId);

        expenses.forEach(expense ->
                checkProjectScope(expense.getProjetId(), projectId)
        );

        int pageSize = normalizePageSize(size);
        int from = calculateOffset(page, pageSize, expenses.size());
        int to = calculateEnd(from, pageSize, expenses.size());

        List<ExpenseDetails> content = expenses.subList(from, to)
                .stream()
                .map(this::toExpenseDetails)
                .toList();

        return new ExpensePage(
                projectId,
                project.getDevise(),
                content,
                page,
                pageSize,
                expenses.size(),
                calculateTotalPages(expenses.size(), pageSize),
                to < expenses.size()
        );
    }

    @Tool(
            name = "get_project_partners",
            description = """
                    Retrieves a paginated list of partners involved
                    in a project, including their names, types
                    and descriptions.
                    """
    )
    public PartnerPage getProjectPartners(
            @ToolParam(description = "Unique project ID")
            Long projectId,

            @ToolParam(description = "Page number, starting at zero")
            int page,

            @ToolParam(description = "Page size, between 1 and 50")
            int size,

            ToolContext toolContext
    ) {
        Long associationId = getAuthorizedAssociationId(
                toolContext,
                Permission.PROJECT_READ
        );

        validatePage(page);

        getAuthorizedProject(projectId, associationId);

        List<PartenaireProjetDto> partners =
                projetService.getPartenairesByProjet(projectId);

        partners.forEach(partner ->
                checkProjectScope(partner.getProjetId(), projectId)
        );

        int pageSize = normalizePageSize(size);
        int from = calculateOffset(page, pageSize, partners.size());
        int to = calculateEnd(from, pageSize, partners.size());

        List<PartnerDetails> content = partners.subList(from, to)
                .stream()
                .map(this::toPartnerDetails)
                .toList();

        return new PartnerPage(
                projectId,
                content,
                page,
                pageSize,
                partners.size(),
                calculateTotalPages(partners.size(), pageSize),
                to < partners.size()
        );
    }

    @Tool(
            name = "get_project_financial_summary",
            description = """
                    Analyzes the financial situation of a project.
                    Returns its planned budget, total expenses,
                    remaining budget, budget utilization percentage
                    and budget overrun status.
                    Budget utilization is not project completion progress.
                    Amounts use the project currency. Remaining budget is
                    not cash. Use the association financial summary for
                    consolidated budgets in the reference currency.
                    Requires administrative financial permissions.
                    """
    )
    public ProjectFinancialSummary getProjectFinancialSummary(
            @ToolParam(description = "Unique project ID")
            Long projectId,

            ToolContext toolContext
    ) {
        Long associationId = getAuthorizedAssociationId(
                toolContext,
                Permission.PROJECT_READ,
                Permission.PROJECT_EXPENSE_READ,
                Permission.ASSOCIATION_FINANCIAL_READ
        );

        ProjetDto project = getAuthorizedProject(
                projectId,
                associationId
        );

        BigDecimal budget = project.getBudget();
        BigDecimal totalExpenses = project.getTotalDepenses();

        BigDecimal remainingBudget = null;
        BigDecimal utilizationPercentage = null;
        BigDecimal overrunAmount = null;
        Boolean budgetExceeded = null;

        // Preserve missing financial values instead of assuming zero.
        if (budget != null && totalExpenses != null) {
            remainingBudget = budget.subtract(totalExpenses);

            budgetExceeded = totalExpenses.compareTo(budget) > 0;

            overrunAmount = totalExpenses.subtract(budget)
                    .max(BigDecimal.ZERO);

            if (budget.signum() > 0) {
                utilizationPercentage = totalExpenses
                        .multiply(BigDecimal.valueOf(100))
                        .divide(budget, 2, RoundingMode.HALF_UP);
            }
        }

        return new ProjectFinancialSummary(
                project.getId(),
                project.getNom(),
                project.getDevise(),
                budget,
                totalExpenses,
                remainingBudget,
                utilizationPercentage,
                budgetExceeded,
                overrunAmount
        );
    }

    private ProjectPage findProjects(
            ProjetFilter filter,
            Long associationId,
            int page,
            int size
    ) {
        validatePage(page);

        int pageSize = normalizePageSize(size);

        Page<ProjetDto> result = projetService.getProjetsByFilters(
                filter,
                PageRequest.of(
                        page,
                        pageSize,
                        Sort.by(
                                Sort.Order.desc("dateCreation"),
                                Sort.Order.desc("id")
                        )
                )
        );

        List<ProjectDetails> projects = result.getContent()
                .stream()
                .map(project -> {
                    checkProjectAssociation(project, associationId);
                    return toProjectDetails(project);
                })
                .toList();

        return new ProjectPage(
                projects,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.hasNext()
        );
    }

    private ProjetDto getAuthorizedProject(
            Long projectId,
            Long associationId
    ) {
        if (projectId == null || projectId <= 0) {
            throw new IllegalArgumentException("Invalid project ID");
        }

        ProjetDto project = projetService.getProjetById(projectId);

        checkProjectAssociation(project, associationId);

        return project;
    }

    private Long getAuthorizedAssociationId(
            ToolContext toolContext,
            Permission... permissions
    ) {
        if (toolContext == null) {
            throw new IllegalArgumentException("Tool context is required");
        }

        Object associationId = toolContext.getContext()
                .get("associationId");

        if (!(associationId instanceof Long id) || id <= 0) {
            throw new IllegalArgumentException("Invalid association context");
        }

        securityUtils.checkAssociationAdminAccess(id);

        for (Permission permission : permissions) {
            securityUtils.checkPermission(id, permission);
        }

        return id;
    }

    private void checkProjectAssociation(
            ProjetDto project,
            Long associationId
    ) {
        if (project == null ||
                !associationId.equals(project.getAssociationId())) {

            throw new AccessDeniedException(
                    "Project does not belong to the current association"
            );
        }
    }

    private void checkProjectScope(
            Long resourceProjectId,
            Long projectId
    ) {
        if (!projectId.equals(resourceProjectId)) {
            throw new AccessDeniedException(
                    "Resource does not belong to the authorized project"
            );
        }
    }

    private ProjectDetails toProjectDetails(ProjetDto project) {
        return new ProjectDetails(
                project.getId(),
                project.getNom(),
                project.getDescription(),
                project.getStatut() != null
                        ? project.getStatut().name()
                        : null,
                formatDate(project.getDateDebut()),
                formatDate(project.getDateFin()),
                project.getChefDeProjetId(),
                project.getChefDeProjetPrenom(),
                project.getChefDeProjetNom()
        );
    }

    private ExpenseDetails toExpenseDetails(
            DepenseProjetDto expense
    ) {
        return new ExpenseDetails(
                expense.getId(),
                expense.getLibelle(),
                expense.getMontant(),
                formatDate(expense.getDateDepense()),
                expense.getDescription()
        );
    }

    private PartnerDetails toPartnerDetails(
            PartenaireProjetDto partner
    ) {
        return new PartnerDetails(
                partner.getId(),
                partner.getNom(),
                partner.getType() != null
                        ? partner.getType().name()
                        : null,
                partner.getDescription()
        );
    }

    private StatutProjet resolveStatus(ProjectStatusFilter status) {
        if (status == null) {
            throw new IllegalArgumentException("Project status is required");
        }

        return switch (status) {
            case ALL -> null;
            case FUTUR -> StatutProjet.FUTUR;
            case EN_COURS -> StatutProjet.EN_COURS;
            case TERMINE -> StatutProjet.TERMINE;
        };
    }

    private void validatePage(int page) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number must not be negative"
            );
        }
    }

    private int normalizePageSize(int size) {
        return size <= 0
                ? DEFAULT_PAGE_SIZE
                : Math.min(size, MAX_PAGE_SIZE);
    }

    private int calculateOffset(int page, int size, int total) {
        return (int) Math.min((long) page * size, total);
    }

    private int calculateEnd(int from, int size, int total) {
        return (int) Math.min((long) from + size, total);
    }

    private int calculateTotalPages(int total, int size) {
        return (int) Math.ceil((double) total / size);
    }

    private String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.strip();
    }

    private String formatDate(Object date) {
        return date != null ? date.toString() : null;
    }

    public enum ProjectStatusFilter {
        ALL,
        FUTUR,
        EN_COURS,
        TERMINE
    }

    public record ProjectDetails(
            Long id,
            String name,
            String description,
            String status,
            String startDate,
            String endDate,
            Long projectManagerId,
            String projectManagerFirstName,
            String projectManagerLastName
    ) {
    }

    public record ProjectPage(
            List<ProjectDetails> projects,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasNext
    ) {
    }

    public record ExpenseDetails(
            Long id,
            String label,
            BigDecimal amount,
            String expenseDate,
            String description
    ) {
    }

    public record ExpensePage(
            Long projectId,
            String currency,
            List<ExpenseDetails> expenses,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasNext
    ) {
    }

    public record PartnerDetails(
            Long id,
            String name,
            String type,
            String description
    ) {
    }

    public record PartnerPage(
            Long projectId,
            List<PartnerDetails> partners,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasNext
    ) {
    }

    public record ProjectFinancialSummary(
            Long projectId,
            String projectName,
            String currency,
            BigDecimal budget,
            BigDecimal totalExpenses,
            BigDecimal remainingBudget,
            BigDecimal budgetUtilizationPercentage,
            Boolean budgetExceeded,
            BigDecimal budgetOverrunAmount
    ) {
    }
}