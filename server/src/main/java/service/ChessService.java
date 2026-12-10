package service;

import chess.ChessGame;
import dataaccess.*;
import model.AuthData;
import model.GameData;
import model.UserData;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Objects;
import java.util.UUID;

public class ChessService {
    DataAccess dataAccess;

    public ChessService(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public static String generateToken() {
        return UUID.randomUUID().toString();
    }

    public GameData getGame(String authToken, GetGameRequest gameRequest) throws BadRequestException, DataAccessException {
        GameData gameData;
        AuthData authData;

        try {
            authData = this.dataAccess.getAuth(authToken);
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        if (authData == null) {
            throw new UnauthorizedException("Error: unauthorized");
        } else {
            this.dataAccess.deleteAuth(authToken);
        }

        try {
            gameData = dataAccess.getGame(gameRequest.gameID());
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        if (gameData == null) {
            throw new BadRequestException("Error: game ID is invalid.");
        }

        return gameData;
    }


    public RegisterResult registerUser(RegisterRequest registerRequest) throws AlreadyTakenException, DataAccessException, BadRequestException {
            UserData userData;

            try {
                userData = dataAccess.getUser(registerRequest.username());
            } catch (Exception ex) {
                throw new DataAccessException("Error: " + ex.getMessage());
            }

            if (userData != null) {
                throw new AlreadyTakenException("Error: username already taken.");
            }

            if (registerRequest.password() == null) {
                throw new BadRequestException("Error: bad request");
            }

            AuthData authData;
            String hash = BCrypt.hashpw(registerRequest.password(), BCrypt.gensalt());

            try {
                authData = new AuthData(generateToken(), registerRequest.username());
                dataAccess.createUser(new UserData(registerRequest.username(), hash, registerRequest.email()));
                dataAccess.createAuth(authData);
            } catch (Exception ex) {
                throw new DataAccessException("Error: " + ex.getMessage());
            }

            return new RegisterResult(registerRequest.username(), authData.authToken());
    }

    public void clear() throws DataAccessException {
        try {
            dataAccess.clear();
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }
    }

    public LoginResult login(LoginRequest loginRequest) throws DataAccessException, BadRequestException, UnauthorizedException {
        UserData userData;

        if (loginRequest.password() == null || loginRequest.username() == null) {
            throw new BadRequestException("Error: bad request");
        }

        try {
            userData = dataAccess.getUser(loginRequest.username());
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        if (userData == null || !BCrypt.checkpw(loginRequest.password(), userData.password())) {
            throw new UnauthorizedException("Error: unauthorized");
        }

       AuthData authData;

        try {
            authData = new AuthData(generateToken(), userData.username());
            dataAccess.createAuth(authData);
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        return new LoginResult(userData.username(), authData.authToken());
    }

    public void logout(LogoutRequest logoutRequest) throws DataAccessException, UnauthorizedException {
        AuthData authData;

        try {
            authData = this.dataAccess.getAuth(logoutRequest.authToken());
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        if (authData == null) {
            throw new UnauthorizedException("Error: unauthorized");
        } else {
            this.dataAccess.deleteAuth(logoutRequest.authToken());
        }
    }

    public ListGamesResult listGames(ListGamesRequest listGamesRequest) throws DataAccessException, UnauthorizedException {
        ListGamesResult listGamesResult;
        AuthData authData;

        try {
            authData = dataAccess.getAuth(listGamesRequest.authToken());
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        if (authData == null) {
            throw new UnauthorizedException("Error: unauthorized");
        }

        try {
            listGamesResult = new ListGamesResult(dataAccess.getGamesList());
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        return listGamesResult;
    }

    public CreateGameResult createGame(String authToken, CreateGameRequest createGameRequest)
            throws DataAccessException, UnauthorizedException, BadRequestException {
        AuthData authData;
        CreateGameResult createGameResult;

        try {
            authData = dataAccess.getAuth(authToken);
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        if (authData == null) {
            throw new UnauthorizedException("Error: unauthorized");
        }

        if (createGameRequest.gameName() == null) {
            throw new BadRequestException("Error: bad request");
        }

        try {
            createGameResult = new CreateGameResult(dataAccess.createGame(createGameRequest.gameName()));
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        return createGameResult;
    }

    public void joinGame(String authToken, JoinGameRequest joinGameRequest)
            throws DataAccessException, UnauthorizedException, BadRequestException, AlreadyTakenException {
        AuthData authData;
        GameData gameData;

        try {
            authData = dataAccess.getAuth(authToken);
            gameData = dataAccess.getGame(joinGameRequest.gameID());
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        if (authData == null) {
            throw new UnauthorizedException("Error: unauthorized");
        }

        if (gameData == null) {
            throw new BadRequestException("Error: bad request");
        }

        if (joinGameRequest.playerColor() != ChessGame.TeamColor.BLACK && joinGameRequest.playerColor() != ChessGame.TeamColor.WHITE) {
            throw new BadRequestException("Error: bad request");
        }

        UserData userData = dataAccess.getUser(authData.username());

        try {
            if (joinGameRequest.playerColor() == ChessGame.TeamColor.BLACK) {
                if (gameData.blackUsername() == null) {
                    dataAccess.setBlackPlayer(joinGameRequest.gameID(), userData.username());
                    return;
                } else if (gameData.blackUsername().equals(userData.username())) {
                    return;
                }
            } else {
               if (gameData.whiteUsername() == null) {
                   dataAccess.setWhitePlayer(joinGameRequest.gameID(), userData.username());
                   return;
               } else if (gameData.whiteUsername().equals(userData.username())) {
                   return;
                }
            }
        } catch (Exception ex) {
            throw new DataAccessException("Error: " + ex.getMessage());
        }

        throw new AlreadyTakenException("Error: " + joinGameRequest.playerColor() + " player already taken");
    }
}