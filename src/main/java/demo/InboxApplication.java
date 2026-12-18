package demo;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;

@SpringBootApplication
public class InboxApplication {
    static final String TOPIC = "inbox.messages";

    public static void main(String[] args) {
        SpringApplication.run(InboxApplication.class, args);
    }

    @Bean
    NewTopic messagesTopic() {
        return TopicBuilder.name(TOPIC).partitions(1).replicas(1).build();
    }
}
