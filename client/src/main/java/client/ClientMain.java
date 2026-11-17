package client;

import chess.*;

import java.util.Collection;
import java.util.Scanner;

public class ClientMain {
    public static void main(String[] args) {
        System.out.println("♕ Welcome to 240 Chess Client. Type 'help' to get started. ♕");
        boolean loggedIn = false;

        if (args.length == 0) {
            System.err.println("this-a make-a no sense-a");
            return;
        }

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print(loggedIn ? "[LOGGED_IN] >>> " : "[LOGGED_OUT] >>> ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine();
            if (line.equalsIgnoreCase("exit")) {
                break;
            }

            var arguments = line.split(" ");
            int len = arguments.length;

            if (!loggedIn) {
                if (arguments[0].equalsIgnoreCase("register")) {
                    if (len == 4) {
                        //facade.register(arguments[1], arguments[2], arguments[3]);
                    } else {
                        System.err.println("Usage:");
                    }
                }
            }
        }
    }

    static void preLogin(String[] args) {

    }

    static void postLogin(String[] args) {

    }
}
