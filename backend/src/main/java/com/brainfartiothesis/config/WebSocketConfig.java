package com.brainfartiothesis.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration //Config
@EnableWebSocketMessageBroker //Activates websocket message handler
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) { //How messages are sent and received
        config.enableSimpleBroker("/topic"); //Used to send to many users
        config.setApplicationDestinationPrefixes("/app"); //Prefix to send message to backend
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) { //Connection address
        registry.addEndpoint("/ws");
    }
}