package org.n3gd0r.crm.crmsecurity.adapters.out.message;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gym.crm.messaging")
public record MessageProperties(
        String events,
        String eventsDlx,
        String exchange,
        String queue,
        String routingKey,
        long timeout) {
}
