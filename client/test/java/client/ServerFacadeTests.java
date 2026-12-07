package client;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.shadow.com.univocity.parsers.common.Context;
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

    private static final InputStream originalIn = System.in;
    private static final PrintStream originalOut = System.out;
    private static final PrintStream originalErr = System.err;
    private static ByteArrayOutputStream outContent;
    private static ByteArrayOutputStream errContent;

    void prepareInput(String input) {
        String simulatedInput = input + System.lineSeparator();
        System.setIn(new ByteArrayInputStream((simulatedInput.getBytes(StandardCharsets.UTF_8))));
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
        prepareInput("quit");

        assertTimeoutPreemptively(Duration.ofSeconds(1), ()-> {
           ClientMain.main(null);
        });
        Assertions.assertTrue(true);
    }

    @Test
    public void Register() {
        prepareInput("register jolkien rolkien tolkien");

        ClientMain.main(null);
        System.setOut(originalOut);
//        System.out.println("DEBUG: " + outContent.toString(StandardCharsets.UTF_8) + "!!!");
//        System.out.println("DEBUG: " + errContent.toString(StandardCharsets.UTF_8) + "!!!");
        Assertions.assertTrue(outContent.toString(StandardCharsets.UTF_8).contains("Logged in"));
        Assertions.assertEquals("", errContent.toString(StandardCharsets.UTF_8));
    }

    @Test
    public void RegisterMissingArgs() {
        prepareInput("register jolkien");

        ClientMain.main(null);
        System.setOut(originalOut);

        Assertions.assertTrue(errContent.toString(StandardCharsets.UTF_8).contains("Usage"));
    }

}
