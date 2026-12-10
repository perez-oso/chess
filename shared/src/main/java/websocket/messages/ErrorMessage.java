package websocket.messages;

public class ErrorMessage extends ServerMessage {
    public ErrorMessage(String message) {
        this.serverMessageType = ServerMessageType.ERROR;
        this.errorMessage = message;
//        this.message = message;
    }
}
