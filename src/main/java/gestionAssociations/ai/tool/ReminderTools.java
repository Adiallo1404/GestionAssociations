
package gestionAssociations.ai.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import gestionAssociations.dto.EmailEnvoyeDto;
import gestionAssociations.dto.MemberDto;
import gestionAssociations.dto.MembreCotisationStatusDto;
import gestionAssociations.dto.filter.MemberFilter;
import gestionAssociations.enums.Permission;
import gestionAssociations.security.SecurityUtils;
import gestionAssociations.services.CotisationService;
import gestionAssociations.services.EmailEnvoyeService;
import gestionAssociations.services.MemberService;
import jakarta.validation.Validator;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReminderTools {

    static final int PAGE_SIZE = 100;
    static final int MAX_RECIPIENTS = 100;
    static final int MAX_SUBJECT_LENGTH = 255;
    static final int MAX_CONTENT_LENGTH = 5000;

    static final String SUCCESS_STATUS = "SUCCES";
    static final String FAILURE_STATUS = "ECHEC";

    EmailEnvoyeService emailEnvoyeService;
    MemberService memberService;
    CotisationService cotisationService;
    SecurityUtils securityUtils;
    Validator validator;
    ObjectMapper objectMapper;

    @Tool(
            name = "send_general_reminder",
            description = """
                    Sends a general administrative reminder to active members
                    of the authorized association.

                    Intended for collective announcements, meetings,
                    events and general association reminders.

                    Requires explicit human confirmation before execution.

                    Recipients are resolved from association membership.
                    External email addresses are not accepted.

                    Never use this tool for targeted payment collection,
                    individual financial information or confidential data.

                    The result reports successful, failed and uncertain
                    email submissions.
                    """
    )
    public ReminderResult sendGeneralReminder(

            @ToolParam(description = "Email subject")
            String subject,

            @ToolParam(description = "General reminder message")
            String content,

            ToolContext toolContext) {

        Long associationId = getAssociationId(toolContext);

        securityUtils.checkAssociationAccess(associationId);

        securityUtils.checkPermission(
                associationId,
                Permission.GENERAL_REMINDER_SEND
        );

        securityUtils.checkPermission(
                associationId,
                Permission.MEMBER_READ
        );

        validateMessage(subject, content);

        List<Recipient> recipients = verifyApprovedRecipients(
                toolContext,
                getActiveRecipients(associationId),
                subject,
                content,
                associationId
        );

        return sendReminders(
                associationId,
                subject.trim(),
                content.trim(),
                recipients,
                toolContext
        );
    }

    @Tool(
            name = "send_payment_reminder",
            description = """
                    Sends payment reminders to members with overdue
                    contributions in the authorized association.

                    Restricted to authorized association administrators.
                    Requires explicit human confirmation before execution.

                    The requested period must use YYYY-MM-DD dates.
                    Recipients are resolved from contribution tracking
                    and verified against association membership.

                    Do not invent payment amounts, penalties,
                    payment links or payment instructions.

                    The same reminder message is sent individually
                    to each eligible recipient.

                    Do not include another member's financial information
                    or a collective outstanding amount in the message.
                    """
    )
    public ReminderResult sendPaymentReminder(

            @ToolParam(description = "Start date in YYYY-MM-DD format")
            String startDate,

            @ToolParam(description = "End date in YYYY-MM-DD format")
            String endDate,

            @ToolParam(description = "Payment reminder subject")
            String subject,

            @ToolParam(description = "Payment reminder message")
            String content,

            ToolContext toolContext) {

        Long associationId = getAssociationId(toolContext);

        securityUtils.checkAssociationAdminAccess(
                associationId
        );

        securityUtils.checkPermission(
                associationId,
                Permission.PAYMENT_REMINDER_SEND
        );

        securityUtils.checkPermission(
                associationId,
                Permission.UNPAID_MEMBER_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.CONTRIBUTION_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.MEMBER_READ
        );

        securityUtils.checkPermission(
                associationId,
                Permission.AI_ADMINISTRATIVE_ACTION_APPROVE
        );

        validateMessage(subject, content);

        LocalDate start = parseDate(startDate);
        LocalDate end = parseDate(endDate);

        if (end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "End date must not be before start date"
            );
        }

        List<Recipient> recipients = verifyApprovedRecipients(
                toolContext,
                getOverdueRecipients(
                        associationId,
                        start,
                        end
                ),
                subject,
                content,
                associationId
        );

        return sendReminders(
                associationId,
                subject.trim(),
                content.trim(),
                recipients,
                toolContext
        );
    }

    public boolean isReminder(String toolName) {

        return "send_general_reminder".equals(toolName)
                || "send_payment_reminder".equals(toolName);
    }

    /**
     * Prepares the exact reminder payload for human confirmation.
     */
    public ObjectNode prepareReminder(
            Long associationId,
            String toolName,
            ObjectNode arguments) {

        securityUtils.checkAssociationAccess(
                associationId
        );

        securityUtils.checkPermission(
                associationId,
                Permission.AI_CHAT
        );

        securityUtils.checkPermission(
                associationId,
                Permission.MEMBER_READ
        );

        String subject = requiredText(
                arguments,
                "subject"
        );

        String content = requiredText(
                arguments,
                "content"
        );

        validateMessage(subject, content);

        List<Recipient> recipients;

        ObjectNode payload =
                objectMapper.createObjectNode();

        payload.put("subject", subject.trim());
        payload.put("content", content.trim());

        switch (toolName) {

            case "send_general_reminder" -> {

                securityUtils.checkPermission(
                        associationId,
                        Permission.GENERAL_REMINDER_SEND
                );

                recipients = getActiveRecipients(
                        associationId
                );
            }

            case "send_payment_reminder" -> {

                securityUtils.checkAssociationAdminAccess(
                        associationId
                );

                securityUtils.checkPermission(
                        associationId,
                        Permission.PAYMENT_REMINDER_SEND
                );

                securityUtils.checkPermission(
                        associationId,
                        Permission.UNPAID_MEMBER_READ
                );

                securityUtils.checkPermission(
                        associationId,
                        Permission.CONTRIBUTION_READ
                );

                securityUtils.checkPermission(
                        associationId,
                        Permission.AI_ADMINISTRATIVE_ACTION_APPROVE
                );

                LocalDate start = parseDate(
                        requiredText(
                                arguments,
                                "startDate"
                        )
                );

                LocalDate end = parseDate(
                        requiredText(
                                arguments,
                                "endDate"
                        )
                );

                if (end.isBefore(start)) {

                    throw new IllegalArgumentException(
                            "End date must not be before start date"
                    );
                }

                payload.put(
                        "startDate",
                        start.toString()
                );

                payload.put(
                        "endDate",
                        end.toString()
                );

                recipients = getOverdueRecipients(
                        associationId,
                        start,
                        end
                );
            }

            default -> throw new IllegalArgumentException(
                    "Unsupported reminder tool"
            );
        }

        List<Recipient> valid = validRecipients(
                recipients,
                subject.trim(),
                content.trim(),
                associationId
        );

        if (valid.isEmpty()) {

            throw new IllegalArgumentException(
                    "No eligible reminder recipients"
            );
        }

        payload.set(
                "approvedRecipients",
                objectMapper.valueToTree(valid)
        );

        return payload;
    }

    private String requiredText(
            ObjectNode arguments,
            String name) {

        JsonNode value = arguments.get(name);

        if (value == null
                || !value.isTextual()
                || value.asText().isBlank()) {

            throw new IllegalArgumentException(
                    name + " is required"
            );
        }

        return value.asText();
    }

    private List<Recipient> validRecipients(
            List<Recipient> recipients,
            String subject,
            String content,
            Long associationId) {

        return recipients.stream()
                .filter(recipient ->
                        validator.validate(
                                EmailEnvoyeDto.builder()
                                        .destinataire(
                                                recipient.email()
                                        )
                                        .sujet(subject)
                                        .contenu(content)
                                        .associationId(
                                                associationId
                                        )
                                        .build()
                        ).isEmpty()
                )
                .sorted(
                        Comparator.comparing(
                                        Recipient::memberId
                                )
                                .thenComparing(
                                        Recipient::email
                                )
                )
                .toList();
    }

    /**
     * Verifies approved recipients using normalized domain values.
     */
    private List<Recipient> verifyApprovedRecipients(
            ToolContext toolContext,
            List<Recipient> current,
            String subject,
            String content,
            Long associationId) {

        Object approved = toolContext.getContext()
                .get("approvedRecipients");

        List<Recipient> valid = validRecipients(
                current,
                subject.trim(),
                content.trim(),
                associationId
        );

        if (!(approved instanceof JsonNode snapshot)
                || !snapshot.isArray()
                || snapshot.isEmpty()
                || valid.isEmpty()) {

            throw new IllegalStateException(
                    "Approved reminder recipients are missing"
            );
        }

        List<Recipient> approvedRecipients =
                new ArrayList<>();

        for (JsonNode node : snapshot) {

            JsonNode memberId = node.get("memberId");
            JsonNode email = node.get("email");

            if (!node.isObject()
                    || memberId == null
                    || !memberId.isIntegralNumber()
                    || !memberId.canConvertToLong()
                    || memberId.longValue() <= 0
                    || email == null
                    || !email.isTextual()
                    || email.asText().isBlank()) {

                throw new IllegalStateException(
                        "Invalid approved reminder recipient"
                );
            }

            approvedRecipients.add(
                    new Recipient(
                            memberId.longValue(),
                            email.asText()
                    )
            );
        }

        if (!valid.equals(approvedRecipients)) {

            log.warn(
                    "Reminder recipients changed - associationId: {}, approved: {}, current: {}",
                    associationId,
                    approvedRecipients.size(),
                    valid.size()
            );

            throw new IllegalStateException(
                    "Reminder recipients changed after approval"
            );
        }

        log.info(
                "Approved reminder recipients verified - associationId: {}, total: {}",
                associationId,
                valid.size()
        );

        return valid;
    }

    private List<Recipient> getActiveRecipients(
            Long associationId) {

        MemberFilter filter = MemberFilter.builder()
                .associationId(associationId)
                .active(true)
                .build();

        Map<String, Recipient> recipients =
                new LinkedHashMap<>();

        int pageNumber = 0;
        boolean hasNext;

        do {

            var page = memberService.getMembersByFilters(
                    filter,
                    PageRequest.of(
                            pageNumber,
                            PAGE_SIZE,
                            Sort.by("id").ascending()
                    )
            );

            for (MemberDto member : page.getContent()) {

                verifyMemberAssociation(
                        member,
                        associationId
                );

                if (Boolean.TRUE.equals(
                        member.getActive())) {

                    addRecipient(
                            recipients,
                            member
                    );
                }
            }

            hasNext = page.hasNext();
            pageNumber++;

        } while (hasNext);

        return new ArrayList<>(
                recipients.values()
        );
    }

    private List<Recipient> getOverdueRecipients(
            Long associationId,
            LocalDate startDate,
            LocalDate endDate) {

        List<MembreCotisationStatusDto> unpaidMembers =
                cotisationService.getMembresNonCotisants(
                        associationId,
                        startDate,
                        endDate
                );

        Map<String, Recipient> recipients =
                new LinkedHashMap<>();

        for (MembreCotisationStatusDto status : unpaidMembers) {

            if (Boolean.TRUE.equals(status.getACotise())
                    || !Boolean.TRUE.equals(
                    status.getEnRetard())) {

                continue;
            }

            if (status.getMemberId() == null) {
                continue;
            }

            MemberDto member =
                    memberService.getMemberById(
                            status.getMemberId()
                    );

            verifyMemberAssociation(
                    member,
                    associationId
            );

            if (Boolean.TRUE.equals(
                    member.getActive())) {

                addRecipient(
                        recipients,
                        member
                );
            }
        }

        return new ArrayList<>(
                recipients.values()
        );
    }

    private void addRecipient(
            Map<String, Recipient> recipients,
            MemberDto member) {

        if (member.getId() == null
                || member.getId() <= 0) {

            throw new IllegalStateException(
                    "Invalid reminder member ID"
            );
        }

        if (member.getEmail() == null
                || member.getEmail().isBlank()) {

            return;
        }

        String email = member.getEmail().trim();

        String key = email.toLowerCase(
                Locale.ROOT
        );

        recipients.putIfAbsent(
                key,
                new Recipient(
                        member.getId(),
                        email
                )
        );

        if (recipients.size() > MAX_RECIPIENTS) {

            throw new IllegalArgumentException(
                    "Reminder recipient limit exceeded"
            );
        }
    }

    /**
     * Sends approved reminders through the secured email service.
     */
    private ReminderResult sendReminders(
            Long associationId,
            String subject,
            String content,
            List<Recipient> recipients,
            ToolContext toolContext) {

        Long executionId = getExecutionId(
                toolContext
        );

        List<EmailEnvoyeDto> emails =
                new ArrayList<>();

        List<ReminderDelivery> deliveries =
                new ArrayList<>();

        int successful = 0;
        int failed = 0;
        int uncertain = 0;
        int skipped = 0;

        // Validate all messages before starting delivery.
        for (Recipient recipient : recipients) {

            EmailEnvoyeDto email =
                    EmailEnvoyeDto.builder()
                            .destinataire(
                                    recipient.email()
                            )
                            .sujet(subject)
                            .contenu(content)
                            .associationId(
                                    associationId
                            )
                            .build();

            if (!validator.validate(email).isEmpty()) {

                skipped++;

                deliveries.add(
                        new ReminderDelivery(
                                recipient.memberId(),
                                null,
                                "SKIPPED_INVALID_EMAIL"
                        )
                );

                continue;
            }

            emails.add(email);
        }

        Map<String, Long> memberIds =
                new LinkedHashMap<>();

        for (Recipient recipient : recipients) {

            memberIds.put(
                    recipient.email(),
                    recipient.memberId()
            );
        }

        for (EmailEnvoyeDto email : emails) {

            Long memberId = memberIds.get(
                    email.getDestinataire()
            );

            if (Thread.currentThread().isInterrupted()) {

                skipped++;

                deliveries.add(
                        new ReminderDelivery(
                                memberId,
                                null,
                                "SKIPPED_INTERRUPTED"
                        )
                );

                continue;
            }

            try {

                EmailEnvoyeDto result =
                        emailEnvoyeService.sendAiReminder(
                                email,
                                executionId,
                                memberId
                        );

                if (result != null
                        && SUCCESS_STATUS.equals(
                        result.getStatutEnvoi())) {

                    successful++;

                    deliveries.add(
                            new ReminderDelivery(
                                    memberId,
                                    result.getId(),
                                    SUCCESS_STATUS
                            )
                    );

                } else if (result != null
                        && FAILURE_STATUS.equals(
                        result.getStatutEnvoi())) {

                    failed++;

                    deliveries.add(
                            new ReminderDelivery(
                                    memberId,
                                    result.getId(),
                                    FAILURE_STATUS
                            )
                    );

                } else {

                    uncertain++;

                    deliveries.add(
                            new ReminderDelivery(
                                    memberId,
                                    result != null
                                            ? result.getId()
                                            : null,
                                    "UNKNOWN"
                            )
                    );
                }

            } catch (AccessDeniedException exception) {

                skipped++;

                deliveries.add(
                        new ReminderDelivery(
                                memberId,
                                null,
                                "SKIPPED_ACCESS_DENIED"
                        )
                );

                log.warn(
                        "Reminder access denied - executionId: {}, associationId: {}, memberId: {}",
                        executionId,
                        associationId,
                        memberId
                );

            } catch (RuntimeException exception) {

                // Delivery may have occurred before persistence failed.
                uncertain++;

                deliveries.add(
                        new ReminderDelivery(
                                memberId,
                                null,
                                "UNKNOWN"
                        )
                );

                log.error(
                        "Reminder delivery uncertain - executionId: {}, associationId: {}, memberId: {}, errorType: {}",
                        executionId,
                        associationId,
                        memberId,
                        exception.getClass().getSimpleName()
                );
            }
        }

        log.info(
                "Reminders completed - executionId: {}, associationId: {}, successful: {}, failed: {}, uncertain: {}, skipped: {}",
                executionId,
                associationId,
                successful,
                failed,
                uncertain,
                skipped
        );

        return new ReminderResult(
                associationId,
                recipients.size(),
                successful,
                failed,
                uncertain,
                skipped,
                List.copyOf(deliveries)
        );
    }

    private void verifyMemberAssociation(
            MemberDto member,
            Long associationId) {

        if (member == null
                || !Objects.equals(
                member.getAssociationId(),
                associationId
        )) {

            throw new AccessDeniedException(
                    "Member does not belong to the authorized association"
            );
        }
    }

    private void validateMessage(
            String subject,
            String content) {

        if (subject == null || subject.isBlank()) {

            throw new IllegalArgumentException(
                    "Reminder subject is required"
            );
        }

        if (subject.length() > MAX_SUBJECT_LENGTH) {

            throw new IllegalArgumentException(
                    "Reminder subject must not exceed 255 characters"
            );
        }

        if (subject.contains("\r")
                || subject.contains("\n")) {

            throw new IllegalArgumentException(
                    "Reminder subject must not contain line breaks"
            );
        }

        if (content == null || content.isBlank()) {

            throw new IllegalArgumentException(
                    "Reminder content is required"
            );
        }

        if (content.length() > MAX_CONTENT_LENGTH) {

            throw new IllegalArgumentException(
                    "Reminder content must not exceed 5000 characters"
            );
        }
    }

    private Long getAssociationId(
            ToolContext toolContext) {

        if (toolContext == null
                || toolContext.getContext() == null) {

            throw new AccessDeniedException(
                    "AI tool context is required"
            );
        }

        Object associationId =
                toolContext.getContext()
                        .get("associationId");

        if (!(associationId instanceof Long id)
                || id <= 0) {

            throw new AccessDeniedException(
                    "A valid association context is required"
            );
        }

        return id;
    }

    private Long getExecutionId(
            ToolContext toolContext) {

        if (toolContext == null
                || toolContext.getContext() == null) {

            throw new AccessDeniedException(
                    "AI tool context is required"
            );
        }

        Object executionId =
                toolContext.getContext()
                        .get("executionId");

        if (!(executionId instanceof Long id)
                || id <= 0) {

            throw new AccessDeniedException(
                    "A valid AI execution context is required"
            );
        }

        return id;
    }

    private LocalDate parseDate(String value) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                    "Date is required"
            );
        }

        try {

            return LocalDate.parse(
                    value.trim()
            );

        } catch (DateTimeParseException exception) {

            throw new IllegalArgumentException(
                    "Date must use the YYYY-MM-DD format",
                    exception
            );
        }
    }

    private record Recipient(
            Long memberId,
            String email
    ) {
    }

    public record ReminderDelivery(
            Long memberId,
            Long emailId,
            String status
    ) {
    }

    public record ReminderResult(
            Long associationId,
            int totalRecipients,
            int successful,
            int failed,
            int uncertain,
            int skipped,
            List<ReminderDelivery> deliveries
    ) {
    }
}
