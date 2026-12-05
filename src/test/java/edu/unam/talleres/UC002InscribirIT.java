package edu.unam.talleres;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import edu.unam.talleres.repositorio.InscripcionRepository;
import edu.unam.talleres.repositorio.TallerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UC002InscribirIT {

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
    void flujoPrincipal() {
        talleres.save(new TallerBuilder().conNombre("Programación").conCupo(20).construir());
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            Page page = browser.newPage();
            page.navigate("http://localhost:" + port + "/inscripciones/nueva");
            page.locator("#tallerId").selectOption(new com.microsoft.playwright.options.SelectOption()
                    .setIndex(0));
            page.locator("#nombre").fill("Ana Pérez");
            page.locator("#documento").fill("12345678");
            page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Inscribir")).click();
            assertTrue(page.locator(".alert-success").textContent().contains("Participante inscripto"));
            browser.close();
        }
    }
}
