package ru.stepup;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;


import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class StudentServiceTest
{
    private static final String STUDENT_URL = "http://localhost:8080";

    @BeforeAll
    static void setup() {
        RestAssured.baseURI=STUDENT_URL;
    }

    @Test
    public void getTopStudentNoStudent_HTTP200() {
        given()
        .when()
                .get("/topStudent")
        .then()
                .statusCode(200)
                .body(emptyOrNullString());
    }

    @Test
    public void getTopStudentNoGrades_HTTP200() {
        String body1 = "{\"id\":1,\"name\":\"Igor\",\"marks\":[]}";
        String body2 = "{\"id\":2,\"name\":\"Peter\",\"marks\":[]}";

        given()
                .contentType(ContentType.JSON)
                .body(body1)
        .when()
                .post("/student")
        .then()
                .statusCode(201);

        given()
                .contentType(ContentType.JSON)
                .body(body2)
        .when()
                .post("/student")
        .then()
                .statusCode(201);


        given()
        .when()
                .get("/topStudent")
        .then()
                .statusCode(200)
                .body(emptyOrNullString());

        given()
                .pathParam("id",1)
        .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);

        given()
                .pathParam("id",2)
        .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);
    }

    @Test
    public void getTopStudentMaxGrade_HTTP200() {
        String body1 = "{\"id\":1,\"name\":\"Igor\",\"marks\":[5]}";
        String body2 = "{\"id\":2,\"name\":\"Peter\",\"marks\":[3]}";

        given()
                .contentType(ContentType.JSON)
                .body(body1)
        .when()
                .post("/student")
        .then()
                .statusCode(201);

        given()
                .contentType(ContentType.JSON)
                .body(body2)
        .when()
                .post("/student")
        .then()
                .statusCode(201);


        given()
        .when()
                .get("/topStudent")
        .then()
                .statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].id", equalTo(1))
                .body("[0].name", equalTo("Igor"))
                .body("[0].marks.size()", equalTo(1))
                .body("[0].marks[0]", equalTo(5));

        given()
                .pathParam("id",1)
        .when()
                .delete("/student/{id}")
        .then()
                .statusCode(200);

        given()
                .pathParam("id",2)
        .when()
                .delete("/student/{id}")
        .then()
                .statusCode(200);
    }

    @Test
    public void getTopStudentMaxAverageGrade_HTTP200() {
        String body1 = "{\"id\":1,\"name\":\"Igor\",\"marks\":[5,5]}";
        String body2 = "{\"id\":2,\"name\":\"Peter\",\"marks\":[5]}";

        given()
                .contentType(ContentType.JSON)
                .body(body1)
                .when()
                .post("/student")
                .then()
                .statusCode(201);

        given()
                .contentType(ContentType.JSON)
                .body(body2)
                .when()
                .post("/student")
                .then()
                .statusCode(201);


        given()
        .when()
                .get("/topStudent")
        .then()
                .statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].id", equalTo(1))
                .body("[0].name", equalTo("Igor"))
                .body("[0].marks", hasSize(greaterThan(0)))
                .body("[0].marks[0]", equalTo(5));

        given()
                .pathParam("id",1)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);

        given()
                .pathParam("id",2)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);
    }

    @Test
    public void getTopStudentAllWithAverageGrade_HTTP200() {
        String body1 = "{\"id\":1,\"name\":\"Igor\",\"marks\":[5,5]}";
        String body2 = "{\"id\":2,\"name\":\"Peter\",\"marks\":[5,5]}";

        given()
                .contentType(ContentType.JSON)
                .body(body1)
                .when()
                .post("/student")
                .then()
                .statusCode(201);

        given()
                .contentType(ContentType.JSON)
                .body(body2)
                .when()
                .post("/student")
                .then()
                .statusCode(201);


        given()
                .when()
                .get("/topStudent")
                .then()
                .statusCode(200)
                .body("size()", equalTo(2))
                .body("[0].id", equalTo(1))
                .body("[0].name", equalTo("Igor"))
                .body("[0].marks.size()", equalTo(2))
                .body("[0].marks[0]", equalTo(5))
                .body("[0].marks[1]", equalTo(5))
                .body("[1].id", equalTo(2))
                .body("[1].name", equalTo("Peter"))
                .body("[1].marks.size()", equalTo(2))
                .body("[1].marks[0]", equalTo(5))
                .body("[1].marks[1]", equalTo(5));

        given()
                .pathParam("id",1)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);

        given()
                .pathParam("id",2)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);
    }

    @Test
    public void postStudent_HTTP200() {
        String body1 = "{\"id\":1,\"name\":\"Vasya\",\"marks\":[3,5,4]}";
        String body2 = "{\"id\":2,\"name\":\"Vasya\",\"marks\":null}";
        given()
                .contentType(ContentType.JSON)
                .body(body1)
        .when()
                .post("/student")
        .then()
                .statusCode(201);

        given()
                .contentType(ContentType.JSON)
                .body(body2)
                .when()
                .post("/student")
                .then()
                .statusCode(201);

        given()
                .pathParam("id",1)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);

        given()
                .pathParam("id",2)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);

    }

    @Test
    public void postStudentUpdateExising_HTTP200() {
        String body1 = "{\"id\":1,\"name\":\"Igor\",\"marks\":[4]}";
        String body2 = "{\"id\":1,\"name\":\"Peter\",\"marks\":[4,5]}";
        given()
                .contentType(ContentType.JSON)
                .body(body1)
        .when()
                .post("/student")
        .then()
                .statusCode(201);

        given()
                .contentType(ContentType.JSON)
                .body(body2)
        .when()
                .post("/student")
        .then()
                .statusCode(201);

        given()
                .pathParam("id",1)
        .when()
                .get("/student/{id}")
        .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("name", equalTo("Peter"))
                .body("marks[0]",equalTo(4))
                .body("marks[1]",equalTo(5));

        given()
                .pathParam("id",1)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);

    }

    @Test
    public void postStudentGenId_HTTP200() {
        String body1 = "{\"id\":null,\"name\":\"Egor\",\"marks\":[]}";
        String studentId = given()
                .contentType(ContentType.JSON)
                .body(body1)
        .when()
                .post("/student")
        .then()
                .statusCode(201)
                .body(notNullValue())
                .extract().asString();

        given()
                .pathParam("id",studentId)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);

    }

    @Test
    public void postStudent_HTTP400() {
        String body1 = "{\"id\":1,\"name\"null:,\"marks\":[]}";
        String body2 = "{\"id\":1,\"name\":\"Egor\",\"marks\":1}";
        String body3 = "{\"id\":\"1\",\"name\":\"Egor\",\"marks\":1}";
        given()
                .contentType(ContentType.JSON)
                .body(body1)
        .when()
                .post("/student")
        .then()
                .statusCode(400);

        given()
                .contentType(ContentType.JSON)
                .body(body2)
                .when()
                .post("/student")
                .then()
                .statusCode(400);

        given()
                .contentType(ContentType.JSON)
                .body(body3)
                .when()
                .post("/student")
                .then()
                .statusCode(400);
    }

    @Test
    public void getExistingStudent_HTTP200() {
        String body = "{\"id\":1,\"name\":\"Vasya\",\"marks\":[3,5,4]}";
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/student")
                .then()
                .statusCode(201);

        given()
                .pathParam("id",1)
        .when()
                .get("/student/{id}")
        .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("name", not(emptyOrNullString()))
                .body("marks", instanceOf(java.util.List.class));

        given()
                .pathParam("id",1)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);
    }

    @Test
    public void getStudent_HTTP404() {
        given()
                .pathParam("id",-1)
                .when()
                .get("/student/{id}")
                .then()
                .log().all()
                .statusCode(404);
    }

    @Test
    public void deleteExistingStudent_HTTP200() {
        String body = "{\"id\":1,\"name\":\"Vasya\",\"marks\":[3,5,4]}";
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/student")
                .then()
                .statusCode(201);

        given()
                .pathParam("id",1)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);
    }

    @Test
    public void deleteStudent_HTTP404() {
        given()
                .pathParam("id",-1)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(404);
    }
}
