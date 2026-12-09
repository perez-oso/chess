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
        try {
            UserGameCommand command = new Gson().fromJson(ctx.message(), UserGameCommand.class);
            int gameID = command.getGameID();
            GameData game = dataAccess.getGame(gameID);
            String username = getUsername(command.getAuthToken());
            Session session = ctx.session;

            switch (command.getCommandType()) {
                case CONNECT -> connect(session, username, game, command);
//                case MAKE_MOVE -> makeMove(command.getAuthToken(), ctx.session);
//                    case LEAVE -> leave(command.getAuthToken(), session);
//                case RESIGN
            }
        } catch (UnauthorizedException ex) {

        } catch (DataAccessException ex) {
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    String getUsername(String authToken) throws DataAccessException {
        return dataAccess.getAuth(authToken).username();
    }

    private void sendMessage(Session session, int gameID, String Msg) throws IOException {
        ServerMessage message = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION, Msg);
        session.getRemote().sendString(Msg);
    }

    private void connect(Session session, String username, GameData game, UserGameCommand command) throws IOException {
        System.out.printf("%s connected.%n", username);
        connections.add(command.getGameID(), session);

        
        String message = new Gson().toJson(new ServerMessage(ServerMessage.ServerMessageType.LOAD_GAME,
                game));
        session.getRemote().sendString(message);

//        connections.broadcast(null, command.getGameID(), message);
    }

//    private void leave(String authToken, Session session) throws IOException {
//        AuthData authData;
//        try {
//            authData = dataAccess.getAuth(authToken);
//        } catch (DataAccessException ex) {
//            throw new IOException(ex.getMessage());
//        }
//
//        if (authData == null) {return;}
//
//        String userName = authData.username();
//
//        var message = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION,
//                String.format("%s has left the game.", userName));
//        connections.broadcast(session, message);
//        connections.remove(session);
//    }

    private void makeMove(String authToken, Session session) {

    }
}
