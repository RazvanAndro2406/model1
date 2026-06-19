package org.example.utils;

import org.example.jsonprotocol.ChatClientJsonWorker;
import org.example.services.IChatServices;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.Socket;

public class ChatJsonConcurrentServer extends AbsConcurrentServer {
    private final IChatServices chatServices;
    private static final Logger logger = LogManager.getLogger(ChatJsonConcurrentServer.class);

    public ChatJsonConcurrentServer(int port, IChatServices chatServices) {
        super(port);
        this.chatServices = chatServices;
        logger.info("ChatJsonConcurrentServer pornit pe portul " + port);
    }

    @Override
    protected Thread createWorker(Socket client) {
        // Creăm worker-ul care va discuta cu clientul folosind implementarea noastră
        ChatClientJsonWorker worker = new ChatClientJsonWorker(chatServices, client);
        return new Thread(worker);
    }
}