package com.ecommerce.config;


import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;

@Configurable
public class kafkaOrderTopicConfig {

    @Bean
    public NewTopic  orderTopic() {
        return TopicBuilder
                .name("order-topic")
                .build();
    }
}
