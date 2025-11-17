package com.devsuperior.dsmovie.controllers;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

import com.devsuperior.dsmovie.tests.BaseRestAssuredIT;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.devsuperior.dsmovie.tests.TokenUtil;
import io.restassured.http.ContentType;


public class MovieControllerRA extends BaseRestAssuredIT {

    private String adminUsername;
    private String clientUsername;
    private String password;

    @BeforeEach
    public void setUp() {
        adminUsername = "maria@gmail.com";
        clientUsername = "alex@gmail.com";
        password = "123456";
    }

    @Test
    public void findAllShouldReturnOkWhenMovieNoArgumentsGiven() {
        given()
                .when()
                .get("/movies")
                .then()
                .statusCode(200)
                .body("content", notNullValue())
                .body("content.size()", greaterThan(0))
                // Primeiro registro do import.sql é "The Witcher"
                .body("content[0].id", equalTo(1))
                .body("content[0].title", equalTo("The Witcher"));
    }

    @Test
    public void findAllShouldReturnPagedMoviesWhenMovieTitleParamIsNotEmpty() {
        String titleParam = "potter";

        given()
                .queryParam("title", titleParam)
                .when()
                .get("/movies")
                .then()
                .statusCode(200)
                .body("content.size()", greaterThan(0))
                // Garante que pelo menos um título contém "Potter"
                .body("content.title", hasItem(org.hamcrest.Matchers.containsStringIgnoringCase("potter")));
    }

    @Test
    public void findByIdShouldReturnMovieWhenIdExists() {
        long existingId = 1L;

        given()
                .pathParam("id", existingId)
                .when()
                .get("/movies/{id}")
                .then()
                .statusCode(200)
                .body("id", equalTo((int) existingId))
                .body("title", equalTo("The Witcher"));
    }

    @Test
    public void findByIdShouldReturnNotFoundWhenIdDoesNotExist() {
        long nonExistingId = 1000L;

        given()
                .pathParam("id", nonExistingId)
                .when()
                .get("/movies/{id}")
                .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("error", equalTo("Recurso não encontrado"))
                .body("path", equalTo("/movies/" + nonExistingId));
    }

    @Test
    public void insertShouldReturnUnprocessableEntityWhenAdminLoggedAndBlankTitle() throws JSONException {
        String accessToken = TokenUtil.obtainAccessToken(adminUsername, password);

        String jsonBody = """
                {
                  "title": "",
                  "score": 4.5,
                  "count": 0,
                  "image": "https://img.com/img.png"
                }
                """;

        given()
                .header("Authorization", "Bearer " + accessToken)
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/movies")
                .then()
                .statusCode(422)
                .body("status", equalTo(422))
                .body("error", equalTo("Dados inválidos"))
                // Garante que há erro para o campo "title"
                .body("errors.find { it.fieldName == 'title' }.message", notNullValue());
    }

    @Test
    public void insertShouldReturnForbiddenWhenClientLogged() throws Exception {
        String accessToken = TokenUtil.obtainAccessToken(clientUsername, password);

        String jsonBody = """
                {
                  "title": "New Movie Title",
                  "score": 4.5,
                  "count": 0,
                  "image": "https://img.com/img.png"
                }
                """;

        given()
                .header("Authorization", "Bearer " + accessToken)
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/movies")
                .then()
                .statusCode(403);
    }

    @Test
    public void insertShouldReturnUnauthorizedWhenInvalidToken() throws Exception {
        String invalidToken = "invalid-token-value";

        String jsonBody = """
                {
                  "title": "Another New Movie",
                  "score": 4.5,
                  "count": 0,
                  "image": "https://img.com/img.png"
                }
                """;

        given()
                .header("Authorization", "Bearer " + invalidToken)
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/movies")
                .then()
                .statusCode(401);
    }
}
