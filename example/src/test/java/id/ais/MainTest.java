package id.ais;

import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    private Javalin app;

    @BeforeEach
    void setUp() {
        app = Main.app().start(0);
        RestAssured.port = app.port();
        RestAssured.baseURI = "http://localhost";
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void testIndexSuccess(){
        given()
                .when()
                .get("/")
                .then()
                .statusCode(200);
    }

    @Test
    void testLoginSuccess(){
        given()
            .body(new LoginRequest("demo@gmail.com","secret"))
            .when()
                .post("/auth/login")
            .then()
                .statusCode(200)
                .body("email",equalTo("demo@gmail.com"))
                .body("token",anything());

    }

    @Test
    void testLoginFailed(){
        given()
                .body(new LoginRequest("demox@gmail.com","secret"))
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401);

    }

    @Test
    void testProtectedRouteHasFailed(){
        given()
                .when()
                .get("/protected")
                .then()
                .statusCode(401);
    }

    @Test
    void testProtectedRouteHasSuccess(){
        String token = given()
                .body(new LoginRequest("demo@gmail.com", "secret"))
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .body("email", equalTo("demo@gmail.com"))
                .body("token", anything())
                .extract()
                .body()
                .path("token");

        given()
                .header("Authorization","Bearer " + token)
                .when()
                .get("/protected")
                .then()
                .statusCode(200)
                .body("message",equalTo("welcome demo@gmail.com"));
    }

    @Test
    void testProtectedRouteWithInvalidToken(){
        given()
                .header("Authorization","Bearer invalid-token")
                .when()
                .get("/protected")
                .then()
                .statusCode(401);
    }


}
