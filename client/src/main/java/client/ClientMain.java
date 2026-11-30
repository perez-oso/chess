package client;

import chess.*;
import ui.EscapeSequences;
import client.ServerFacade;

import java.net.http.HttpClient;
import java.util.Collection;
import java.util.Locale;
import java.util.Scanner;


public class ClientMain {
    public static ServerFacade facade;

    public static void main(String[] args) {
        System.out.println("♕ Welcome to 240 Chess Client. Type 'help' to get started. ♕");
        boolean isLoggedIn = false;
        facade = new ServerFacade();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println();
            System.out.print(isLoggedIn ? "[LOGGED_IN] >>> " : "[LOGGED_OUT] >>> ");

            if (!scanner.hasNextLine()) {break;}
            String line = scanner.nextLine();

            var clientArgs = line.split(" ");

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
                        return;
                    case "logout":
                        //facade.logout();
                        isLoggedIn = false;
                        continue;
                    case "help":
                        printHelp(isLoggedIn);
                        continue;
                }
            }

            System.err.println("Command not recognized. Type 'help' if needed.\n");
            System.err.flush();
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
    
    static void observeGame(String[] args) {
        
    }

    static void joinGame(String[] args) {
        
    }
    
    static void listGames() {
        
    }
    
    static void createGame(String[] args) {
        
    }

    static boolean register(String[] args) {
        if (args.length == 4) {
            try {
//                facade.register(args[1], args[2], args[3]);
                System.out.println("Logged in as " + args[1]);
                return true;
            } catch(Exception ex) {

            }
        }

        System.err.println("Usage: register <USERNAME> <PASSWORD> <EMAIL>\n");
        return false;
    }

    static boolean login(String[] args) {
        if (args.length == 3) {
            String response = facade.login(args[1], args[2]);
            System.out.println(response);
            return true;
        }

        System.err.println("Usage: login <USERNAME> <PASSWORD>\n" + args.length);
        return false;
    }
}
