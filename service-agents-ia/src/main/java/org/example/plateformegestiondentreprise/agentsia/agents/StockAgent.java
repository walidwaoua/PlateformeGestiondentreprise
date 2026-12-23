package org.example.plateformegestiondentreprise.agentsia.agents;

import java.util.Map;

import org.example.plateformegestiondentreprise.agentsia.tools.StockTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StockAgent {

    private static final Logger LOGGER = LoggerFactory.getLogger(StockAgent.class);
    private final ObjectProvider<ChatClient> chatClient;

    public StockAgent(@Qualifier("stockChatClient") ObjectProvider<ChatClient> chatClient) {
        this.chatClient = chatClient;
    }

    public String ask(String question, String accessToken) {
        ChatClient client = chatClient.getIfAvailable();
        if (client == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "L'agent IA n'est pas encore configuré.");
        }
        String answer;
        try {
            answer = client.prompt()
                    .user(question.trim())
                    .toolContext(Map.of(StockTools.AUTHORIZATION_CONTEXT, "Bearer " + accessToken))
                    .call().content();
        } catch (RuntimeException exception) {
            LOGGER.warn("Stock agent request failed: {}", exception.getClass().getSimpleName());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "L'agent de stock IA est temporairement indisponible.");
        }
        if (answer == null || answer.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "L'agent de stock n'a pas retourné de réponse.");
        }
        return answer;
    }
}
