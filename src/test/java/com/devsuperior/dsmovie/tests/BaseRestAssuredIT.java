package com.devsuperior.dsmovie.tests;

import org.junit.jupiter.api.BeforeAll;
import io.restassured.RestAssured;

public abstract class BaseRestAssuredIT {

    @BeforeAll
    public static void setupRestAssured() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 8080;
        RestAssured.basePath = "";
    }
}
