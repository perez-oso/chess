package websocket;

import chess.ChessGame;
import model.GameData;
import websocket.messages.ServerMessage;

public interface NotificationHandler {
    void notify(ServerMessage message, ChessGame.TeamColor teamColor);
    GameData getGameData();
    void printGameData(ChessGame.TeamColor teamColor);
}
