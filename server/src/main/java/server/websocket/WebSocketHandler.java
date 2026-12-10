package server.websocket;

import chess.ChessGame;
import chess.ChessMove;
import chess.InvalidMoveException;
import com.google.gson.Gson;
import dataaccess.*;
import io.javalin.websocket.*;
import kotlin.TuplesKt;
import model.AuthData;
import model.GameData;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Assertions;
import websocket.commands.UserGameCommand;
import org.eclipse.jetty.websocket.api.Session;
import websocket.messages.ErrorMessage;
import websocket.messages.GameDataMessage;
import websocket.messages.Notification;
import websocket.messages.ServerMessage;

import java.io.IOException;


public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {
    private final ConnectionManager connections = new ConnectionManager();
    private final DataAccess dataAccess = new MySQLDataAccess();

    @Override
    public void handleClose(@NotNull WsCloseContext wsCloseContext) throws Exception {
        System.out.println("websocket closed.");
    }

    @Override
    public void handleConnect(@NotNull WsConnectContext ctx) throws Exception {
        System.out.println("websocket connected.");
        ctx.enableAutomaticPings();
    }

    @Override
    public void handleMessage(@NotNull WsMessageContext ctx) throws Exception {
        Session session = ctx.session;

        try {
            UserGameCommand command = new Gson().fromJson(ctx.message(), UserGameCommand.class);
            int gameID = command.getGameID();
            GameData gameData = dataAccess.getGame(gameID);

            if (gameData == null) {throw new BadRequestException("Error: invalid game ID.");}
            String username = getUsername(command.getAuthToken());

            switch (command.getCommandType()) {
                case CONNECT -> connect(session, username, gameData, command);
                case MAKE_MOVE -> makeMove(session, username, gameData, command);
                case LEAVE -> leave(session, username, gameData, command);
                case RESIGN -> resign(session, username, gameData);
            }
        } catch (UnauthorizedException ex) {
            sendMessage(session, new ErrorMessage("Error: unauthorized."));
        } catch (DataAccessException ex) {
            sendMessage(session, new ErrorMessage("Database error."));
        } catch (IOException ex) {
            ex.printStackTrace();
        } catch (BadRequestException ex) {
            sendMessage(session, new ErrorMessage(ex.getMessage()));
        }
    }

    String getUsername(String authToken) throws DataAccessException {
        AuthData authData = dataAccess.getAuth(authToken);

        if (authData == null) {
            throw new UnauthorizedException("");
        }

        return authData.username();
    }

    private void sendMessage(Session session, Object serverMessage) throws IOException {
        String json = new Gson().toJson(serverMessage);
        session.getRemote().sendString(json);
    }

    private void connect(Session session, String username, GameData gameData, UserGameCommand command) throws IOException {
        System.out.printf("user '%s' joined game '%s' as %s player.%n", username, gameData.gameName(), playerColor(username, gameData));

        connections.add(command.getGameID(), session);
        sendMessage(session, new GameDataMessage(gameData, playerColor(username, gameData)));
        connections.broadcast(session, command.getGameID(), 
                new Notification(String.format("%s joined as %s", username, playerColor(username, gameData))));
    }

    private void leave(Session session, String username, GameData gameData, UserGameCommand command) throws IOException, DataAccessException {
        System.out.printf("user '%s' left game '%s'.%n", username, gameData.gameName());

        if (!gameData.game().isGameOver()) {
            if (playerColor(username, gameData) == ChessGame.TeamColor.WHITE) {
                dataAccess.setWhitePlayer(gameData.gameID(), null);
            } else if (playerColor(username, gameData) == ChessGame.TeamColor.BLACK) {
                dataAccess.setBlackPlayer(gameData.gameID(), null);
            }
        }

        String msg = String.format("%s left the game", username);
        ServerMessage serverMessage = new Notification(msg);
        connections.broadcast(session, command.getGameID(), serverMessage);
        connections.remove(command.getGameID(), session);
    }

    static private ChessGame.TeamColor playerColor(String username, GameData gameData) {
        if (username.equals(gameData.blackUsername())) {
            return ChessGame.TeamColor.BLACK;
        } else if (username.equals(gameData.whiteUsername())) {
            return ChessGame.TeamColor.WHITE;
        }

        return null;
    }

    private void makeMove(Session session, String username, GameData gameData, UserGameCommand command) throws DataAccessException, IOException {
        ChessMove move = command.getMove();
        ChessGame game = gameData.game();
        int gameID = gameData.gameID();
        System.out.printf("user '%s' made move %s in game '%s'%n", username, move.toString(), gameData.gameName());

        try {
            Assertions.assertFalse(game.isGameOver());
        } catch (AssertionError ex) {
            sendMessage(session, new ErrorMessage("game has ended"));
            return;
        }

        try {
            ChessGame.TeamColor teamColor = playerColor(username, gameData);
            Assertions.assertSame(teamColor, game.getTeamTurn());
            game.makeMove(move);
            dataAccess.updateGame(gameData);
            GameDataMessage gameDataMessage = new GameDataMessage(gameData, teamColor);
            connections.broadcast(null, gameID, gameDataMessage);
            connections.broadcast(session, gameID, new Notification(String.format("%s played %s", username, move)));
        } catch (InvalidMoveException ex) {
            sendMessage(session, new ErrorMessage("invalid move"));
        } catch (AssertionError ex) {
            sendMessage(session, new ErrorMessage(String.format("it is %s's turn", game.getTeamTurn())));
        }

        if (game.isInCheckmate()) {
            game.endGame();
            sendMessage(session, new Notification("you won!"));
            connections.broadcast(session, gameID, new Notification(String.format("%s won!", username)));
        } else if (game.isInStalemate()) {
            game.endGame();
            connections.broadcast(null, gameID, new Notification("stalemate! no valid moves left"));
        }
    }

    private void resign(Session session, String username, GameData gameData) throws IOException, DataAccessException {
        ChessGame game = gameData.game();

        try {
            Assertions.assertFalse(game.isGameOver());
        } catch (AssertionError ex) {
            sendMessage(session, new ErrorMessage("game has already ended"));
            return;
        }

        try {
            Assertions.assertNotNull(playerColor(username, gameData));
            game.endGame();
            dataAccess.updateGame(gameData);
            sendMessage(session, new Notification("you resigned"));
            System.out.printf("user '%s' resigned from game '%s'.%n", username, gameData.gameName());
            connections.broadcast(session, gameData.gameID(), new Notification(String.format("%s resigned", username)));
        } catch (AssertionError ex) {
            sendMessage(session, new ErrorMessage("observers cannot resign"));
        }
    }
}
