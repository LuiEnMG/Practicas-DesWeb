package mx.edu.backendacademico.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AlumnoMatriculaHttpTest {
    @Value("${local.server.port}") int puerto;
    private final HttpClient cliente = HttpClient.newHttpClient();

    private HttpResponse<String> crear(String matricula) throws Exception {
        String json = """
            {"matricula":"%s","nombre":"Juan Pérez","correo":"juan@universidad.mx"}
            """.formatted(matricula);
        var peticion = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + "/api/v1/alumnos"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
    }

    // Los escapes \\t y \\u00A0 son secuencias JSON: el servidor recibe tabulador y NBSP reales.
    @ParameterizedTest
    @ValueSource(strings = {"AB 1234", "AB\\t1234", "AB\\u00A01234"})
    void rechazaMatriculaConEspaciosInternos(String matricula) throws Exception {
        var respuesta = crear(matricula);
        assertEquals(400, respuesta.statusCode());
        assertTrue(respuesta.body().contains("\"codigo\":\"DATOS_INVALIDOS\""), respuesta.body());
        assertTrue(respuesta.body().contains("\"campo\":\"matricula\""), respuesta.body());
    }

    @Test
    void conservaNormalizacionDeEspaciosExternosYMayusculas() throws Exception {
        var respuesta = crear("  norm01  ");
        assertEquals(201, respuesta.statusCode());
        assertTrue(respuesta.body().contains("\"matricula\":\"NORM01\""), respuesta.body());
    }
}