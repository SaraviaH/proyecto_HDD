package com.academico.gestion.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers(disabledWithoutDocker = true)
class BackendIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void configurarPropiedades(DynamicPropertyRegistry registry) {
        registry.add("app.security.jwt.secret", () -> "ClaveIntegracionTestcontainersMinimo32Caracteres!");
        registry.add("app.security.jwt.expiration-ms", () -> "3600000");
        registry.add("app.security.admin-init.username", () -> "admin_test");
        registry.add("app.security.admin-init.email", () -> "admin.test@academico.local");
        registry.add("app.security.admin-init.password", () -> "AdminTest123!");
    }

    @BeforeEach
    void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    @Test
    void flujoCompletoLoginCrearAlumnoYConsultarDashboard() {
        String token = given()
                .contentType(ContentType.JSON)
                .body(Map.of("username", "admin_test", "password", "AdminTest123!"))
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .body("rol", equalTo("ADMIN"))
                .extract()
                .path("token");

        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "codigo", "U2026999",
                        "nombres", "Carlos",
                        "apellidos", "Paredes",
                        "dni", "70998877",
                        "correo", "carlos.paredes@academico.local",
                        "carrera", "Ingeniería de Software",
                        "ciclo", 6
                ))
                .when()
                .post("/api/alumnos")
                .then()
                .statusCode(201)
                .body("codigo", equalTo("U2026999"));

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/dashboard/resumen")
                .then()
                .statusCode(200)
                .body("totalUsuariosActivos", greaterThanOrEqualTo(1))
                .body("totalAlumnosActivos", greaterThanOrEqualTo(1));

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/auditoria")
                .then()
                .statusCode(200)
                .body("contenido.size()", greaterThanOrEqualTo(2));
    }
}
