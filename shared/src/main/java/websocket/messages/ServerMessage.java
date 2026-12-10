package websocket.messages;

import chess.ChessGame;
import model.GameData;

import java.util.Objects;

/**
 * Represents a Message the server can send through a WebSocket
 * <p>
 * Note: You can add to this class, but you should not alter the existing
 * methods.
 */
public class ServerMessage {
    ServerMessageType serverMessageType;
    String message;
    String errorMessage;
    String game;
    ChessGame.TeamColor teamColor;

    public ServerMessage() {
    }

    public enum ServerMessageType {
        LOAD_GAME,
        ERROR,
        NOTIFICATION
    }

    public ServerMessage(ServerMessageType type, String message) {
        this.serverMessageType = type;
        this.message = message;
    }

    public String getMessage() {return this.message;}

    public ServerMessageType getServerMessageType() {
        return this.serverMessageType;
    }

    public String getGameJson() {
        return this.game;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    public ChessGame.TeamColor getTeamColor() {
        return this.teamColor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServerMessage that)) {
            return false;
        }
        return getServerMessageType() == that.getServerMessageType();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getServerMessageType());
    }
}
