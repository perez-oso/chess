package websocket.messages;

public class Notification extends ServerMessage {
    public Notification(String msg) {
        this.serverMessageType = ServerMessageType.NOTIFICATION;
        this.message = msg;
    }
}
