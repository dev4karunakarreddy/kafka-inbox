package demo;

import java.util.ArrayDeque;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/messages")
public class Messages {
    public record Input(String text) {}
    public record Message(String id, String text) {}

    private final KafkaTemplate<String, String> kafka;
    private final ArrayDeque<Message> recent = new ArrayDeque<>();

    public Messages(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<Message> publish(@RequestBody Input input) {
        String text = input.text();
        if (text == null || text.isBlank() || text.length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Provide nonblank text up to 1000 characters");
        }
        String id = UUID.randomUUID().toString();
        return kafka.send(InboxApplication.TOPIC, id, text)
                .thenApply(result -> new Message(id, text));
    }

    @KafkaListener(topics = InboxApplication.TOPIC)
    public synchronized void receive(ConsumerRecord<String, String> record) {
        recent.addFirst(new Message(record.key(), record.value()));
        if (recent.size() > 50) {
            recent.removeLast();
        }
    }

    @GetMapping
    public synchronized List<Message> list() {
        return List.copyOf(recent);
    }
}
