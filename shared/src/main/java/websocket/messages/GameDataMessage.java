package websocket.messages;

import chess.ChessGame;
import com.google.gson.Gson;
import model.GameData;

public class GameDataMessage extends ServerMessage {
    public GameDataMessage(GameData gameData, ChessGame.TeamColor teamColor) {
        this.serverMessageType = ServerMessageType.LOAD_GAME;
        this.game = new Gson().toJson(gameData);
        this.teamColor = teamColor;
    }
}

