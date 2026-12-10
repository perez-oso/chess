package websocket.messages;

import com.google.gson.Gson;
import model.GameData;

public class GameDataMessage extends ServerMessage {
    public GameDataMessage(GameData gameData) {
        this.serverMessageType = ServerMessageType.LOAD_GAME;
        this.message = new Gson().toJson(gameData);
    }
}

