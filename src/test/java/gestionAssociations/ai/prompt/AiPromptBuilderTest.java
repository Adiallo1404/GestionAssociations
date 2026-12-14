package gestionAssociations.ai.prompt;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
class AiPromptBuilderTest {
    @Test void embedsAssociationContext() { assertThat(new AiPromptBuilder().buildSystemPrompt(42L)).contains("Current association ID: 42"); }
    @Test void rejectsInvalidAssociation() { assertThatThrownBy(() -> new AiPromptBuilder().buildSystemPrompt(0L)).isInstanceOf(IllegalArgumentException.class); }
}
