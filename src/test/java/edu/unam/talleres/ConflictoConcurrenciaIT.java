package edu.unam.talleres;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import edu.unam.talleres.repositorio.InscripcionRepository;
import edu.unam.talleres.repositorio.TallerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConflictoConcurrenciaIT {

    @LocalServerPort
    private int port;

    @Autowired
    private InscripcionRepository inscripciones;

    @Autowired
    private TallerRepository talleres;

    @BeforeEach
    void limpiar() {
        inscripciones.deleteAll();
        talleres.deleteAll();
    }

    @Test
    void dosInscripcionesNoSuperanElCupo() throws Exception {
        Long tallerId = talleres.save(new TallerBuilder().conCupo(1).construir()).getId();
        CountDownLatch inicio = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Future<HttpResponse<String>> primera = executor.submit(() -> enviar(
                tallerId, "Ana Pérez", "12345678", inicio));
        Future<HttpResponse<String>> segunda = executor.submit(() -> enviar(
                tallerId, "Beto López", "87654321", inicio));
        inicio.countDown();

        primera.get();
        segunda.get();
        executor.shutdown();

        assertEquals(1, inscripciones.count());
    }

    private HttpResponse<String> enviar(Long tallerId, String nombre, String documento,
            CountDownLatch inicio) throws Exception {
        inicio.await();
        String body = "tallerId=" + tallerId
                + "&nombre=" + URLEncoder.encode(nombre, StandardCharsets.UTF_8)
                + "&documento=" + URLEncoder.encode(documento, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/inscripciones"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return HttpClient.newHttpClient().send(request,
                HttpResponse.BodyHandlers.ofString());
    }
}
