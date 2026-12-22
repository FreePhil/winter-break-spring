package com.example.library;

import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import java.net.URI;
import java.net.http.*;
import tools.jackson.databind.ObjectMapper;
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class WorkflowIT extends Database {
    @LocalServerPort int port;
    final HttpClient client = HttpClient.newHttpClient();
    final ObjectMapper json = new ObjectMapper();

    String send(String method, String path, String name, String body, int expected) throws Exception {
        var token = java.util.Base64.getEncoder().encodeToString((name + ":demo").getBytes());
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/" + path))
            .header("Authorization", "Basic " + token).header("X-Library", "1")
            .header("Content-Type", "application/json")
            .method(method, HttpRequest.BodyPublishers.ofString(body)).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(expected, response.statusCode(), path + " " + response.body());
        return response.body();
    }

    // TODO implement renewal to satisfy these black-box checks.
    @Test void lifecycle() throws Exception {
        var author = send("POST", "authors", "desk", json.writeValueAsString(Map.of("name","A")), 200);
        var book = send("POST", "books", "desk", json.writeValueAsString(Map.of(
            "title","Emma", "isbn","flow", "authorIds",List.of(Long.valueOf(author)))), 200);
        var copy = send("POST", "copies", "desk", json.writeValueAsString(Map.of(
            "bookId", json.readTree(book).get("id").asLong(), "barcode","flow")), 200);
        var loan = json.readTree(send("POST", "loans?copyId=" + copy, "sam", "", 200));
        String path = "loans/" + loan.get("id").asLong();
        send("PUT", path + "/return", "lee", "", 403);
        send("POST", path + "/renew", "lee", "", 403);
        send("POST", path + "/renew", "desk", "", 403);
        var renewed = json.readTree(send("POST", path + "/renew", "sam", "", 200));
        var expected = LocalDate.parse(loan.get("dueDate").asString()).plusDays(7);
        assertEquals(expected.toString(), renewed.get("dueDate").asString());
        send("POST", path + "/renew", "sam", "", 409);
        send("PUT", path + "/return", "sam", "", 200);
        send("PUT", path + "/return", "sam", "", 409);
        assertTrue(send("GET", "loans/me", "sam", "", 200).contains("returnedAt"));
    }
}
