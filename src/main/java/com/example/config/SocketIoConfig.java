package com.example.config;


import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import com.corundumstudio.socketio.Configuration;
import com.corundumstudio.socketio.SocketIOServer;
import com.example.repository.UserRepository;

import jakarta.annotation.PreDestroy;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class SocketIoConfig {
	@Value("${socket.host}")
	private String socketHost;
	@Value("${socket.port}")
	private int socketPort;
	private SocketIOServer server;
	public static final Map<Long, UUID> userSessions = new ConcurrentHashMap<>();
	@Autowired
	private UserRepository userRepository;
	 
	@Bean
	public SocketIOServer socketIoServer() {
		Configuration config=new Configuration();
		config.setHostname(socketHost);
		config.setPort(socketPort);
		server=new SocketIOServer(config);
		server.start();
		 // 1. When a user connects, save their username from the URL
        server.addConnectListener(client -> {
            String userid = client.getHandshakeData().getSingleUrlParam("userid");
            if (userid != null) {
            	try {
            		Long id=Long.parseLong(userid);
            		boolean existsById = userRepository.existsById(id);
            		if(existsById) {
            			 userSessions.put(id, client.getSessionId());
                         log.info("User [{}] connected with Session ID: {}", userid, client.getSessionId());
            		}
            		else {
            			client.disconnect();
            			return;
            		}
            	}
            	catch(Exception e) {
            		
            		client.disconnect();
            		
            	}
            }
            else {
            	client.disconnect();
            	return;
            }
        });

        // 2. When a user disconnects, remove them from the map
        server.addDisconnectListener(client -> {
            userSessions.values().remove(client.getSessionId());
            log.info("Client disconnected: {}", client.getSessionId());
        });
        return server;
	}
	
	@PreDestroy
	public void stopSocketServer() {
		this.server.stop();
	}
}
