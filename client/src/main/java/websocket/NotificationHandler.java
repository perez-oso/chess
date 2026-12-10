package websocket;

import model.GameData;
import websocket.messages.ServerMessage;

public interface NotificationHandler {
    void notify(ServerMessage message);
    GameData getGameData();
    void printGameData();
}
