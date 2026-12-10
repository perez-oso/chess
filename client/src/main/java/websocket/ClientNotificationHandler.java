package websocket;

import chess.ChessGame;
import com.google.gson.Gson;
import model.GameData;
import ui.EscapeSequences;
import websocket.messages.ServerMessage;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

public class ClientNotificationHandler implements NotificationHandler {
    public GameData gameData = null;

    @Override
    public void notify(ServerMessage message) {
        switch (message.getServerMessageType()) {
            case NOTIFICATION -> System.out.println(message.getMessage());
            case ERROR -> System.err.println(message.getMessage());
            case LOAD_GAME -> loadGame(message.getMessage());
        }
    }

    private void loadGame(String json) {
        gameData = new Gson().fromJson(json, GameData.class);
        printGameData();
    }

    public void printGameData() {
        GameData gameData = this.gameData;
        System.out.println("\n" + EscapeSequences.SET_TEXT_COLOR_GREEN +
                String.format("%s: %s (white) vs. %s (black)",
                        gameData.gameName(),
                        gameData.whiteUsername() == null ? "____" : gameData.whiteUsername(),
                        gameData.blackUsername() == null ? "____" : gameData.blackUsername()) +
                EscapeSequences.RESET_TEXT_COLOR);
        System.out.println("\n" + gameData.game().getBoard().toString(true));
        System.out.flush();
    }

    public GameData getGameData() {
        return gameData;
    }
}
