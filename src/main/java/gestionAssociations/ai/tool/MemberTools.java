package gestionAssociations.ai.tool;

import gestionAssociations.dto.MemberDto;
import gestionAssociations.dto.filter.MemberFilter;
import gestionAssociations.enums.Permission;
import gestionAssociations.security.SecurityUtils;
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

import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MemberTools {

    MemberService memberService;
    SecurityUtils securityUtils;

    private static final int MAX_PAGE_SIZE = 50;
    private static final int DEFAULT_PAGE_SIZE = 20;

    @Tool(
            name = "get_association_members",
            description = """
                    Retrieves a paginated list of members of the current
                    association. Returns member names, membership dates
                    and active status without private contact information.
                    Page numbering starts at zero.
                    """
    )
    public MemberPage getAssociationMembers(
            @ToolParam(description = "Page number, starting at zero")
            int page,

            @ToolParam(description = "Page size, between 1 and 50")
            int size,

            ToolContext toolContext
    ) {
        Long associationId = getAuthorizedAssociationId(toolContext);

        MemberFilter filter = MemberFilter.builder()
                .associationId(associationId)
                .build();

        return findMembers(filter, associationId, page, size);
    }

    @Tool(
            name = "search_association_members",
            description = """
                    Searches members of the current association by first
                    name, last name or active status.
                    All search filters are optional.
                    Page numbering starts at zero.
                    """
    )
    public MemberPage searchAssociationMembers(
            @ToolParam(
                    description = "Member first name",
                    required = false
            )
            String firstName,

            @ToolParam(
                    description = "Member last name",
                    required = false
            )
            String lastName,

            @ToolParam(
                    description = "Active or inactive membership status",
                    required = false
            )
            Boolean active,

            @ToolParam(description = "Page number, starting at zero")
            int page,

            @ToolParam(description = "Page size, between 1 and 50")
            int size,

            ToolContext toolContext
    ) {
        Long associationId = getAuthorizedAssociationId(toolContext);

        MemberFilter filter = MemberFilter.builder()
                .associationId(associationId)
                .firstName(normalize(firstName))
                .lastName(normalize(lastName))
                .active(active)
                .build();

        return findMembers(filter, associationId, page, size);
    }

    @Tool(
            name = "get_member_details",
            description = """
                    Retrieves general information about a specific member
                    of the current association using the member ID.
                    Does not expose private contact information.
                    """
    )
    public MemberDetails getMemberDetails(
            @ToolParam(description = "Unique member ID")
            Long memberId,

            ToolContext toolContext
    ) {
        Long associationId = getAuthorizedAssociationId(toolContext);

        if (memberId == null || memberId <= 0) {
            throw new IllegalArgumentException("Invalid member ID");
        }

        MemberDto member = memberService.getMemberById(memberId);

        checkMemberAssociation(member, associationId);

        return toMemberDetails(member);
    }

    @Tool(
            name = "count_association_members",
            description = """
                    Counts members of the current association.
                    Optionally counts only active or inactive members.
                    Use this tool when the user asks how many members
                    belong to the association.
                    """
    )
    public MemberCount countAssociationMembers(
            @ToolParam(
                    description = "Active status filter; omit to count all members",
                    required = false
            )
            Boolean active,

            ToolContext toolContext
    ) {
        Long associationId = getAuthorizedAssociationId(toolContext);

        MemberFilter filter = MemberFilter.builder()
                .associationId(associationId)
                .active(active)
                .build();

        Page<MemberDto> result = memberService.getMembersByFilters(
                filter,
                PageRequest.of(0, 1)
        );

        result.getContent().forEach(
                member -> checkMemberAssociation(member, associationId)
        );

        return new MemberCount(
                associationId,
                active,
                result.getTotalElements()
        );
    }

    private MemberPage findMembers(
            MemberFilter filter,
            Long associationId,
            int page,
            int size
    ) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number must not be negative"
            );
        }

        int pageSize = size <= 0
                ? DEFAULT_PAGE_SIZE
                : Math.min(size, MAX_PAGE_SIZE);

        PageRequest pageable = PageRequest.of(
                page,
                pageSize,
                Sort.by(
                        Sort.Order.asc("lastName"),
                        Sort.Order.asc("firstName"),
                        Sort.Order.asc("id")
                )
        );

        Page<MemberDto> result = memberService.getMembersByFilters(
                filter,
                pageable
        );

        List<MemberDetails> members = result.getContent()
                .stream()
                .map(member -> {
                    checkMemberAssociation(member, associationId);
                    return toMemberDetails(member);
                })
                .toList();

        return new MemberPage(
                members,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.hasNext()
        );
    }

    private Long getAuthorizedAssociationId(ToolContext toolContext) {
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

        securityUtils.checkPermission(id, Permission.MEMBER_READ);

        return id;
    }

    private void checkMemberAssociation(
            MemberDto member,
            Long associationId
    ) {
        if (member == null ||
                !associationId.equals(member.getAssociationId())) {
            throw new AccessDeniedException(
                    "Member does not belong to the current association"
            );
        }
    }

    private MemberDetails toMemberDetails(MemberDto member) {
        return new MemberDetails(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getMembershipDate() != null
                        ? member.getMembershipDate().toString()
                        : null,
                member.getActive()
        );
    }

    private String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.strip();
    }

    public record MemberDetails(
            Long id,
            String firstName,
            String lastName,
            String membershipDate,
            Boolean active
    ) {}

    public record MemberPage(
            List<MemberDetails> members,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasNext
    ) {}

    public record MemberCount(
            Long associationId,
            Boolean active,
            long totalMembers
    ) {}
}