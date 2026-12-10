package client;

import chess.ChessBoard;
import chess.ChessGame;
import chess.ChessPiece;
import chess.ChessPosition;
import model.GameData;
import ui.EscapeSequences;
import websocket.ClientNotificationHandler;
import websocket.NotificationHandler;
import websocket.WebSocketFacade;

import java.util.*;
import java.util.regex.Pattern;

import static chess.ChessPiece.PieceType.*;
import static client.GamePlayType.PLAYING;


public class ClientMain {
    public static ServerFacade facade;
    public static WebSocketFacade ws;
    public static List<GameData> cachedGames = new ArrayList<>();
    public static String url = "http://localhost:";
    public static int port;

    public static void main(String[] args) {
        System.out.println("♕ Welcome to 240 Chess Client. Type 'help' to get started. ♕");
        boolean isLoggedIn = false;
        port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        url = url + port;
        facade = new ServerFacade(url);

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println();
            System.out.print(isLoggedIn ? "[LOGGED_IN] >>> " : "[LOGGED_OUT] >>> ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String line = scanner.nextLine();
            System.out.flush();

            var clientArgs = line.split(" ");

            try {
                if (!isLoggedIn) {
                    switch (clientArgs[0].toLowerCase()) {
                        case "register":
                            isLoggedIn = register(clientArgs);
                            continue;
                        case "quit":
                            return;
                        case "login":
                            isLoggedIn = login(clientArgs);
                            continue;
                        case "help":
                            printHelp(isLoggedIn);
                        case "":
                            continue;
                    }
                } else {
                    switch (clientArgs[0].toLowerCase()) {
                        case "create":
                            createGame(clientArgs);
                            continue;
                        case "list":
                            listGames();
                            continue;
                        case "join":
                            joinGame(clientArgs);
                            continue;
                        case "observe":
                            observeGame(clientArgs);
                            continue;
                        case "quit":
                            logout();
                            return;
                        case "logout":
                            logout();
                            isLoggedIn = false;
                            continue;
                        case "login":
                        case "register":
                        case "help":
                            printHelp(isLoggedIn);
                        case "":
                            continue;
                    }
                }

                System.err.println("Command not recognized. Type 'help' if needed.\n");
                System.err.flush();
            } catch (Exception ex) {
                System.err.println("An error ocurred. Please try again or enter 'help'.\n" + ex.getMessage());
                System.err.flush();
            }
        }
    }
    
    static void printHelp(boolean isLoggedIn) {
        System.out.println();

        if (!isLoggedIn) {
            System.out.println(
                EscapeSequences.SET_TEXT_COLOR_GREEN + "register <USERNAME> <PASSWORD> <EMAIL>" +
                EscapeSequences.RESET_TEXT_COLOR + " - to create an account\n" +
                EscapeSequences.SET_TEXT_COLOR_GREEN + "login <USERNAME> <PASSWORD>" +
                EscapeSequences.RESET_TEXT_COLOR + " - to play chess");
        } else {
            System.out.println(
                EscapeSequences.SET_TEXT_COLOR_GREEN + "create <NAME>" +
                EscapeSequences.RESET_TEXT_COLOR + " - a game\n" +
                EscapeSequences.SET_TEXT_COLOR_GREEN + "list" +
                EscapeSequences.RESET_TEXT_COLOR + " - games\n" +
                EscapeSequences.SET_TEXT_COLOR_GREEN + "join <ID> <WHITE|BLACK>" +
                EscapeSequences.RESET_TEXT_COLOR + " - a game\n" +
                EscapeSequences.SET_TEXT_COLOR_GREEN + "observe <ID>" +
                EscapeSequences.RESET_TEXT_COLOR + " - a game\n" +
                EscapeSequences.SET_TEXT_COLOR_GREEN + "logout" +
                EscapeSequences.RESET_TEXT_COLOR + " - when you are done");
        }

        System.out.println(
            EscapeSequences.SET_TEXT_COLOR_GREEN + "quit" +
            EscapeSequences.RESET_TEXT_COLOR + " - playing chess\n" +
            EscapeSequences.SET_TEXT_COLOR_GREEN + "help" +
            EscapeSequences.RESET_TEXT_COLOR + " - help with possible commands");
    }
    
