package gestionAssociations.ai.tool;

import gestionAssociations.dto.CotisationDto;
import gestionAssociations.dto.MemberDto;
import gestionAssociations.dto.MembreCotisationStatusDto;
import gestionAssociations.dto.filter.CotisationFilter;
import gestionAssociations.enums.Permission;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.CotisationService;
import gestionAssociations.services.MemberService;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CotisationTools {

    CotisationService cotisationService;
    MemberService memberService;
    SecurityUtils securityUtils;

    private static final int MAX_PAGE_SIZE = 50;
    private static final int DEFAULT_PAGE_SIZE = 20;

    @Tool(
            name = "get_my_contributions",
            description = """
                    Retrieves the authenticated user's own contributions
                    within the current association.
                    Never retrieves another member's contributions.
                    Page numbering starts at zero.
                    """
    )
    public ContributionPage getMyContributions(
            @ToolParam(description = "Page number, starting at zero")
            int page,

            @ToolParam(description = "Page size, between 1 and 50")
            int size,

            ToolContext toolContext
    ) {
        Long associationId = getAssociationId(toolContext);

        securityUtils.checkPermission(
                associationId,
                Permission.PERSONAL_CONTRIBUTION_READ
        );

        Long memberId = securityUtils.getCurrentMemberId();

        if (memberId == null) {
            throw new AccessDeniedException(
                    "No member profile is linked to the current user"
            );
        }

        MemberDto member = memberService.getMemberById(memberId);

        if (!associationId.equals(member.getAssociationId())) {
            throw new AccessDeniedException(
                    "Member does not belong to the current association"
            );
        }

        CotisationFilter filter = CotisationFilter.builder()
                .associationId(associationId)
                .memberId(memberId)
                .build();

        return findContributions(
                filter,
                associationId,
                memberId,
                page,
                size
        );
    }

    @Tool(
            name = "get_association_contributions",
            description = """
                    Retrieves paginated contributions of the current
                    association. Optionally filters by member ID.
                    Restricted to association administrators.
                    Page numbering starts at zero.
                    """
    )
    public ContributionPage getAssociationContributions(
            @ToolParam(
                    description = "Optional member ID",
                    required = false
            )
            Long memberId,

            @ToolParam(description = "Page number, starting at zero")
            int page,

            @ToolParam(description = "Page size, between 1 and 50")
            int size,

            ToolContext toolContext
    ) {
        Long associationId = getAssociationId(toolContext);

        checkAdministrativePermission(
                associationId,
                Permission.CONTRIBUTION_READ
        );

        if (memberId != null) {
            validateId(memberId, "Invalid member ID");

            MemberDto member = memberService.getMemberById(memberId);

            if (!associationId.equals(member.getAssociationId())) {
                throw new AccessDeniedException(
                        "Member does not belong to the current association"
                );
            }
        }

        CotisationFilter filter = CotisationFilter.builder()
                .associationId(associationId)
                .memberId(memberId)
                .build();

        return findContributions(
                filter,
                associationId,
                memberId,
                page,
                size
        );
    }

    @Tool(
            name = "get_contribution_details",
            description = """
                    Retrieves details of a specific contribution
                    within the current association.
                    Restricted to association administrators.
                    """
    )
    public ContributionDetails getContributionDetails(
            @ToolParam(description = "Unique contribution ID")
            Long contributionId,

            ToolContext toolContext
    ) {
        Long associationId = getAssociationId(toolContext);

        checkAdministrativePermission(
                associationId,
                Permission.CONTRIBUTION_READ
        );

        validateId(contributionId, "Invalid contribution ID");

        CotisationDto contribution =
                cotisationService.getCotisationById(contributionId);

        checkContributionScope(
                contribution,
                associationId,
                null
        );

        return toContributionDetails(contribution);
    }

    @Tool(
            name = "get_contribution_tracking",
            description = """
                    Retrieves member contribution statuses for a given
                    period within the current association.
                    Includes paid, unpaid and overdue contribution statuses.
                    A contribution amount is the assessed amount, not the
                    amount received or remaining after partial payments.
                    Restricted to association administrators.
                    Dates must use YYYY-MM-DD format.
                    Page numbering starts at zero.
                    """
    )
    public ContributionStatusPage getContributionTracking(
            @ToolParam(description = "Start date in YYYY-MM-DD format")
            String startDate,

            @ToolParam(description = "End date in YYYY-MM-DD format")
            String endDate,

            @ToolParam(description = "Page number, starting at zero")
            int page,

            @ToolParam(description = "Page size, between 1 and 50")
            int size,

            ToolContext toolContext
    ) {
        Long associationId = getAssociationId(toolContext);

        checkAdministrativePermission(
                associationId,
                Permission.CONTRIBUTION_READ
        );

        checkAdministrativePermission(
                associationId,
                Permission.UNPAID_MEMBER_READ
        );

        DateRange period = parsePeriod(startDate, endDate);

        List<MembreCotisationStatusDto> statuses =
                cotisationService.getSuiviCotisationsParAssociation(
                        associationId,
                        period.start(),
                        period.end()
                );

        return toStatusPage(statuses, page, size);
    }

    @Tool(
            name = "get_unpaid_members",
            description = """
                    Identifies members who have not paid their
                    contributions for a specified period.
                    Restricted to association administrators.
                    Uses the existing contribution tracking service.
                    Dates must use YYYY-MM-DD format.
                    Page numbering starts at zero.
                    """
    )
    public ContributionStatusPage getUnpaidMembers(
            @ToolParam(description = "Start date in YYYY-MM-DD format")
            String startDate,

            @ToolParam(description = "End date in YYYY-MM-DD format")
            String endDate,

            @ToolParam(description = "Page number, starting at zero")
            int page,

            @ToolParam(description = "Page size, between 1 and 50")
            int size,

            ToolContext toolContext
    ) {
        Long associationId = getAssociationId(toolContext);

        checkAdministrativePermission(
                associationId,
                Permission.UNPAID_MEMBER_READ
        );

        DateRange period = parsePeriod(startDate, endDate);

        List<MembreCotisationStatusDto> unpaidMembers =
                cotisationService.getMembresNonCotisants(
                        associationId,
                        period.start(),
                        period.end()
                );

        return toStatusPage(unpaidMembers, page, size);
    }

    private ContributionPage findContributions(
            CotisationFilter filter,
            Long associationId,
            Long memberId,
            int page,
            int size
    ) {
        validatePage(page);

        int pageSize = normalizePageSize(size);

        PageRequest pageable = PageRequest.of(
                page,
                pageSize,
                Sort.by(
                        Sort.Order.desc("periodeDebut"),
                        Sort.Order.desc("id")
                )
        );

        Page<CotisationDto> result =
                cotisationService.getCotisationsByFilters(
                        filter,
                        pageable
                );

        List<ContributionDetails> contributions = result.getContent()
                .stream()
                .map(contribution -> {
                    checkContributionScope(
                            contribution,
                            associationId,
                            memberId
                    );

                    return toContributionDetails(contribution);
                })
                .toList();

        return new ContributionPage(
                contributions,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.hasNext()
        );
    }

    private ContributionStatusPage toStatusPage(
            List<MembreCotisationStatusDto> statuses,
            int page,
            int size
    ) {
        validatePage(page);

        int pageSize = normalizePageSize(size);

        long offset = (long) page * pageSize;

        int from = (int) Math.min(offset, statuses.size());

        int to = (int) Math.min(
                (long) from + pageSize,
                statuses.size()
        );

        List<MemberContributionStatus> members = statuses
                .subList(from, to)
                .stream()
                .map(this::toMemberContributionStatus)
                .toList();

        int totalPages = (int) Math.ceil(
                (double) statuses.size() / pageSize
        );

        return new ContributionStatusPage(
                members,
                page,
                pageSize,
                statuses.size(),
                totalPages,
                to < statuses.size()
        );
    }

    private ContributionDetails toContributionDetails(
            CotisationDto contribution
    ) {
        return new ContributionDetails(
                contribution.getId(),
                contribution.getMemberId(),
                contribution.getMontant(),
                contribution.getDevise(),
                contribution.getStatut() != null
                        ? contribution.getStatut().name()
                        : null,
                formatDate(contribution.getPeriodeDebut()),
                formatDate(contribution.getPeriodeFin()),
                formatDate(contribution.getDateEcheance()),
                formatDate(contribution.getDatePaiement()),
                contribution.getMontantPenalite()
        );
    }

    private MemberContributionStatus toMemberContributionStatus(
            MembreCotisationStatusDto status
    ) {
        return new MemberContributionStatus(
                status.getMemberId(),
                status.getFirstName(),
                status.getLastName(),
                status.getCotisationId(),
                status.getMontant(),
                status.getDevise(),
                status.getStatut() != null
                        ? status.getStatut().name()
                        : null,
                formatDate(status.getPeriodeDebut()),
                formatDate(status.getPeriodeFin()),
                formatDate(status.getDateEcheance()),
                formatDate(status.getDatePaiement()),
                status.getMontantPenalite(),
                status.getACotise(),
                status.getEnRetard()
        );
    }

    private void checkContributionScope(
            CotisationDto contribution,
            Long associationId,
            Long memberId
    ) {
        if (contribution == null ||
                !associationId.equals(contribution.getAssociationId())) {
            throw new AccessDeniedException(
                    "Contribution does not belong to the current association"
            );
        }

        if (memberId != null &&
                !memberId.equals(contribution.getMemberId())) {
            throw new AccessDeniedException(
                    "Contribution does not belong to the authorized member"
            );
        }
    }

    private void checkAdministrativePermission(
            Long associationId,
            Permission permission
    ) {
        securityUtils.checkAssociationAdminAccess(associationId);
        securityUtils.checkPermission(associationId, permission);
    }

    private Long getAssociationId(ToolContext toolContext) {
        if (toolContext == null) {
            throw new IllegalArgumentException(
                    "Tool context is required"
            );
        }

        Object associationId = toolContext.getContext()
                .get("associationId");

        if (!(associationId instanceof Long id) || id <= 0) {
            throw new IllegalArgumentException(
                    "Invalid association context"
            );
        }

        return id;
    }

    private DateRange parsePeriod(
            String startDate,
            String endDate
    ) {
        if (startDate == null || startDate.isBlank()
                || endDate == null || endDate.isBlank()) {
            throw new IllegalArgumentException(
                    "Start and end dates are required"
            );
        }

        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);

            if (end.isBefore(start)) {
                throw new IllegalArgumentException(
                        "End date must not be before start date"
                );
            }

            return new DateRange(start, end);

        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "Dates must use YYYY-MM-DD format"
            );
        }
    }

    private void validateId(Long id, String message) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(message);
        }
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

    private String formatDate(Object date) {
        return date != null ? date.toString() : null;
    }

    private record DateRange(
            LocalDate start,
            LocalDate end
    ) {}

    public record ContributionDetails(
            Long id,
            Long memberId,
            BigDecimal amount,
            String currency,
            String status,
            String periodStart,
            String periodEnd,
            String dueDate,
            String paymentDate,
            BigDecimal penaltyAmount
    ) {}

    public record ContributionPage(
            List<ContributionDetails> contributions,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasNext
    ) {}

    public record MemberContributionStatus(
            Long memberId,
            String firstName,
            String lastName,
            Long contributionId,
            BigDecimal amount,
            String currency,
            String status,
            String periodStart,
            String periodEnd,
            String dueDate,
            String paymentDate,
            BigDecimal penaltyAmount,
            Boolean paid,
            Boolean overdue
    ) {}

    public record ContributionStatusPage(
            List<MemberContributionStatus> members,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasNext
    ) {}
}