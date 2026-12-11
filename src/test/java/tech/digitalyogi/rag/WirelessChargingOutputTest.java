package tech.digitalyogi.rag;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.converter.BeanOutputConverter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WirelessChargingOutputTest {

    private static final String INVALID = """
            {"productId":"S7","status":["UNSUPPORTED"],"reason":"Catalog entry."}
            """;
    private static final String VALID = """
            {"productId":"S7","status":"UNSUPPORTED","reason":"Catalog entry."}
            """;

    @Test
    void converterRejectsMalformedJsonAndMapsValidJson() {
        var converter = new BeanOutputConverter<>(WirelessChargingReply.class);

        assertThrows(RuntimeException.class, () -> converter.convert("{"));
        assertEquals("UNSUPPORTED",
                converter.convert(VALID).status());
    }

    @Test
    void schemaValidationRejectsTheWrongShapeAndRetries() {
        var calls = new AtomicInteger();
        ChatModel fixture = prompt -> {
            String reply = calls.incrementAndGet() == 1 ? INVALID : VALID;
            return new ChatResponse(List.of(new Generation(new AssistantMessage(reply))));
        };

        WirelessChargingReply result = ChatClient.builder(fixture).build()
                .prompt()
                .user("Classify S7 wireless charging.")
                .call()
                .entity(WirelessChargingReply.class, spec -> spec.validateSchema());

        assertEquals(2, calls.get());
        assertEquals("UNSUPPORTED", result.status());
    }
}
