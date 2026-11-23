package tech.digitalyogi.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("openai")
public class ChatSupportController {
    private final ChatClient chatClient;

    public ChatSupportController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/support/chat")
    String chat(@RequestParam String question) {
        return chatClient.prompt()
                .system("Give two safe, reversible troubleshooting step. Avoid product claims.")
                .user(question)
                .call()
                .content();
    }

    @GetMapping("support/product")
    ProductReply product(@RequestParam String productId,
                         @RequestParam String question) {

        if (!productId.matches("S[0-9]+") || question.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Product ID and questions are required");
        }
        ChatResponse response = chatClient.prompt()
                .system("Use only these catalog facts. "
                        + "S7: wireless charging unsupported. "
                        + "S8: wireless charging supported. "
                        + "If facts are missing, say so.")
                .user(user -> user.text("Product:  {productId} \n Question : {question}")
                        .param("productId", productId)
                        .param("question", question)

                )
                .call().chatResponse();

        var metadata = response.getMetadata();
        var usage = metadata.getUsage();


        return new ProductReply(response.getResult().getOutput().getText(),
                metadata.getModel(),
                usage == null ? null : usage.getTotalTokens());
    }

}
