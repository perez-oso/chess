package client;

import com.google.gson.Gson;
import model.AuthData;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class Curl {
    private static final HttpClient client = HttpClient.newHttpClient();
    private String authToken;


    public static void main(String[] args) throws Exception {
//        if (args.length >= 2) {
            String method;// = args[0];
            String url;// = args[1];
            String body;// = args.length == 3 ? args[2] : null;

            method = "POST";
//            url = "https://posttestserver.dev/p/53kdv24m4ijgc2se/";
            url = "http://localhost:8080/user";
            body = "{\"username\":\"a\", \"password\":\"ass\", \"email\":\"memeail\"}";

            HttpResponse<String> response = sendRequest(url, method, body);
            System.out.printf("= Request =========\n[%s] %s\n\n%s\n\n", method, url, body);
            receiveResponse(response);
//        } else {
//            System.out.println("ClientCurlExample <method> <url> [<body>]");
//        }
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

    private static void receiveResponse(HttpResponse<String> response) {
        var statusCode = response.statusCode();

        var responseBody = new Gson().fromJson(response.body(), Map.class);
        System.out.printf("= Response =========\n[%d]\n\n%s\n\n", statusCode, responseBody);
    }
}