package edu.unam.talleres;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicBoolean;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import edu.unam.talleres.modelo.Taller;
import edu.unam.talleres.repositorio.InscripcionRepository;
import edu.unam.talleres.repositorio.TallerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UC005CerrarInscripcionesIT {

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
    void confirmaAntesDeCerrarInscripcionesDesdeElListado() {
        Taller taller = talleres.save(new TallerBuilder().conNombre("Programación").construir());
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(true));
            Page page = browser.newPage();
            page.navigate("http://localhost:" + port + "/talleres");
            AtomicBoolean confirmacionMostrada = new AtomicBoolean();
            page.onDialog(dialog -> {
                confirmacionMostrada.set(true);
                assertEquals("confirm", dialog.type());
                assertEquals("¿Confirma cerrar las inscripciones de este taller?", dialog.message());
                dialog.accept();
            });
            page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Cerrar inscripciones")).first().click();
            assertTrue(confirmacionMostrada.get());
            assertTrue(talleres.findById(taller.getId()).isPresent());
            assertTrue(talleres.findAbiertos(LocalDate.now()).isEmpty());
            browser.close();
        }
    }

    @Test
    void cancelarConfirmacionMantieneAbiertasLasInscripciones() {
        Taller taller = talleres.save(new TallerBuilder().conNombre("Programación").construir());
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(true));
            Page page = browser.newPage();
            page.navigate("http://localhost:" + port + "/talleres");
            AtomicBoolean confirmacionMostrada = new AtomicBoolean();
            page.onDialog(dialog -> {
                confirmacionMostrada.set(true);
                dialog.dismiss();
            });
            page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Cerrar inscripciones")).first().click();
            assertTrue(confirmacionMostrada.get());
            assertEquals(1, page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Cerrar inscripciones")).count());
            assertTrue(talleres.findAbiertos(LocalDate.now()).stream()
                    .anyMatch(abierto -> abierto.getId().equals(taller.getId())));
            browser.close();
        }
    }
}
