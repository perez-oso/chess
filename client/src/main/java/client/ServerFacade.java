package client;

import com.google.gson.Gson;
import model.AuthData;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

public class ServerFacade {
    private static final HttpClient client = HttpClient.newHttpClient();
    private String authToken = null;
    private static final String url = "http://localhost:8080/";

    public String login(String username, String password) {
        HttpResponse<String> response = prepareRequest("POST", "session",
            String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password));

        return response ==  null ? "null" : String.valueOf(response.statusCode());
    }

    public String register(String username, String password, String email) {
        HttpResponse<String> response = prepareRequest("POST", "user",
                String.format("{\"username\":\"%s\",\"password\":\"%s\",\"email\":\"%s\"}", username, password, email));

        return response ==  null ? "null" : String.valueOf(response.statusCode());
    }

    public void clear() {
        HttpResponse<String> response = prepareRequest("DELETE", "db", null);
    }

    public static HttpResponse<String> prepareRequest (String method, String urlPath, String body) {
        try {
            return sendRequest(url + urlPath, method, body);
        } catch (Exception ex) {
            System.err.println("An error occurred. Please try again or enter 'help'.\n");
            System.err.flush();
        }

        return null;
    }

    private static HttpResponse<String> sendRequest(String url, String method, String body)
            throws InterruptedException, IOException {
        var request = HttpRequest.newBuilder(URI.create(url))
                .method(method, requestBodyPublisher(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpRequest.BodyPublisher requestBodyPublisher(String body) throws IOException {
        if (body != null) {
            return HttpRequest.BodyPublishers.ofString(body);
        } else {
            return HttpRequest.BodyPublishers.noBody();
        }
    }
}

//platform nine and three quarters
//hola bb, ya qe contigo no sirve la labia
//        wlw mlm gayyyyyyyy
//portobello, is it a mushroom or a type of cheese
//COSTCOOOO
//        ENTER
//ENTER
//                ENTER
//OK, ENTER
