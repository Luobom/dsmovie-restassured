package com.devsuperior.dsmovie.controllers;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import com.devsuperior.dsmovie.tests.BaseRestAssuredIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.devsuperior.dsmovie.tests.TokenUtil;
import io.restassured.http.ContentType;


public class ScoreControllerRA extends BaseRestAssuredIT {


    private String clientUsername;
    private String password;

    @BeforeEach
    public void setUp() {
        clientUsername = "alex@gmail.com";
        password = "123456";
    }

    @Test
    public void saveScoreShouldReturnNotFoundWhenMovieIdDoesNotExist() throws Exception {
        String accessToken = TokenUtil.obtainAccessToken(clientUsername, password);

        long nonExistingMovieId = 1000L;

        String jsonBody = """
                {
                  "movieId": %d,
                  "score": 4.0
                }
                """.formatted(nonExistingMovieId);

        given()
                .header("Authorization", "Bearer " + accessToken)
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .put("/scores")
                .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("error", equalTo("Recurso não encontrado"))
                .body("path", equalTo("/scores"));
    }

    @Test
    public void saveScoreShouldReturnUnprocessableEntityWhenMissingMovieId() throws Exception {
        String accessToken = TokenUtil.obtainAccessToken(clientUsername, password);

        // movieId ausente
        String jsonBody = """
                {
                  "score": 4.0
                }
                """;

        given()
                .header("Authorization", "Bearer " + accessToken)
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .put("/scores")
                .then()
                .statusCode(422)
                .body("status", equalTo(422))
                .body("error", equalTo("Dados inválidos"))
                .body("errors.find { it.fieldName == 'movieId' }.message", notNullValue());
    }

    @Test
    public void saveScoreShouldReturnUnprocessableEntityWhenScoreIsLessThanZero() throws Exception {
        String accessToken = TokenUtil.obtainAccessToken(clientUsername, password);

        String jsonBody = """
                {
                  "movieId": 1,
                  "score": -1.0
                }
                """;

        given()
                .header("Authorization", "Bearer " + accessToken)
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .put("/scores")
                .then()
                .statusCode(422)
                .body("status", equalTo(422))
                .body("error", equalTo("Dados inválidos"))
                .body("errors.find { it.fieldName == 'score' }.message", notNullValue());
    }
}
