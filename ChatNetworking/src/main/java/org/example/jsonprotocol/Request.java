package org.example.jsonprotocol;
import org.example.dto.UserDTO;

public class Request {
    private RequestType type;
    private UserDTO user;

    // Câmpuri specifice pentru a trimite mutarea jucătorului
    private Long sessionId;
    private int row;
    private int col;

    public Request() {}

    public RequestType getType() { return type; }
    public void setType(RequestType type) { this.type = type; }
    public UserDTO getUser() { return user; }
    public void setUser(UserDTO user) { this.user = user; }
    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }
    public int getCol() { return col; }
    public void setCol(int col) { this.col = col; }
}