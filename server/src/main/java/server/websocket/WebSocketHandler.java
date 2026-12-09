package server.websocket;

import com.google.gson.Gson;
import dataaccess.DataAccess;
import dataaccess.DataAccessException;
import dataaccess.MySQLDataAccess;
import dataaccess.UnauthorizedException;
import io.javalin.websocket.*;
import model.AuthData;
import model.GameData;
import org.jetbrains.annotations.NotNull;
import server.Server;
import websocket.commands.UserGameCommand;
import org.eclipse.jetty.websocket.api.Session;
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
            String username = getUsername(command.getAuthToken());

            switch (command.getCommandType()) {
                case CONNECT -> connect(session, username, game);
//                case MAKE_MOVE -> makeMove(command.getAuthToken(), ctx.session);
                case LEAVE -> leave(session, username, command);
//                case RESIGN
            }
        } catch (UnauthorizedException ex) {
            sendMessage(session, ERROR, "Error: unauthorized.");
        } catch (DataAccessException ex) {
            sendMessage(session, ERROR, "Database error.");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    String getUsername(String authToken) throws DataAccessException {
        return dataAccess.getAuth(authToken).username();
    }

    private void sendMessage(Session session, ServerMessage.ServerMessageType messageType, String Msg) throws IOException {
        ServerMessage serverMessage = new ServerMessage(messageType, Msg);
        String json = new Gson().toJson(serverMessage);
        session.getRemote().sendString(json);
    }

    private void connect(Session session, String username, GameData game) throws IOException {
        System.out.printf("%s connected.%n", username);
        connections.add(game.gameID(), session);

        ServerMessage serverMessage = new ServerMessage(LOAD_GAME, game);
        String json = new Gson().toJson(serverMessage);
        session.getRemote().sendString(json);

        serverMessage = new ServerMessage(NOTIFICATION, "");
        connections.broadcast(session, game.gameID(), serverMessage);
    }

    private void leave(Session session, String username, UserGameCommand command) throws IOException {
        System.out.printf("%s left.%n", username);
        String msg = String.format("%s left the game.", username);
        ServerMessage serverMessage = new ServerMessage(NOTIFICATION, msg);
        connections.broadcast(session, command.getGameID(), serverMessage);
        connections.remove(command.getGameID(), session);
    }

    private void makeMove(String authToken, Session session) {

    }
}
