package card.integration;

import card.kafka.config.KafkaConsumerConfig;
import card.kafka.config.KafkaProducerConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Map;

@EnableScheduling
@SpringBootApplication
@Import({KafkaProducerConfig.class, KafkaConsumerConfig.class})
public class Main {

    public static void main(String[] args) {
        var app = new SpringApplication(Main.class);
        app.setDefaultProperties(Map.of("server.port", "8081"));
        app.run(args);
    }
}
