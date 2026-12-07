package client;

import org.junit.Assert;
import org.junit.jupiter.api.*;
import server.Server;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.lang.reflect.Method;
import java.time.Duration;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;


public class ServerFacadeTests {

    private static Server server;

    private static final InputStream ORIGINAL_IN = System.in;
    private static final PrintStream ORIGINAL_OUT = System.out;
    private static final PrintStream ORIGINAL_ERR = System.err;
    private static ByteArrayOutputStream outContent;
    private static ByteArrayOutputStream errContent;
    private static int port = 8080;

    void simulateInput(String...input) {
        String simulatedInput = "";
        outContent.reset();
        errContent.reset();
        for (String entry : input) {
            simulatedInput = simulatedInput + entry + System.lineSeparator();
        }
        System.setIn(new ByteArrayInputStream((simulatedInput.getBytes(StandardCharsets.UTF_8))));
        ClientMain.main(new String[]{String.valueOf(port)});
    }

    @BeforeAll
    public static void init() {
        server = new Server();
        port = server.run(0);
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
        System.setIn(ORIGINAL_IN);
        System.setOut(ORIGINAL_OUT);
        System.setErr(ORIGINAL_ERR);

        server.stop();
    }

    @Test
    public void quitTest() {
        String simulatedInput = "quit" + System.lineSeparator();
        System.setIn(new ByteArrayInputStream((simulatedInput.getBytes(StandardCharsets.UTF_8))));

        assertTimeoutPreemptively(Duration.ofSeconds(1), ()-> {
           ClientMain.main(new String[]{String.valueOf(port)});
        });
        Assertions.assertTrue(true);
    }

    @Test
    public void register() {
        simulateInput("register jolkien rolkien tolkien");
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("Logged in"));
    }

    @Test
    public void registerMissingArgs() {
        simulateInput("register jolkien");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

    @Test
    public void cantRegisterDuplicate() {
        simulateInput("register jolkien rolkien tolkien");
        simulateInput("register jolkien rolkien tolkien");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("already taken"));
    }

    @Test
    public void login() {
        simulateInput("register jolkien rolkien tolkien");
        simulateInput("login jolkien rolkien");

        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("Logged in"));
    }

    @Test
    public void cantLoginMissingArgs() {
        simulateInput("register jolkien rolkien tolkien");
        simulateInput("login jolkien");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

    @Test
    public void cantLoginNotRegistered() {
        simulateInput("login jolkien rolkien");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Incorrect"));
    }

    @Test
    public void cantLoginBadPassword() {
        simulateInput("register jolkien rolkien tolkien");
        simulateInput("login jolkien tolkien");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Incorrect"));
    }

    @Test
    public void helpChangesAfterLogin() {
        simulateInput("help");
         Assert.assertFalse(outContent.toString(StandardCharsets.UTF_8).contains("logout"));
        simulateInput("register jolkien rolkien tolkien","help");
         Assert.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("logout"));
    }

    @Test
    public void logout() {
        simulateInput("register jolkien rolkien tolkien", "logout");

        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("Logged out"));
    }

    @Test
    public void createGame() {
        String gameName = "game1";
        simulateInput("register jolkien rolkien tolkien", "create " + gameName);
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("created successfully"));
        simulateInput("login jolkien rolkien","list");
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains(gameName));
    }

    @Test
    public void cantCreateGameMissingArgs() {
        simulateInput("register jolkien rolkien tolkien", "create");

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

    @Test
    public void listGames() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien", "create " + gameNames[0], "create " + gameNames[1], "create " + gameNames[2]);
        simulateInput("login jolkien rolkien","list");

        for (String gameName : gameNames) {
            Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains(gameName));
        }
    }

    @Test
    public void joinGame() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0],
                "join 1 BLACK");
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("successfully"));
        simulateInput("login jolkien rolkien","list");
        Assertions.assertFalse(outContent.toString(StandardCharsets.UTF_8).contains("____ (black)"));

    }

    @Test
    public void cantJoinGameMissingArgs() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0],
                "join 1");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

    @Test
    public void cantJoinGameColorTaken() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0], "list",
                "join 1 BLACK", "join 1 BLACK");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("already taken"));
    }

    @Test
    public void cantJoinGameDoesntExist() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0], "list",
                "join 2 BLACK");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("try again"));
    }

    @Test
    public void observeGame() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0], "list",
                "observe 1");
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("(white) vs. ____"));
    }

    @Test
    public void cantObserveGameDoesntExist() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0], "list",
                "observe 2");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("from the following"));
    }

    @Test
    public void cantObserveGameMissingArgs() {
        String[] gameNames = {"game1", "game2", "game3"};
        simulateInput("register jolkien rolkien tolkien",
                "create " + gameNames[0], "list",
                "observe");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

    @Test
    public void unknownCommand() {
        simulateInput("check");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("not recognized"));
        simulateInput("register jolkien rolkien tolkien","check");
        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("not recognized"));

    }








}
