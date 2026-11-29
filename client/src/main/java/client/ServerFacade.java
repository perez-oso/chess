package client;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;
import java.util.Map;

public class ServerFacade {
    private static final HttpClient httpClient = HttpClient.newHttpClient();

//    public ServerFacade(String url, Object notificationHandler) {
//        new ServerFacade.get("localhost", 8080, "/name");
//
//    }

    public static void main(String[] args) throws InterruptedException, IOException {
        HttpResponse<String> response = sendRequest("https://posttestserver.dev/p/53kdv24m4ijgc2se/", "POST", null);//"{\"name\":\"joe\", \"count\":3}");
        receiveResponse(response);
    }

   private static HttpResponse<String> sendRequest(String url, String method, String body)
        throws InterruptedException, IOException {
        var request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .method(method, ServerFacade.requestBodyPublisher(body))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
   }

   private static HttpRequest.BodyPublisher requestBodyPublisher(String body) {
        if (body != null) {
            return HttpRequest.BodyPublishers.ofString(body);
        } else {
            return HttpRequest.BodyPublishers.noBody();
        }
   }

   private static void receiveResponse(HttpResponse<String> response) {
        var statusCode = response.statusCode();
//        var responseBody = new Gson().fromJson(response.body(), Map.class);
       System.out.printf("= Response =========\n[%d]\n\n%s\n\n", statusCode, " haha"); //responseBody);
   }
}
