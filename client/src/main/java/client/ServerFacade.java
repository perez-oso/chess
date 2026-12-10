package client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import model.GameData;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

public class ServerFacade {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private String authToken = "";
    private static String url;

    public ServerFacade(String initUrl) {
        authToken = "";
        url = initUrl;
    }

    public String getAuthToken() {
        return authToken;
    }

    public int joinGame(int gameID, String playerColor) throws Exception {
        HttpResponse<String> response = prepareRequest("PUT", "/game",
                String.format("{\"playerColor\":\"%s\"," +
                                "\"gameID\":\"%s\"}",
                        playerColor, gameID));

        return response.statusCode();
    }

    public GameListResponse listGames() throws Exception {
        HttpResponse<String> response = prepareRequest("GET", "/game", null);

        Type responseDataType = new TypeToken<Map<String, Collection<GameData>>>(){}.getType();
        Map<String, Collection<GameData>> responseData = new Gson().fromJson(response.body(), responseDataType);

        return new GameListResponse(response.statusCode(), responseData.get("games"));
    }

    public int createGame(String gameName) throws Exception {
        HttpResponse<String> response = prepareRequest("POST", "/game",
                String.format("{\"gameName\":\"%s\"}", gameName));

        return response.statusCode();
    }

    public int logout() throws Exception {
        HttpResponse<String> response = prepareRequest("DELETE", "/session", null);

        if (response.statusCode() < 300) {
            authToken = "";
        }

        return response.statusCode();
    }

    public int login(String username, String password) throws Exception {
        HttpResponse<String> response = prepareRequest("POST", "/session",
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
        HttpResponse<String> response = prepareRequest("POST", "/user",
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

    public HttpResponse<String> prepareRequest (String method, String urlPath, String body) throws Exception {
        return sendRequest(url + urlPath, method, body);
    }

    private HttpResponse<String> sendRequest(String url, String method, String body)
            throws InterruptedException, IOException {
        var request = HttpRequest.newBuilder(URI.create(url))
                .header("authorization", this.authToken)
                .method(method, requestBodyPublisher(body))
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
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
