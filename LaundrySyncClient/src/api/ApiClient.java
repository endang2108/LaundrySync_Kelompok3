package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {

    private static final String BASE_URL =
        "http://localhost/laundry/api/";

    private static final HttpClient client =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public static String get(String endpoint)
            throws Exception {

        return request("GET", endpoint, null);
    }

    public static String post(String endpoint, String json)
            throws Exception {

        return request("POST", endpoint, json);
    }

    public static String put(String endpoint, String json)
            throws Exception {

        return request("PUT", endpoint, json);
    }

    public static String delete(String endpoint, String json)
            throws Exception {

        return request("DELETE", endpoint, json);
    }

    private static String request(
        String method, String endpoint, String json
    ) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + endpoint))
            .timeout(Duration.ofSeconds(15))
            .header("Content-Type", "application/json");

        if (json == null) {

            builder.method(
                method,
                HttpRequest.BodyPublishers.noBody()
            );

        } else {

            builder.method(
                method,
                HttpRequest.BodyPublishers.ofString(json)
            );
        }

        HttpResponse<String> response = client.send(
            builder.build(),
            HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200
            || response.statusCode() >= 300) {

            throw new Exception(response.body());
        }

        return response.body();
    }
}