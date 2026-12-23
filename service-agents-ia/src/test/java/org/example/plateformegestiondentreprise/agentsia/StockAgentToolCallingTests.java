package org.example.plateformegestiondentreprise.agentsia;

import java.util.List;

import org.example.plateformegestiondentreprise.agentsia.agents.StockAgent;
import org.example.plateformegestiondentreprise.agentsia.clients.StockClient;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockResponse;
import org.example.plateformegestiondentreprise.agentsia.tools.StockTools;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.ObjectProvider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class StockAgentToolCallingTests {

    @Test
    void executesStockToolAndReturnsTheModelAnswerWithoutSendingTheTokenInMessages() {
        var stock = mock(StockClient.class);
        when(stock.getStock("DEMO-001", "Bearer test-token")).thenReturn(new StockResponse("DEMO-001", 23));
        var model = mock(ChatModel.class);
        when(model.getOptions()).thenReturn(OllamaChatOptions.builder().model("qwen2.5:1.5b").build());
        var toolCall = AssistantMessage.builder().toolCalls(List.of(
                new AssistantMessage.ToolCall("call-1", "function", "consulterStock", "{\"sku\":\"DEMO-001\"}"))).build();
        when(model.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(new Generation(toolCall))))
                .thenAnswer(invocation -> {
                    Prompt prompt = invocation.getArgument(0);
                    assertThat(prompt.getInstructions()).anySatisfy(message -> {
                        assertThat(message).isInstanceOf(ToolResponseMessage.class);
                        assertThat(message.toString()).contains("23").doesNotContain("test-token");
                    });
                    return new ChatResponse(List.of(new Generation(new AssistantMessage("23 unités disponibles."))));
                });
        ChatClient client = ChatClient.builder(model).defaultTools(new StockTools(stock)).build();
        @SuppressWarnings("unchecked")
        ObjectProvider<ChatClient> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(client);

        assertThat(new StockAgent(provider).ask("Quel est le stock de DEMO-001 ?", "test-token"))
                .isEqualTo("23 unités disponibles.");
        verify(stock).getStock("DEMO-001", "Bearer test-token");
        verify(model, times(2)).call(any(Prompt.class));
    }
}
