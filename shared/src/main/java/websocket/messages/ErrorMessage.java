package websocket.messages;

public class ErrorMessage extends ServerMessage {
    String errorMessage;

    public ErrorMessage(String message) {
        this.serverMessageType = ServerMessageType.ERROR;
        this.errorMessage = message;
    }
}
