package websocket;

import chess.ChessGame;
import com.google.gson.Gson;
import model.GameData;
import org.junit.jupiter.api.TestMethodOrder;
import ui.EscapeSequences;
import websocket.messages.ErrorMessage;
import websocket.messages.GameDataMessage;
import websocket.messages.ServerMessage;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

public class ClientNotificationHandler implements NotificationHandler {
    public GameData gameData = null;

    @Override
    public void notify(ServerMessage message, ChessGame.TeamColor teamColor) {
        switch (message.getServerMessageType()) {
            case NOTIFICATION -> System.out.println("\n"
                    + EscapeSequences.SET_TEXT_COLOR_GREEN + message.getMessage()
                    + EscapeSequences.RESET_TEXT_COLOR);
            case ERROR -> System.err.println("\n" + message.getMessage());
            case LOAD_GAME -> loadGame(message, teamColor);
        }
        System.out.flush();
        System.err.flush();
    }

    private void loadGame(ServerMessage message, ChessGame.TeamColor teamColor) {
        gameData = new Gson().fromJson(message.getMessage(), GameData.class);
        printGameData(teamColor);
    }

    public void printGameData(ChessGame.TeamColor teamColor) {
        GameData gameData = this.gameData;
        System.out.println();
        System.out.println("\n" + EscapeSequences.SET_TEXT_COLOR_GREEN +
                String.format("%s: %s (white) vs. %s (black) %s",
                        gameData.gameName(),
                        gameData.whiteUsername() == null ? "____" : gameData.whiteUsername(),
                        gameData.blackUsername() == null ? "____" : gameData.blackUsername(),
                        gameData.game().isGameOver() ? "(ended)" : "")
                + EscapeSequences.RESET_TEXT_COLOR);
        System.out.println("\n" + gameData.game().getBoard().toString(teamColor));
    }

    public GameData getGameData() {
        return gameData;
    }
}
