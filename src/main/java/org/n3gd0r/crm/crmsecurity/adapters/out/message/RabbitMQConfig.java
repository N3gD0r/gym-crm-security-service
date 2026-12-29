package org.n3gd0r.crm.crmsecurity.adapters.out.message;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties({MessageProperties.class})
public class RabbitMQConfig {
    private final MessageProperties messageProperties;

    @Bean
    MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    TopicExchange eventsExchange() {
        return ExchangeBuilder.topicExchange(messageProperties.events()).durable(true).build();
    }

    @Bean
    TopicExchange eventsDlx() {
        return ExchangeBuilder.topicExchange(messageProperties.eventsDlx()).durable(true).build();
    }

    @Bean
    TopicExchange requestsExchange() {
        return ExchangeBuilder.topicExchange(messageProperties.exchange()).durable(true).build();
    }

    @Bean
    Queue issueTokenQueue() {
        return QueueBuilder.durable(messageProperties.queue()).build();
    }

    @Bean
    Binding issueTokenBinding(TopicExchange requestsExchange) {
        return BindingBuilder.bind(issueTokenQueue()).to(requestsExchange).with(messageProperties.routingKey());
    }
}
