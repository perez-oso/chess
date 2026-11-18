package client;

import chess.*;
import ui.EscapeSequences;

import java.util.Collection;
import java.util.Locale;
import java.util.Scanner;

public class ClientMain {
    public static void main(String[] args) {
        System.out.println("♕ Welcome to 240 Chess Client. Type 'help' to get started. ♕");
        boolean isLoggedIn = false;

//        if (args.length == 0) {
//            System.err.println("this-a make-a no sense-a");
//            return;
//        }

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print(isLoggedIn ? "[LOGGED_IN] >>> " : "[LOGGED_OUT] >>> ");

            if (!scanner.hasNextLine()) {break;}
            String line = scanner.nextLine();
            if (line.equalsIgnoreCase("exit")) {break;}

            var arguments = line.split(" ");
            int len = arguments.length;

            if (!isLoggedIn) {
                switch (arguments[0].toLowerCase()) {
                    case "register":
                        register(arguments);
                        continue;
                    case "quit":
                        return;
                    case "login":
                        login(args);
                        continue;
                    case "help":
                        printHelp(isLoggedIn);
                }
            } else {
                switch (arguments[0].toLowerCase()) {
                    case "create":
                        createGame(arguments);
                        continue;
                    case "list":
                        listGames();
                        continue;
                    case "join":
                        joinGame(arguments);
                        continue;
                    case "observe":
                        observeGame(arguments);
                        continue;
                    case "logout":
                        //facade.logout();
                        continue;
                    case "help":
                        printHelp(isLoggedIn);
                }
            }
        }
    }
    
    static void printHelp(boolean isLoggedIn) {
        if (!isLoggedIn) {
            System.out.println(
                EscapeSequences.SET_TEXT_COLOR_GREEN + "register <USERNAME> <PASSWORD> <EMAIL>" +
                EscapeSequences.RESET_TEXT_COLOR + " - to create an account\n" +
                EscapeSequences.SET_TEXT_COLOR_GREEN + "login <USERNAME> <PASSWORD>" +
                EscapeSequences.RESET_TEXT_COLOR + " - to play chess\n");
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
                EscapeSequences.RESET_TEXT_COLOR + " - when you are done\n");
        }

        System.out.println(
            EscapeSequences.SET_TEXT_COLOR_GREEN + "quit" +
            EscapeSequences.RESET_TEXT_COLOR + " - playing chess\n" +
            EscapeSequences.SET_TEXT_COLOR_GREEN + "help" +
            EscapeSequences.RESET_TEXT_COLOR + " - helpwith possible commands\n");
    }
    
    static void observeGame(String[] args) {
        
    }

    static void joinGame(String[] args) {
        
    }
    
    static void listGames() {
        
    }
    
    static void createGame(String[] args) {
        
    }

    static void login(String[] args) {
        if (args.length == 3) {
            //facade.login(arguments[1], arguments[2]);
        } else {
            System.err.println("Usage: register <USERNAME> <PASSWORD> <EMAIL>\n");
        }
    }

    static void register(String[] args) {
        if (args.length == 4) {
            //facade.register(arguments[1], arguments[2], arguments[3]);
        } else {
            System.err.println("Usage: login <USERNAME> <PASSWORD>\n");
        }
    }
}
