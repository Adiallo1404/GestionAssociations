package gestionAssociations.configurations;

import gestionAssociations.ai.tool.AiToolRegistry;
import gestionAssociations.ai.tool.AssociationTools;
import gestionAssociations.ai.tool.MemberTools;
import gestionAssociations.ai.tool.CotisationTools;
import gestionAssociations.ai.tool.ProjectTools;
import gestionAssociations.ai.tool.StatisticsTools;
import gestionAssociations.ai.tool.FinancialTools;
import gestionAssociations.ai.tool.ReminderTools;
import gestionAssociations.enums.Permission;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiToolConfiguration {

    AiToolRegistry aiToolRegistry;
    AssociationTools associationTools;
    MemberTools memberTools;
    CotisationTools cotisationTools;
    ProjectTools projectTools;
    StatisticsTools statisticsTools;
    FinancialTools financialTools;
    ReminderTools reminderTools;

    @PostConstruct
    public void registerTools() {

        registerAssociationTools();
        registerMemberTools();
        registerCotisationTools();
        registerProjectTools();
        registerStatisticsTools();
        registerFinancialTools();
        registerReminderTools();
    }

    private void registerAssociationTools() {

        for (ToolCallback callback : ToolCallbacks.from(associationTools)) {

            aiToolRegistry.register(
                    callback,
                    Set.of(Permission.ASSOCIATION_READ),
                    AiToolRegistry.ToolScope.ASSOCIATION,
                    false
            );
        }
    }

    private void registerMemberTools() {

        for (ToolCallback callback : ToolCallbacks.from(memberTools)) {

            String toolName = callback.getToolDefinition().name();

            switch (toolName) {

                case "get_association_members",
                     "search_association_members",
                     "get_member_details" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(Permission.MEMBER_READ),
                                AiToolRegistry.ToolScope.ASSOCIATION,
                                false
                        );

                case "count_association_members" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(
                                        Permission.MEMBER_READ,
                                        Permission.ASSOCIATION_STATISTICS_READ
                                ),
                                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN,
                                false
                        );

                default -> throw new IllegalStateException(
                        "Unsupported member tool: " + toolName
                );
            }
        }
    }

    private void registerCotisationTools() {

        for (ToolCallback callback : ToolCallbacks.from(cotisationTools)) {

            String toolName = callback.getToolDefinition().name();

            switch (toolName) {

                case "get_my_contributions" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(Permission.PERSONAL_CONTRIBUTION_READ),
                                AiToolRegistry.ToolScope.PERSONAL,
                                false
                        );

                case "get_association_contributions",
                     "get_contribution_details" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(Permission.CONTRIBUTION_READ),
                                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN,
                                false
                        );

                case "get_contribution_tracking" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(
                                        Permission.CONTRIBUTION_READ,
                                        Permission.UNPAID_MEMBER_READ
                                ),
                                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN,
                                false
                        );

                case "get_unpaid_members" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(Permission.UNPAID_MEMBER_READ),
                                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN,
                                false
                        );

                default -> throw new IllegalStateException(
                        "Unsupported contribution tool: " + toolName
                );
            }
        }
    }

    private void registerProjectTools() {

        for (ToolCallback callback : ToolCallbacks.from(projectTools)) {

            String toolName = callback.getToolDefinition().name();

            switch (toolName) {

                case "get_association_projects",
                     "search_association_projects",
                     "get_project_details",
                     "get_project_partners" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(Permission.PROJECT_READ),
                                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN,
                                false
                        );

                case "get_project_expenses",
                     "get_project_financial_summary" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(
                                        Permission.PROJECT_READ,
                                        Permission.PROJECT_EXPENSE_READ,
                                        Permission.ASSOCIATION_FINANCIAL_READ
                                ),
                                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN,
                                false
                        );

                default -> throw new IllegalStateException(
                        "Unsupported project tool: " + toolName
                );
            }
        }
    }

    private void registerStatisticsTools() {

        for (ToolCallback callback : ToolCallbacks.from(statisticsTools)) {

            String toolName = callback.getToolDefinition().name();

            switch (toolName) {

                case "get_personal_statistics" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(
                                        Permission.PERSONAL_STATISTICS_READ,
                                        Permission.PERSONAL_CONTRIBUTION_READ
                                ),
                                AiToolRegistry.ToolScope.PERSONAL,
                                false
                        );

                case "get_association_statistics" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(
                                        Permission.ASSOCIATION_STATISTICS_READ,
                                        Permission.ASSOCIATION_FINANCIAL_READ,
                                        Permission.MEMBER_READ,
                                        Permission.CONTRIBUTION_READ,
                                        Permission.UNPAID_MEMBER_READ,
                                        Permission.PROJECT_READ,
                                        Permission.PROJECT_EXPENSE_READ
                                ),
                                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN,
                                false
                        );

                case "get_platform_statistics" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(),
                                AiToolRegistry.ToolScope.PLATFORM,
                                false
                        );

                default -> throw new IllegalStateException(
                        "Unsupported statistics tool: " + toolName
                );
            }
        }
    }

    private void registerFinancialTools() {

        for (ToolCallback callback : ToolCallbacks.from(financialTools)) {

            String toolName = callback.getToolDefinition().name();

            switch (toolName) {

                case "get_consolidated_financial_summary" ->
                        aiToolRegistry.register(
                                callback,
                                Set.of(Permission.ASSOCIATION_FINANCIAL_READ),
                                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN,
                                false
                        );

                case "get_association_financial_summary",
                     "get_association_financial_risks" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(
                                        Permission.ASSOCIATION_STATISTICS_READ,
                                        Permission.ASSOCIATION_FINANCIAL_READ,
                                        Permission.MEMBER_READ,
                                        Permission.CONTRIBUTION_READ,
                                        Permission.UNPAID_MEMBER_READ,
                                        Permission.PROJECT_READ,
                                        Permission.PROJECT_EXPENSE_READ
                                ),
                                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN,
                                false
                        );

                default -> throw new IllegalStateException(
                        "Unsupported financial tool: " + toolName
                );
            }
        }
    }

    private void registerReminderTools() {

        for (ToolCallback callback : ToolCallbacks.from(reminderTools)) {

            String toolName = callback.getToolDefinition().name();

            switch (toolName) {

                case "send_general_reminder" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(
                                        Permission.GENERAL_REMINDER_SEND,
                                        Permission.MEMBER_READ
                                ),
                                AiToolRegistry.ToolScope.ASSOCIATION,
                                true
                        );

                case "send_payment_reminder" ->

                        aiToolRegistry.register(
                                callback,
                                Set.of(
                                        Permission.PAYMENT_REMINDER_SEND,
                                        Permission.UNPAID_MEMBER_READ,
                                        Permission.CONTRIBUTION_READ,
                                        Permission.MEMBER_READ,
                                        Permission.AI_ADMINISTRATIVE_ACTION_APPROVE
                                ),
                                AiToolRegistry.ToolScope.ASSOCIATION_ADMIN,
                                true
                        );

                default -> throw new IllegalStateException(
                        "Unsupported reminder tool: " + toolName
                );
            }
        }
    }
}