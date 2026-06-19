package org.example.jsonprotocol;

import org.example.dto.DTOUtils;
import org.example.model.GameSession;
import org.example.model.LeaderboardEntry;
import org.example.model.MoveResult;
import org.example.model.User;
import org.example.services.*;
import org.example.utils.TextUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class ChatClientJsonWorker implements Runnable, IChatObserver {
    private final IChatServices server;
    private Socket connection;
    private BufferedReader input;
    private PrintWriter output;
    private com.google.gson.Gson gsonFormatter;
    private volatile boolean connected;
    private static Logger logger = LogManager.getLogger(ChatClientJsonWorker.class);

    public ChatClientJsonWorker(IChatServices server, Socket connection) {
        this.server = server;
        this.connection = connection;
        gsonFormatter = GsonFactory.create();
        try {
            output = new PrintWriter(connection.getOutputStream());
            input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            connected = true;
        } catch (IOException e) {
            logger.error("Error initializing worker", e);
        }
    }

    public void run() {
        while(connected) {
            try {
                String requestLine = input.readLine();
                if (requestLine == null) { connected = false; break; }
                Request request = gsonFormatter.fromJson(requestLine, Request.class);
                Response response = handleRequest(request);
                if (response != null) {
                    sendResponse(response);
                }
            } catch (IOException e) {
                connected = false;
            }
        }
        try {
            input.close(); output.close(); connection.close();
        } catch (IOException e) {
            logger.error(e);
        }
    }

    private Response handleRequest(Request request) {
        try {
            switch (request.getType()) {
                case LOGIN:
                    User user = DTOUtils.getFromDTO(request.getUser());
                    user.setPasswd(TextUtils.simpleDecode(user.getPasswd()));
                    server.login(user, this);
                    return JsonProtocolUtils.createOkResponse();

                case LOGOUT:
                    User logoutUser = DTOUtils.getFromDTO(request.getUser());
                    server.logout(logoutUser, this);
                    connected = false;
                    return JsonProtocolUtils.createOkResponse();

                case START_GAME:
                    User player = DTOUtils.getFromDTO(request.getUser());
                    GameSession session = server.startGame(player);
                    Response startResp = new Response();
                    startResp.setType(ResponseType.GAME_STARTED_RESPONSE);
                    startResp.setGameSession(session);
                    return startResp;

                case CHOOSE_POSITION:
                    User movePlayer = DTOUtils.getFromDTO(request.getUser());
                    MoveResult moveResult = server.choosePosition(movePlayer, request.getSessionId(), request.getRow(), request.getCol());
                    Response moveResp = new Response();
                    moveResp.setType(ResponseType.CHOOSE_POSITION_RESPONSE);
                    moveResp.setMoveResult(moveResult);
                    return moveResp;

                case GET_LEADERBOARD:
                    List<LeaderboardEntry> leaderboard = server.getLeaderboard();
                    Response boardResp = new Response();
                    boardResp.setType(ResponseType.GET_LEADERBOARD_RESPONSE);
                    boardResp.setLeaderboardEntries(leaderboard.toArray(new LeaderboardEntry[0]));
                    return boardResp;

                default:
                    return JsonProtocolUtils.createErrorResponse("Unknown request");
            }
        } catch (ChatException e) {
            return JsonProtocolUtils.createErrorResponse(e.getMessage());
        }
    }

    private void sendResponse(Response response) throws IOException {
        String responseLine = gsonFormatter.toJson(response);
        synchronized (output) {
            output.println(responseLine);
            output.flush();
        }
    }

    // --- Apelată de Server când se schimbă clasamentul pentru a notifica acest client ---
    @Override
    public void leaderboardUpdated(List<LeaderboardEntry> newLeaderboard) throws ChatException {
        Response resp = new Response();
        resp.setType(ResponseType.LEADERBOARD_UPDATED);
        resp.setLeaderboardEntries(newLeaderboard.toArray(new LeaderboardEntry[0]));
        try {
            sendResponse(resp);
        } catch (IOException e) {
            throw new ChatException("Error sending leaderboard update", e);
        }
    }
}