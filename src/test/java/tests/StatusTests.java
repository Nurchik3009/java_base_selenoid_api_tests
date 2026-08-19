package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;

public class StatusTests {


    @Test
    @DisplayName("Проверка статус-кода 200 на главной странице Selenoid")
    public void status200Test() {
        given()
                .log().all()
                .when()
                .get("https://selenoid.qa.guru")
                .then()
                .log().all()
                .statusCode(200);
    }

    @Test
    @DisplayName("Проверка успеха авторизации")
    public void authorizedStatusTest() {
        given()
                .log().all()
                .auth().basic("user1", "1234")
                .when()
                .get("https://selenoid.qa.guru/wd/hub/status")
                .then()
                .log().all()
                .statusCode(200);
    }

    @Test
    @DisplayName("Проверка текста 'Selenoid v3.0.13 built at...' в поле message")
    public void checkMessageTextTest() {
        given()
                .log().all()
                .auth().basic("user1", "1234")
                .when()
                .get("https://selenoid.qa.guru/wd/hub/status")
                .then()
                .log().all()
                .statusCode(200)
                .body("value.message", startsWith("Selenoid v3.0.13 built at"));
    }

    @Test
    @DisplayName("Проверка значения ready: true")
    public void checkReadyIsTrueTest() {
        given()
                .log().all()
                .auth().basic("user1", "1234")
                .when()
                .get("https://selenoid.qa.guru/wd/hub/status")
                .then()
                .log().all()
                .statusCode(200)
                .body("value.ready", is(true));
    }

    @Test
    @DisplayName("Проверка соответствия ответа JSON-схеме")
    public void checkJsonSchemaTest() {
        given()
                .log().all()
                .auth().basic("user1", "1234")
                .when()
                .get("https://selenoid.qa.guru/wd/hub/status")
                .then()
                .log().all()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/status_response_schema.json"));
    }

    @Test
    @DisplayName("Негативный тест: Неверный логин/пароль возвращает 401")
    public void wrongCredentialsStatusTest() {
        given()
                .log().all()
                .auth().basic("wrong_user", "wrong_pass")
                .when()
                .get("https://selenoid.qa.guru/wd/hub/status")
                .then()
                .log().all()
                .statusCode(401);
    }

    @Test
    @DisplayName("Негативный тест: Запрос без авторизации (401)")
    public void unauthorizedStatusTest() {
        given()
                .log().all()
                .when()
                .get("https://selenoid.qa.guru/wd/hub/status")
                .then()
                .log().all()
                .statusCode(401);
    }

    @Test
    @DisplayName("Негативный тест: Отправка пустых логина и пароля при авторизации (401)")
    public void emptyCredentialsStatusTest() {
        given()
                .log().all()
                .auth().basic("", "")
                .when()
                .get("https://selenoid.qa.guru/wd/hub/status")
                .then()
                .log().all()
                .statusCode(401);
    }

}