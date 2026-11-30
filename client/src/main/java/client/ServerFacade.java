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

    public int logout() throws Exception {
        HttpResponse<String> response = prepareRequest("DELETE", "session",
            String.format("{\"authToken\":\"%s\"}", authToken));

        if (response.statusCode() < 300) {
            authToken = null;
        }

        return response.statusCode();
    }

    public int login(String username, String password) throws Exception {
        HttpResponse<String> response = prepareRequest("POST", "session",
            String.format("{\"username\":\"%s\"," +
                    "\"password\":\"%s\"}",
                    username, password));

        var responseData = new Gson().fromJson(response.body(), Map.class);

        if (response.statusCode() < 300) {
            authToken = responseData.get("authToken").toString();
        }

        return response.statusCode();
    }

    public int register(String username, String password, String email) throws Exception {
        HttpResponse<String> response = prepareRequest("POST", "user",
                String.format("{\"username\":\"%s\"," +
                        "\"password\":\"%s\"," +
                        "\"email\":\"%s\"}",
                        username, password, email));

       var responseData = new Gson().fromJson(response.body(), Map.class);

       if (response.statusCode() < 300) {
           authToken = responseData.get("authToken").toString();
       }

       return response.statusCode();
    }

    public static HttpResponse<String> prepareRequest (String method, String urlPath, String body) throws Exception {
        return sendRequest(url + urlPath, method, body);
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
