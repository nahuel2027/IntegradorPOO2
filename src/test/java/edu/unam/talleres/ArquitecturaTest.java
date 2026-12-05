package edu.unam.talleres;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

class ArquitecturaTest {

    private final JavaClasses classes = new ClassFileImporter()
            .importPath(Paths.get("target/classes"));

    @Test
    void paquetesPorCapasNoTienenCiclos() {
        slices().matching("edu.unam.talleres.(*)..")
                .should().beFreeOfCycles()
                .check(classes);
    }

    @Test
    void modeloNoDependeDeCapasTecnicas() {
        ArchRule rule = classes().that().resideInAPackage("..modelo..")
                .should().onlyDependOnClassesThat()
                .resideOutsideOfPackage("..controlador..")
                .andShould().onlyDependOnClassesThat()
                .resideOutsideOfPackage("..servicio..")
                .andShould().onlyDependOnClassesThat()
                .resideOutsideOfPackage("..repositorio..");
        rule.check(classes);
    }

    @Test
    void repositorioSoloGestionaModelo() {
        classes().that().resideInAPackage("..repositorio..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage("java..", "jakarta..", "org.springframework.data..",
                        "edu.unam.talleres.modelo..")
                .check(classes);
    }

    @Test
    void controladorNoAccedeDirectamenteAModeloNiRepositorio() {
        classes().that().resideInAPackage("..controlador..")
                .should().onlyDependOnClassesThat()
                .resideOutsideOfPackage("..modelo.Taller")
                .andShould().onlyDependOnClassesThat()
                .resideOutsideOfPackage("..modelo.Inscripcion")
                .andShould().onlyDependOnClassesThat()
                .resideOutsideOfPackage("..repositorio..")
                .check(classes);
    }
}
