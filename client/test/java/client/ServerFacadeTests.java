package client;

import org.junit.jupiter.api.*;
import server.Server;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;


public class ServerFacadeTests {

    private static Server server;

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;
    private ByteArrayOutputStream outContent;
    private ByteArrayOutputStream errContent;

    void prepareInput(String input) {
        String simulatedInput = input + System.lineSeparator();
        System.setIn(new ByteArrayInputStream((simulatedInput.getBytes(StandardCharsets.UTF_8))));
    }

    @BeforeAll
    public static void init() {
        server = new Server();
        var port = server.run(8080);
        System.out.println("Started test HTTP server on " + port);
    }

    void setStreams() {
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
    }

    @AfterAll
    static void stopServer() {
        server.stop();
    }

    void resetStreams(){
        System.setIn(originalIn);
        System.setOut(originalOut);
        System.setErr(originalErr);
    }


    @Test
    public void helpTest() {

        Assertions.assertTrue(true);
    }

}
