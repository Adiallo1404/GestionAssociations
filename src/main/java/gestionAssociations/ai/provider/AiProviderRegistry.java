package gestionAssociations.ai.provider;

import gestionAssociations.enums.AiProvider;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

@Component
public class AiProviderRegistry {

    private final Map<AiProvider, ChatClient> clients;

    public AiProviderRegistry(Map<String, ChatClient> chatClients) {

        Map<AiProvider, ChatClient> providers =
                new EnumMap<>(AiProvider.class);

        register(providers, chatClients,
                AiProvider.OPENAI, "openAiChatClient");

        register(providers, chatClients,
                AiProvider.ANTHROPIC, "anthropicChatClient");

        register(providers, chatClients,
                AiProvider.GROQ, "groqChatClient");

        if (providers.isEmpty()) {
            throw new IllegalStateException(
                    "No AI provider is enabled"
            );
        }

        this.clients = Map.copyOf(providers);
    }

    /**
     * Registers an enabled AI provider.
     */
    private void register(
            Map<AiProvider, ChatClient> providers,
            Map<String, ChatClient> chatClients,
            AiProvider provider,
            String beanName) {

        ChatClient client = chatClients.get(beanName);

        if (client != null) {
            providers.put(provider, client);
        }
    }

    /**
     * Returns the chat client associated with the provider.
     */
    public ChatClient getClient(AiProvider provider) {

        if (provider == null) {
            throw new IllegalArgumentException(
                    "AI provider is required"
            );
        }

        ChatClient client = clients.get(provider);

        if (client == null) {
            throw new IllegalArgumentException(
                    "AI provider is not enabled: " + provider
            );
        }

        return client;
    }

    /**
     * Checks whether the provider is supported and enabled.
     */
    public boolean isSupported(AiProvider provider) {

        return provider != null
                && clients.containsKey(provider);
    }

    /**
     * Returns all available AI providers.
     */
    public Set<AiProvider> getAvailableProviders() {

        return clients.keySet();
    }
}