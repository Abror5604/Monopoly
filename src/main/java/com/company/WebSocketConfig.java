package com.company;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // This sets up the "outbound" and "inbound" prefixes
        config.enableSimpleBroker("/topic"); // For server -> client (broadcasts)
        config.setApplicationDestinationPrefixes("/app"); // For client -> server (actions)
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // This is the "Door" the browser knocks on to start the connection
        registry.addEndpoint("/ws")
                .setAllowedOrigins("https://v0-monopoly-game-logic.vercel.app/") // Trust the React app
                .withSockJS(); // Enables fallback options for older browsers
    }
}