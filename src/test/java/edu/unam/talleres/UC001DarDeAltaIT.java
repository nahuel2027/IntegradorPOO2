package edu.unam.talleres;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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
class UC001DarDeAltaIT {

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
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            Page page = browser.newPage();
            page.navigate("http://localhost:" + port + "/talleres/nuevo");
            page.locator("#nombre").fill("Programación");
            page.locator("#fecha").fill(LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("dd/MM/uuuu")));
            page.locator("#fechaLimite").fill(LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("dd/MM/uuuu")));
            page.locator("#cupo").fill("20");
            page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Dar de alta")).click();
            assertTrue(page.locator(".alert-success").textContent().contains("Taller dado de alta"));
            browser.close();
        }
    }
}
