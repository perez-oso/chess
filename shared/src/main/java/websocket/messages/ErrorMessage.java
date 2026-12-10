package websocket.messages;

public class ErrorMessage extends ServerMessage {
    public String errorMessage;

    public ErrorMessage(String message) {
        this.serverMessageType = ServerMessageType.ERROR;
        this.errorMessage = message;
        this.message = message;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }
}
