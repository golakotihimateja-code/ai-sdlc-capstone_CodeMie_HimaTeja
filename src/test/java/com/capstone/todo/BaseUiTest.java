package com.capstone.todo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:testdb")
public abstract class BaseUiTest {

    @LocalServerPort
    protected int port;

    protected WebDriver driver;

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new", "--window-size=1280,900");
        }
        driver = new ChromeDriver(options);
    }

    /** Runs before any subclass @BeforeEach, so the page always opens on an empty test database. */
    @BeforeEach
    void deleteAllTodos() throws Exception {
        HttpClient http = HttpClient.newHttpClient();
        for (JsonNode todo : fetchTodos()) {
            HttpRequest delete = HttpRequest.newBuilder(
                    URI.create(baseUrl() + "/api/todos/" + todo.path("id").asLong())).DELETE().build();
            assertEquals(204, http.send(delete, HttpResponse.BodyHandlers.discarding()).statusCode());
        }
    }

    protected JsonNode fetchTodos() throws Exception {
        HttpResponse<String> res = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/api/todos")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        return new ObjectMapper().readTree(res.body());
    }

    @AfterEach
    void stopBrowser() {
        if (driver != null) driver.quit();
    }

    protected String baseUrl() {
        return "http://localhost:" + port;
    }
}