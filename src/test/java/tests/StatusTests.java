package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;

public class StatusTests {

    @Test
    @DisplayName("Проверка статус-кода 200 и UI-элементов на главной странице Selenoid UI")
    public void status200Test() {
        given()
                .log().all()
                .when()
                .get("https://selenoid.qa.guru")
                .then()
                .log().all()
                .statusCode(200)
                .body(containsString("<title>Selenoid UI</title>"));
    }

    @Test
    @DisplayName("Проверка успеха авторизации и наличия поля ready")
    public void authorizedStatusTest() {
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
    @DisplayName("Проверка статуса UI-сервиса (/ui/status): общее число слотов и версия")
    public void checkUiStatusDataTest() {
        given()
                .log().all()
                .when()
                .get("https://selenoid.qa.guru/ui/status")
                .then()
                .log().all()
                .statusCode(200)
                .body("state.total", greaterThanOrEqualTo(1))
                .body("version", notNullValue());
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
    @DisplayName("Негативный тест: Неверный логин/пароль возвращает 401, header WWW-Authenticate и текст ошибки")
    public void wrongCredentialsStatusTest() {
        given()
                .log().all()
                .auth().basic("wrong_user", "wrong_pass")
                .when()
                .get("https://selenoid.qa.guru/wd/hub/status")
                .then()
                .log().all()
                .statusCode(401)
                .header("WWW-Authenticate", containsString("Basic realm="))
                .body(containsString("Authorization Required"));
    }

    @Test
    @DisplayName("Негативный тест: Некорректный Base64 в заголовке возвращает 401")
    public void invalidBase64HeaderTest() {
        given()
                .log().all()
                .header("Authorization", "Basic !!!NotValidBase64!!!")
                .when()
                .get("https://selenoid.qa.guru/wd/hub/status")
                .then()
                .log().all()
                .statusCode(401)
                .header("WWW-Authenticate", containsString("Basic realm="))
                .body(containsString("401 Authorization Required"));
    }

    @Test
    @DisplayName("Негативный тест: Передача Bearer-токена вместо Basic Auth возвращает 401")
    public void bearerTokenAuthTest() {
        given()
                .log().all()
                .header("Authorization", "Bearer some_random_token")
                .when()
                .get("https://selenoid.qa.guru/wd/hub/status")
                .then()
                .log().all()
                .statusCode(401)
                .header("WWW-Authenticate", containsString("Basic realm="));
    }
}