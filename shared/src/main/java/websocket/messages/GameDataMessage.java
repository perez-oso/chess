package websocket.messages;

import chess.ChessGame;
import com.google.gson.Gson;
import model.GameData;

public class GameDataMessage extends ServerMessage {
    public String game;

    public GameDataMessage(GameData gameData, ChessGame.TeamColor teamColor) {
        this.serverMessageType = ServerMessageType.LOAD_GAME;
        this.game = new Gson().toJson(gameData);
        this.message = new Gson().toJson(gameData);
        this.teamColor = teamColor;
    }

    public ChessGame.TeamColor getTeamColor() {
        return this.teamColor;
    }

    public String getGameJson() {
        return this.game;
    }
}

