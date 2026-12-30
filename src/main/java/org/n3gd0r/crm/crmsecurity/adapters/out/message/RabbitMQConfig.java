package org.n3gd0r.crm.crmsecurity.adapters.out.message;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class RabbitMQConfig {
    @Bean
    MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    TopicExchange eventsExchange(@Value("${gym.crm.messaging.exchanges.events}") String eventsExchange) {
        return ExchangeBuilder.topicExchange(eventsExchange).durable(true).build();
    }

    @Bean
    TopicExchange eventsDlxExchange(@Value("${gym.crm.messaging.exchanges.events-dlx}") String eventsDlxExchange) {
        return ExchangeBuilder.topicExchange(eventsDlxExchange).durable(true).build();
    }

    @Bean
    TopicExchange requestsExchange(@Value("${gym.crm.messaging.exchanges.security}") String securityExchange) {
        return ExchangeBuilder.topicExchange(securityExchange).durable(true).build();
    }

    @Bean
    Queue matchQueue(@Value("${gym.crm.messaging.queues.match}") String queue) {
        return QueueBuilder.durable(queue).build();
    }

    @Bean
    Queue changeQueue(@Value("${gym.crm.messaging.queues.change}") String queue) {
        return QueueBuilder.durable(queue).build();
    }

    @Bean
    Binding matchBinding(Queue matchQueue, TopicExchange requestsExchange, @Value("${gym.crm.messaging.routing-keys.user-match}") String routingKey) {
        return BindingBuilder.bind(matchQueue).to(requestsExchange).with(routingKey);
    }

    @Bean
    Binding passwordbinding(Queue changeQueue, TopicExchange requestsExchange, @Value("${gym.crm.messaging.routing-keys.user-change}") String routingKey) {
        return BindingBuilder.bind(changeQueue).to(requestsExchange).with(routingKey);
    }
}
