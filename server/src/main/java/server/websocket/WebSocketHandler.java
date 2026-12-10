package server.websocket;

import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPosition;
import chess.InvalidMoveException;
import com.google.gson.Gson;
import dataaccess.*;
import io.javalin.websocket.*;
import kotlin.TuplesKt;
import model.AuthData;
import model.GameData;
import org.jetbrains.annotations.NotNull;
import server.Server;
import websocket.commands.UserGameCommand;
import org.eclipse.jetty.websocket.api.Session;
import websocket.messages.ErrorMessage;
import websocket.messages.GameDataMessage;
import websocket.messages.Notification;
import websocket.messages.ServerMessage;

import javax.xml.crypto.Data;
import java.io.IOException;

import static websocket.messages.ServerMessage.ServerMessageType.*;


public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {
    private final ConnectionManager connections = new ConnectionManager();
    private final DataAccess dataAccess = new MySQLDataAccess();

    @Override
    public void handleClose(@NotNull WsCloseContext wsCloseContext) throws Exception {
        System.out.println("Websocket closed");
    }

    @Override
    public void handleConnect(@NotNull WsConnectContext ctx) throws Exception {
        System.out.println("Websocket connected");
        ctx.enableAutomaticPings();
    }

    @Override
    public void handleMessage(@NotNull WsMessageContext ctx) throws Exception {
        Session session = ctx.session;

        try {
            UserGameCommand command = new Gson().fromJson(ctx.message(), UserGameCommand.class);
            int gameID = command.getGameID();
            GameData game = dataAccess.getGame(gameID);

            if (game == null) {throw new BadRequestException("Error: invalid game ID.");}
            String username = getUsername(command.getAuthToken());

            switch (command.getCommandType()) {
                case CONNECT -> connect(session, username, game, command);
                case MAKE_MOVE -> makeMove(session, username, game, command);
                case LEAVE -> leave(session, username, command);
//                case RESIGN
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

    private void sendMessage(Session session, ServerMessage serverMessage) throws IOException {
        String json = new Gson().toJson(serverMessage);
        session.getRemote().sendString(json);
    }

    private void connect(Session session, String username, GameData game, UserGameCommand command) throws IOException {
        System.out.printf("%s connected.%n", username);

        connections.add(command.getGameID(), session);
        sendMessage(session, new GameDataMessage(game));
        connections.broadcast(session, command.getGameID(), new Notification(""));
    }

    private void leave(Session session, String username, UserGameCommand command) throws IOException {
        System.out.printf("%s left.%n", username);
        String msg = String.format("%s left the game.", username);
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

        try {
            gameData.game().makeMove(move);
            dataAccess.updateBoard(gameData);
            GameDataMessage gameDataMessage = new GameDataMessage(gameData);
            connections.broadcast(null, gameData.gameID(), gameDataMessage);
            connections.broadcast(session, gameData.gameID(), new Notification(String.format("%s played %s", username, move.toString())));
        } catch (InvalidMoveException ex) {
            sendMessage(session, new ErrorMessage("Invalid move."));
        }
    }
}
