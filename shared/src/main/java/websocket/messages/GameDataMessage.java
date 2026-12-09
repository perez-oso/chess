package websocket.messages;

import model.GameData;

public class GameDataMessage extends ServerMessage {
    GameData game;

    public GameDataMessage(GameData game) {
        this.serverMessageType = ServerMessageType.LOAD_GAME;
        this.game = game;
    }
}