    static void observeGame(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("Usage: observe <ID>\n");
            System.err.flush();
        } else {
            int i = Integer.parseInt(args[1]);
            if (i < 0 || i >= cachedGames.size()) {
                System.err.println("Please choose from the following games: ");
                listGames();
                System.err.flush();
                return;
            }

            gameUI(i, GamePlayType.OBSERVING, ChessGame.TeamColor.WHITE);
        }
    }

    static String gameDataToString(GameData game) {
        return EscapeSequences.SET_TEXT_COLOR_GREEN + game.gameName() + ": " +
                (game.whiteUsername() == null ? "____" : game.whiteUsername()) + " (white) vs. " +
                (game.blackUsername() == null ? "____" : game.blackUsername()) + " (black)" +
                EscapeSequences.RESET_TEXT_COLOR;
    }

    static void joinGame(String[] args) throws Exception {
        if (args.length != 3
                || (!args[2].equalsIgnoreCase("BLACK") && !args[2].equalsIgnoreCase("WHITE"))) {
            System.err.println("Usage: join <ID> <WHITE|BLACK>\n");
            System.err.flush();
        } else {
            int responseCode = facade.joinGame(cachedGames.get(Integer.parseInt(args[1])).gameID(), args[2].toUpperCase());

            if (responseCode < 300) {
                gameUI(Integer.parseInt(args[1]), PLAYING,
                        args[2].equalsIgnoreCase("WHITE") ? ChessGame.TeamColor.WHITE : ChessGame.TeamColor.BLACK);
            } else {
                String error = switch (responseCode) {
                    case 400 -> "Please try again. Make sure to use the game number and either BLACK or WHITE for the team color.";
                    case 401 -> "User is not logged in.";
                    case 403 -> args[2].toLowerCase() + " player is already taken.";
                    case 500 -> "A server error occurred. Please try again.";
                    default -> "An unknown error occurred. Please try again.";
                };

                listGames();
                System.err.println(error);
                System.err.flush();
            }
        }
    }

    static void updateCachedGames() throws Exception {
        GameListResponse response = facade.listGames();

        if (response.responseCode() < 300) {
            var games = response.games();
            cachedGames.clear();
            cachedGames.add(null);
            cachedGames.addAll(games);
        }
    }

    static void listGames() throws Exception {
        GameListResponse response = facade.listGames();

        if (response.responseCode() < 300) {
            System.out.println(EscapeSequences.SET_TEXT_COLOR_GREEN + EscapeSequences.SET_TEXT_UNDERLINE +
                    "\nActive Games:" + EscapeSequences.RESET_TEXT_UNDERLINE);
            var games = response.games();
            cachedGames.clear();
            cachedGames.add(null);
            int gameNumber = 0;

            for (var game : games) {
                cachedGames.add(game);

                System.out.println(EscapeSequences.SET_TEXT_COLOR_WHITE +
                        ++gameNumber + "." + EscapeSequences.SET_TEXT_COLOR_GREEN + " " +
                        gameDataToString(game));
            }

            System.out.print(EscapeSequences.RESET_TEXT_COLOR);
            System.out.flush();
        } else {
            String error = switch (response.responseCode()) {
                case 400 -> "Please try again.";
                case 401 -> "User is not logged in.";
                case 500 -> "A server error occurred. Please try again.";
                default -> "An unknown error occurred. Please try again.";
            };

            System.err.println(error);
            System.err.flush();
        }
    }
    
    static void createGame(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("Usage: create <NAME>\n");
            System.err.flush();
        } else {
            int responseCode = facade.createGame(args[1]);

            if (responseCode < 300) {
                System.out.println(EscapeSequences.SET_TEXT_COLOR_GREEN +
                        "\nGame \"" + args[1] + "\" created successfully." +
                        EscapeSequences.RESET_TEXT_COLOR);
                listGames();
                System.out.flush();
            } else {
                String error = switch (responseCode) {
                    case 400 -> "Please try again.";
                    case 401 -> "User is not logged in.";
                    case 500 -> "A server error occurred. Please try again.";
                    default -> "An unknown error occurred. Please try again.";
                };

                System.err.println(error);
                System.err.flush();
            }
        }
    }

    static void logout() throws Exception {
        int responseCode = facade.logout();

        if (responseCode < 300) {
            System.out.println(EscapeSequences.SET_TEXT_COLOR_GREEN + "\nLogged out." + EscapeSequences.RESET_TEXT_COLOR);
            System.out.flush();
        } else {
            String error = switch (responseCode) {
                case 401 -> "User is not logged in.";
                case 500 -> "A server error occurred. Please try again.";
                default -> "An unknown error occurred. Please try again.";
            };

            System.err.println(error);
            System.err.flush();
        }
    }

    static boolean register(String[] args) throws Exception {
        boolean isLoggedIn = false;

        if (args.length != 4) {
            System.err.println("Usage: register <USERNAME> <PASSWORD> <EMAIL>\n");
            System.err.flush();
        } else {
            int responseCode = facade.register(args[1], args[2], args[3]);

            if (responseCode < 300) {
                System.out.println(EscapeSequences.SET_TEXT_COLOR_GREEN + "\nLogged in as " + args[1] + "." + EscapeSequences.RESET_TEXT_COLOR);
                listGames();
                System.out.flush();
                isLoggedIn = true;
            } else {
                String error = switch (responseCode) {
                    case 400 -> "Invalid username, email, or password.";
                    case 403 -> "Username already taken. Please choose another.";
                    case 500 -> "A server error occurred. Please try again.";
                    default -> "An unknown error occurred. Please try again.";
                };

                System.err.println(error);
                System.err.flush();
            }
        }

        return isLoggedIn;
    }

    static boolean login(String[] args) throws Exception {
        boolean isLoggedIn = false;

        if (args.length != 3) {
            System.err.println("Usage: login <USERNAME> <PASSWORD>\n");
            System.err.flush();
        } else {
            int responseCode = facade.login(args[1], args[2]);

            if (responseCode < 300) {
                System.out.println(EscapeSequences.SET_TEXT_COLOR_GREEN + "\nLogged in as \"" + args[1] + "\"." + EscapeSequences.RESET_TEXT_COLOR);
                listGames();
                System.out.flush();
                isLoggedIn = true;
            } else {
                String error = switch (responseCode) {
                    case 400 -> "Please double-check your username and password and try again.";
                    case 401 -> "Incorrect username or password.";
                    case 500 -> "A server error occurred. Please try again.";
                    default -> "An unknown error occurred. Please try again.";
                };

                System.err.println(error);
                System.err.flush();
            }
        }

        return isLoggedIn;
    }

    static void gameUI(int gameNumber, GamePlayType playingAs, ChessGame.TeamColor teamColor) throws Exception {
        GameData gameData = cachedGames.get(gameNumber);
        int gameID = gameData.gameID();
        ws = new WebSocketFacade(url, new ClientNotificationHandler());
        ws.connectToGame(facade.getAuthToken(), gameID);

        Scanner scanner = new Scanner(System.in);
        String output = null;

        while (true) {
            gameData = ws.getGameData();
            System.out.println();
            System.out.print(playingAs == PLAYING ?
                    "[" + teamColor + "] >>> " :
                    "[OBSERVER] >>> ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String line = scanner.nextLine();
            System.out.flush();

            var clientArgs = line.split(" ");
            Pattern CHESS_MOVE_PROMOTE = Pattern.compile("^([a-zA-Z][1-8]){2}[kqnb]$");
            Pattern CHESS_MOVE = Pattern.compile("^([a-zA-Z][1-8]){2}$");
            Pattern CHESS_POSITION = Pattern.compile("^[a-zA-Z][1-8]$");

            String command = line;

            switch (command) {
                case "help":
                    output =
                            EscapeSequences.SET_TEXT_COLOR_GREEN + "help" +
                                    EscapeSequences.RESET_TEXT_COLOR + " - list help\n" +
                                    EscapeSequences.SET_TEXT_COLOR_GREEN + "redraw" +
                                    EscapeSequences.RESET_TEXT_COLOR + " - chess board\n" +
                                    EscapeSequences.SET_TEXT_COLOR_GREEN + "leave" +
                                    EscapeSequences.RESET_TEXT_COLOR + " - game (without resigning)\n" +
                                    EscapeSequences.SET_TEXT_COLOR_GREEN + "<CHESS_MOVE>" +
                                    EscapeSequences.RESET_TEXT_COLOR + " - make move (example: e2f7)\n" +
//                                    EscapeSequences.SET_TEXT_COLOR_GREEN + "<CHESS_MOVE> <k|q|n|b>" +
//                                    EscapeSequences.RESET_TEXT_COLOR + " - make move and promote to (k)ing (q)ueen k(n)ight or (b)ishop\n" +
                                    EscapeSequences.SET_TEXT_COLOR_GREEN + "resign" +
                                    EscapeSequences.RESET_TEXT_COLOR + " - from the game\n" +
                                    EscapeSequences.SET_TEXT_COLOR_GREEN + "<CHESS_POSITION>" +
                                    EscapeSequences.RESET_TEXT_COLOR + " - show legal moves from position (example: h3)";
                    break;
                case "redraw":
                    output = gameData.game().getBoard().toString(teamColor);
                    break;
                case "leave":
                    ws.leaveGame(facade.getAuthToken(), gameID);
                    return;
                case String s when CHESS_MOVE.matcher(s).matches():
//                    ws.makeMove(new ChessMove(command));
                    break;
//                case String s when CHESS_MOVE_PROMOTE.matcher(s).matches():
//                    String[] commands = command.split(" ");
//                    ChessPiece.PieceType p =
//                            switch(commands[1]) : {
//                                case "k" -> KING;
//                                case "q" -> QUEEN;
//                                case "n" -> KNIGHT;
//                                case "b" -> BISHOP;
//                            }
//                    ws.makeMove(new ChessMove(commands[0], commands[1]);
//
                case "resign":
//                    ws.resign();
                    break;
                case String s when CHESS_POSITION.matcher(s).matches():
                    ChessBoard board = gameData.game().getBoard();
                    ChessPosition p = ChessPosition.stringToPosition(command);
                    output = board.toString(teamColor, p);
                    break;
                case "":
                    continue;
                default:
                    System.err.println("Command not recognized. Type 'help' if needed.\n");
                    continue;
            }

            System.out.println("\n" + output);
        }


    }

}
