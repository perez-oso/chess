package client;

import org.junit.Assert;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.shadow.com.univocity.parsers.common.Context;
import server.Server;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.lang.reflect.Method;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import ui.EscapeSequences;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;


public class ServerFacadeTests {

    private static Server server;

    private static final InputStream originalIn = System.in;
    private static final PrintStream originalOut = System.out;
    private static final PrintStream originalErr = System.err;
    private static ByteArrayOutputStream outContent;
    private static ByteArrayOutputStream errContent;

    void simulateInput(String...input) {
        String simulatedInput = "";
        outContent.reset();
        errContent.reset();
        for (String entry : input) {
            simulatedInput = simulatedInput + entry + System.lineSeparator();
        }
        System.setIn(new ByteArrayInputStream((simulatedInput.getBytes(StandardCharsets.UTF_8))));
        ClientMain.main(null);
    }

    @BeforeAll
    public static void init() {
        server = new Server();
        var port = server.run(8080);
        System.out.println("Started test HTTP server on " + port);
        outContent = new ByteArrayOutputStream();
        errContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
    }

    @BeforeEach
    void clearServer() {
        try {
            Method clear = Server.class.getDeclaredMethod("clear");
            clear.setAccessible(true);
            clear.invoke(server);
        } catch (Exception ex) {}
    }

    @AfterAll
    static void stopServer() {
        System.setIn(originalIn);
        System.setOut(originalOut);
        System.setErr(originalErr);

        server.stop();
    }

    @Test
    public void quitTest() {
        String simulatedInput = "quit" + System.lineSeparator();
        System.setIn(new ByteArrayInputStream((simulatedInput.getBytes(StandardCharsets.UTF_8))));

        assertTimeoutPreemptively(Duration.ofSeconds(1), ()-> {
           ClientMain.main(null);
        });
        Assertions.assertTrue(true);
    }

    @Test
    public void Register() {
        simulateInput("register jolkien rolkien tolkien");
//        System.setOut(originalOut);
//        System.out.println("DEBUG: " + outContent.toString(StandardCharsets.UTF_8) + "!!!");
//        System.out.println("DEBUG: " + errContent.toString(StandardCharsets.UTF_8) + "!!!");
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("Logged in"));
    }

    @Test
    public void RegisterMissingArgs() {
        simulateInput("register jolkien");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

    @Test
    public void CantRegisterDuplicate() {
        simulateInput("register jolkien rolkien tolkien");
        simulateInput("register jolkien rolkien tolkien");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("already taken"));
    }

    @Test
    public void Login() {
        simulateInput("register jolkien rolkien tolkien");
        simulateInput("login jolkien rolkien");

        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("Logged in"));
    }

    @Test
    public void CantLoginMissingArgs() {
        simulateInput("register jolkien rolkien tolkien");
        simulateInput("login jolkien");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

    @Test
    public void CantLoginNotRegistered() {
        simulateInput("login jolkien rolkien");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Incorrect"));
    }

    @Test
    public void CantLoginBadPassword() {
        simulateInput("register jolkien rolkien tolkien");
        simulateInput("login jolkien tolkien");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Incorrect"));
    }

    @Test
    public void HelpChangesAfterLogin() {
        simulateInput("help");
         Assert.assertFalse(outContent.toString(StandardCharsets.UTF_8).contains("logout"));
        simulateInput("register jolkien rolkien tolkien","help");
         Assert.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("logout"));
    }

    @Test
    public void Logout() {
        simulateInput("register jolkien rolkien tolkien", "logout");

        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("Logged out"));
    }

    @Test
    public void CreateGame() {
        String gameName = "game1";
        simulateInput("register jolkien rolkien tolkien", "create " + gameName);
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("created successfully"));
        simulateInput("login jolkien rolkien","list");
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains(gameName));
    }

    @Test
    public void CantCreateGameMissingArgs() {
        simulateInput("register jolkien rolkien tolkien", "create");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

    @Test
    public void ListGames() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien", "create " + gameNames[0], "create " + gameNames[1], "create " + gameNames[2]);
        simulateInput("login jolkien rolkien","list");

        for (String gameName : gameNames) {
            Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains(gameName));
        }
    }

    @Test
    public void JoinGame() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0],
                "join 1 BLACK");
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("successfully"));
        simulateInput("login jolkien rolkien","list");
        Assertions.assertFalse(outContent.toString(StandardCharsets.UTF_8).contains("____ (black)"));

    }

    @Test
    public void CantJoinGameMissingArgs() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0],
                "join 1");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

    @Test
    public void CantJoinGameColorTaken() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0], "list",
                "join 1 BLACK", "join 1 BLACK");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("already taken"));
    }

    @Test
    public void CantJoinGameDoesntExist() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0], "list",
                "join 2 BLACK");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("try again"));
    }

    @Test
    public void ObserveGame() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0], "list",
                "observe 1");
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("(white) vs. ____"));
    }

    @Test
    public void CantObserveGameDoesntExist() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0], "list",
                "observe 2");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("from the following"));
    }

    @Test
    public void CantObserveGameMissingArgs() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0], "list",
                "observe");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

    @Test
    public void UnknownCommand() {
        simulateInput("check");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("not recognized"));
        simulateInput("register jolkien rolkien tolkien","check");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("not recognized"));

    }








}
