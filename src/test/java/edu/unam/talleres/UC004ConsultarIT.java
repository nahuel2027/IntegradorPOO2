package edu.unam.talleres;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import edu.unam.talleres.modelo.Inscripcion;
import edu.unam.talleres.modelo.Taller;
import edu.unam.talleres.repositorio.InscripcionRepository;
import edu.unam.talleres.repositorio.TallerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UC004ConsultarIT {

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
    void muestraInscriptosVigentes() {
        Taller taller = talleres.save(new TallerBuilder().conNombre("Programación").construir());
        inscripciones.save(new Inscripcion(taller, "Ana Pérez", "12345678"));
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            Page page = browser.newPage();
            page.navigate("http://localhost:" + port + "/talleres");
            page.locator("#tallerId").selectOption(new com.microsoft.playwright.options.SelectOption().setIndex(0));
            page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Consultar")).click();
            String inscriptos = page.locator("table")
                    .filter(new com.microsoft.playwright.Locator.FilterOptions().setHasText("Nombre"))
                    .textContent();
            assertTrue(inscriptos.contains("Ana Pérez"));
            assertTrue(inscriptos.contains("12345678"));
            browser.close();
        }
    }
}
