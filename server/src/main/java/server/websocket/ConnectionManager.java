package server.websocket;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.Gson;
import org.eclipse.jetty.websocket.api.Session;
import websocket.commands.UserGameCommand;
import websocket.messages.ServerMessage;

public class ConnectionManager {
    public final ConcurrentHashMap<Integer, Collection<Session>> connections = new ConcurrentHashMap<>();

    public void add(int gameID, Session session) {
        connections.computeIfAbsent(gameID, k -> new ArrayList<>());
        connections.get(gameID).add(session);
    }

    public void remove(int gameID, Session session) {connections.get(gameID).remove(session);}
    public void remove(int gameID) {connections.remove(gameID);}

    public void broadcast(Session excludeSession, int gameID, ServerMessage serverMessage) throws IOException {
        String json = new Gson().toJson(serverMessage);

        for (Session c : connections.get(gameID)) {
            if (c.isOpen()) {
                if (!c.equals(excludeSession)) {
                    c.getRemote().sendString(json);
                }
            }
        }
    }


}
