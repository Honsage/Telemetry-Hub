package ru.honsage.practice.iot.alerting.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic alertsRaisedTopic() {
        return TopicBuilder.name("alerts.raised")
                .partitions(1)
                .replicas(1)
                .build();
    }
}