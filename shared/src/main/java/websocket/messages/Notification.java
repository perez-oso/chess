package websocket.messages;

import model.GameData;

public class Notification extends ServerMessage {
    GameData game;

    public Notification(String msg) {
        this.serverMessageType = ServerMessageType.NOTIFICATION;
        this.message = msg;
    }
}
