package org.example.jsonprotocol;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.GameSession;
import org.example.model.LeaderboardEntry;
import org.example.model.MoveResult;
import org.example.model.User;
import org.example.services.ChatException;
import org.example.services.IChatObserver;
import org.example.services.IChatServices;
import org.example.utils.TextUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ChatServicesJsonProxy implements IChatServices {
    private final String host;
    private final int port;
    private IChatObserver client;
    private BufferedReader input;
    private PrintWriter output;
    private com.google.gson.Gson gsonFormatter;
    private Socket connection;
    private final BlockingQueue<Response> qresponses;
    private volatile boolean finished;
    private static final Logger logger = LogManager.getLogger(ChatServicesJsonProxy.class);

    public ChatServicesJsonProxy(String host, int port) {
        this.host = host;
        this.port = port;
        this.qresponses = new LinkedBlockingQueue<>();
    }

    @Override
    public synchronized void login(User user, IChatObserver client) throws ChatException {
        initializeConnection();
        user.setPasswd(TextUtils.simpleEncode(user.getPasswd()));
        Request req = JsonProtocolUtils.createLoginRequest(user);
        Response response = sendRequestAndRead(req);
        if (response.getType() == ResponseType.OK) {
            this.client = client;
            return;
        }
        if (response.getType() == ResponseType.ERROR) {
            closeConnection();
            throw new ChatException(response.getErrorMessage());
        }
    }

    @Override
    public synchronized void logout(User user, IChatObserver client) throws ChatException {
        Request req = JsonProtocolUtils.createLogoutRequest(user);
        Response response = sendRequestAndRead(req);
        closeConnection();
        if (response.getType() == ResponseType.ERROR) {
            throw new ChatException(response.getErrorMessage());
        }
    }

    // --- METODE PENTRU JOC ---

    @Override
    public GameSession startGame(User user) throws ChatException {
        Request req = JsonProtocolUtils.createStartGameRequest(user);
        Response resp = sendDomainRequest(req);
        return resp.getGameSession(); // Așteptăm sesiunea creată pe server
    }

    @Override
    public MoveResult choosePosition(User user, Long sessionId, int row, int col) throws ChatException {
        Request req = JsonProtocolUtils.createChoosePositionRequest(user, sessionId, row, col);
        Response resp = sendDomainRequest(req);
        return resp.getMoveResult();
    }

    @Override
    public List<LeaderboardEntry> getLeaderboard() throws ChatException {
        Request req = JsonProtocolUtils.createGetLeaderboardRequest();
        Response resp = sendDomainRequest(req);
        return Arrays.asList(resp.getLeaderboardEntries());
    }

    // --- UTILITIES ---

    private Response sendDomainRequest(Request request) throws ChatException {
        Response response = sendRequestAndRead(request);
        if (response.getType() == ResponseType.ERROR) {
            throw new ChatException(response.getErrorMessage());
        }
        return response;
    }

    private Response sendRequestAndRead(Request request) throws ChatException {
        ensureConnected();
        sendRequest(request);
        return readResponse();
    }

    private void ensureConnected() throws ChatException {
        if (connection == null || connection.isClosed() || finished) {
            initializeConnection();
        }
    }

    private void sendRequest(Request request) throws ChatException {
        String reqLine = gsonFormatter.toJson(request);
        try {
            output.println(reqLine);
            output.flush();
        } catch (Exception e) {
            throw new ChatException("Error sending request", e);
        }
    }

    private Response readResponse() throws ChatException {
        try {
            return qresponses.take();
        } catch (InterruptedException e) {
            throw new ChatException("Interrupted waiting for response", e);
        }
    }

    private void initializeConnection() throws ChatException {
        try {
            gsonFormatter = GsonFactory.create();
            connection = new Socket(host, port);
            output = new PrintWriter(connection.getOutputStream());
            output.flush();
            input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            finished = false;
            startReader();
        } catch (IOException e) {
            throw new ChatException("Nu ma pot conecta la server", e);
        }
    }

    private void closeConnection() {
        finished = true;
        try {
            if (connection != null) connection.close();
            if (input != null) input.close();
            if (output != null) output.close();

            client = null;
        } catch (IOException e) {
            logger.error("Error closing client connection", e);
        }
    }

    private void startReader() {
        Thread tw = new Thread(new ReaderThread());
        tw.setDaemon(true);
        tw.start();
    }

    // AICI INTERCEPTĂM MESAJUL CAND CINEVA TERMINA UN JOC
    private void handleUpdate(Response response) {
        if (client == null) return;
        if (response.getType() == ResponseType.LEADERBOARD_UPDATED) {
            try {
                client.leaderboardUpdated(Arrays.asList(response.getLeaderboardEntries()));
            } catch (ChatException e) {
                logger.error("Error invoking leaderboardUpdated", e);
            }
        }
    }

    private class ReaderThread implements Runnable {
        @Override
        public void run() {
            while (!finished) {
                try {
                    String responseLine = input.readLine();
                    if (responseLine == null) {
                        finished = true;
                        break;
                    }
                    Response response = gsonFormatter.fromJson(responseLine, Response.class);
                    // Daca e o notificare push (LEADERBOARD_UPDATED), o procesam direct pe loc
                    if (response.getType() == ResponseType.LEADERBOARD_UPDATED) {
                        handleUpdate(response);
                    } else {
                        // Altfel, o punem in coada pentru functia care a facut request-ul (ex: startGame)
                        qresponses.put(response);
                    }
                } catch (Exception e) {
                    finished = true;
                }
            }
        }
    }
}