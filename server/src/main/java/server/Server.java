package server;

import chess.ChessGame;
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dataaccess.*;
import io.javalin.*;
import io.javalin.http.Context;
import model.GameData;
import org.jetbrains.annotations.NotNull;
import service.*;
import server.websocket.WebSocketHandler;

import java.util.Map;

public class Server {

    private final Javalin javalin;
    private final ChessService chessService;
    private final WebSocketHandler webSocketHandler;

    public Server() {
        this.chessService = new ChessService(new MySQLDataAccess());
        webSocketHandler = new WebSocketHandler();

        javalin = Javalin.create(config -> config.staticFiles.add("web"))
                .post("/user", this::registerUser)
                .post("/session", this::login)
                .delete("/db", this::clear)
                .delete("/session", this::logout)
                .get("/game", this::listGames)
                .post("/game", this::createGame)
                .put("/game", this::joinGame)
                .get("/game/{gameID}", this::getGame)
                .ws("/ws", ws -> {
                    ws.onConnect(webSocketHandler);
                    ws.onMessage(webSocketHandler);
                    ws.onClose(webSocketHandler);
                });

        // Register your endpoints and exception handlers here.

    }

    public int run(int desiredPort) {
        javalin.start(desiredPort);
        return javalin.port();
    }

    public void stop() {
        javalin.stop();
    }

    private void clear() {
        try {
            chessService.clear();
        } catch (DataAccessException ex) {}
    }

    private void getGame(Context ctx) {
        try {
            GetGameRequest getGameRequest;
            String authToken;

            try {
                getGameRequest = new GetGameRequest(Integer.parseInt(ctx.pathParam("gameID")));
                authToken = ctx.header("authorization");
            } catch (Exception ex) {
                ctx.result(new Gson().toJson(Map.of("message:", "Error: bad request")));
                ctx.status(400);
                return;
            }

            GameData gameData = chessService.getGame(authToken, getGameRequest);
            ctx.result(new Gson().toJson(gameData)).status(200);
        } catch (DataAccessException ex) {ctx.result(ex.toJson()).status(500);
        } catch (UnauthorizedException ex) {ctx.result(ex.toJson()).status(401);}
    }

    private void clear(Context ctx) {
        try {
            chessService.clear();
            ctx.result("").status(200);
        } catch (DataAccessException ex) {ctx.result(ex.toJson()).status(500);}
    }

    private void registerUser(Context ctx) {
        try {
            RegisterRequest registerRequest;

            try {
                registerRequest = new Gson().fromJson(ctx.body(), RegisterRequest.class);
            } catch (Exception ex) {
                ctx.result(new Gson().toJson(Map.of("message:", "Error: bad request")));
                ctx.status(400);
                return;
            }

            RegisterResult registerResult = chessService.registerUser(registerRequest);
            ctx.result(new Gson().toJson(registerResult));
            ctx.status(200);
        } catch (BadRequestException ex) {ctx.result(ex.toJson()).status(400);
        } catch (AlreadyTakenException ex) {ctx.result(ex.toJson()).status(403);
        } catch (DataAccessException ex) {ctx.result(ex.toJson()).status(500);}
//        System.out.println(registerRequest.toString());
    }

    private void login(Context ctx) {
        try {
            LoginRequest loginRequest;

            try {
                loginRequest = new Gson().fromJson(ctx.body(), LoginRequest.class);
            } catch (Exception ex) {
                ctx.result(new Gson().toJson(Map.of("message:", "Error: bad request")));
                ctx.status(400);
                return;
            }

            LoginResult loginResult = chessService.login(loginRequest);
            ctx.result(new Gson().toJson(loginResult)).status(200);
        } catch (BadRequestException ex) {ctx.result(ex.toJson()).status(400);
        } catch (DataAccessException ex){ctx.result(ex.toJson()).status(500);
        } catch (UnauthorizedException ex) {ctx.result(ex.toJson()).status(401);}
    }

    private void logout(Context ctx) {
        try {
            LogoutRequest logoutRequest;
            System.out.println("DEBUG: " + ctx.header("authorization"));

            try {
                logoutRequest = new LogoutRequest(ctx.header("authorization"));
            } catch (Exception ex) {
                ctx.result(new Gson().toJson(Map.of("message:", "Error: bad request")));
                ctx.status(400);
                return;
            }

            chessService.logout(logoutRequest);
            ctx.result("").status(200);
        } catch (DataAccessException ex) {ctx.result(ex.toJson()).status(500);
        } catch (UnauthorizedException ex) {ctx.result(ex.toJson()).status(401);}
    }

    private void listGames(Context ctx) {
        try {
            ListGamesRequest listGamesRequest;

            try {
                listGamesRequest = new ListGamesRequest(ctx.header("authorization"));
            } catch (Exception ex) {
                ctx.result(new Gson().toJson(Map.of("message:", "Error: bad request")));
                ctx.status(400);
                return;
            }

            ListGamesResult listGamesResult = chessService.listGames(listGamesRequest);
            ctx.result(new Gson().toJson(listGamesResult)).status(200);
        } catch (DataAccessException ex) {ctx.result(ex.toJson()).status(500);
        } catch (UnauthorizedException ex) {ctx.result(ex.toJson()).status(401);}
    }

    private void createGame(Context ctx) {
        try {
            CreateGameRequest createGameRequest;
            String authToken;

            try {
                authToken = ctx.header("authorization");
                createGameRequest = new Gson().fromJson(ctx.body(), CreateGameRequest.class);
            } catch (Exception ex) {
                ctx.result(new Gson().toJson(Map.of("message:", "Error: bad request")));
                ctx.status(400);
                return;
            }

            ctx.result(new Gson().toJson(chessService.createGame(authToken, createGameRequest)));
            ctx.status(200);
        } catch (DataAccessException ex) {ctx.result(ex.toJson()).status(500);
        } catch (UnauthorizedException ex) {ctx.result(ex.toJson()).status(401);
        } catch (BadRequestException ex) {ctx.result(ex.toJson()).status(400);}
    }

    private void joinGame(Context ctx) {
        try {
            JoinGameRequest joinGameRequest;
            String authToken;

            try {
                authToken = ctx.header("authorization");
                joinGameRequest = new Gson().fromJson(ctx.body(), JoinGameRequest.class);
            } catch (Exception ex) {
                ctx.result(new Gson().toJson(Map.of("message:", "Error: bad request")));
                ctx.status(400);
                return;
            }

            chessService.joinGame(authToken, joinGameRequest);

            ctx.result("");
            ctx.status(200);
        } catch (DataAccessException ex) {ctx.result(ex.toJson()).status(500);
        } catch (UnauthorizedException ex) {ctx.result(ex.toJson()).status(401);
        } catch (BadRequestException ex) {ctx.result(ex.toJson()).status(400);
        } catch (AlreadyTakenException ex) {ctx.result(ex.toJson()).status(403);}
    }
}