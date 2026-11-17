package client;

import chess.*;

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

        }
    }
}
