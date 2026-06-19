package org.example.jsonprotocol;
import org.example.dto.DTOUtils;
import org.example.model.User;

public class JsonProtocolUtils {
    public static Request createLoginRequest(User user) {
        Request req = new Request();
        req.setType(RequestType.LOGIN);
        req.setUser(DTOUtils.getDTO(user));
        return req;
    }
    public static Request createLogoutRequest(User user) {
        Request req = new Request();
        req.setType(RequestType.LOGOUT);
        req.setUser(DTOUtils.getDTO(user));
        return req;
    }
    public static Request createStartGameRequest(User user) {
        Request req = new Request();
        req.setType(RequestType.START_GAME);
        req.setUser(DTOUtils.getDTO(user));
        return req;
    }
    public static Request createChoosePositionRequest(User user, Long sessionId, int row, int col) {
        Request req = new Request();
        req.setType(RequestType.CHOOSE_POSITION);
        req.setUser(DTOUtils.getDTO(user));
        req.setSessionId(sessionId);
        req.setRow(row);
        req.setCol(col);
        return req;
    }
    public static Request createGetLeaderboardRequest() {
        Request req = new Request();
        req.setType(RequestType.GET_LEADERBOARD);
        return req;
    }
    public static Response createOkResponse() {
        Response resp = new Response();
        resp.setType(ResponseType.OK);
        return resp;
    }
    public static Response createErrorResponse(String errorMessage) {
        Response resp = new Response();
        resp.setType(ResponseType.ERROR);
        resp.setErrorMessage(errorMessage);
        return resp;
    }
}