package card.integration.config;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

import java.util.Map;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public KafkaAdmin kafkaAdmin(@Value("${spring.kafka.bootstrap-servers}") String servers) {
        return new KafkaAdmin(Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, servers));
    }

    @Bean
    public NewTopic resultsTopic() {
        return TopicBuilder.name("card.results.v1").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic applicationsTopic() {
        return TopicBuilder.name("card.commands.v1")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
