package gestionAssociations.ai.provider;
import gestionAssociations.enums.AiProvider;
import org.springframework.ai.chat.client.ChatClient;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
class AiProviderRegistryTest {
    @Test void onlyEnabledProvidersAvailable() {
        var client = mock(ChatClient.class);
        var registry = new AiProviderRegistry(Map.of("groqChatClient", client));
        assertThat(registry.getClient(AiProvider.GROQ)).isSameAs(client);
        assertThat(registry.isSupported(AiProvider.OPENAI)).isFalse();
        assertThatThrownBy(() -> registry.getClient(AiProvider.OPENAI)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void rejectsEmptyConfiguration() { assertThatThrownBy(() -> new AiProviderRegistry(Map.of())).isInstanceOf(IllegalStateException.class); }
}
