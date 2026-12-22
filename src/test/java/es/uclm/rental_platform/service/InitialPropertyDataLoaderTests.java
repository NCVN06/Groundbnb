package es.uclm.rental_platform.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.PropertyType;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.AccountService;

/**
 * Comprueba que el catálogo de ejemplo se carga al iniciar la aplicación.
 *  */ 
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:property-initialization-${random.uuid}",
        "GROUNDBNB_INITIAL_TENANT_PASSWORD=test-tenant-password"
})
class InitialPropertyDataLoaderTests {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AccountService accountService;

    @Test
    void loadsAtLeastFivePropertiesOnStartup() {
        long homes = propertyRepository.findAll().stream()
                .filter(property -> property.getType() == PropertyType.HOME)
                .count();
        assertTrue(homes >= 5);
        var imagePathsByTitle = propertyRepository.findAll().stream()
                .collect(java.util.stream.Collectors.toMap(
                        property -> property.getTitle(), property -> property.getImagePaths().get(0)));
        assertEquals("/img/properties/casa_junto_al_mar.png", imagePathsByTitle.get("Casa junto al mar"));
        assertEquals("/img/properties/piso_en_el_centro.jpg", imagePathsByTitle.get("Piso en el centro"));
        assertEquals("/img/properties/cabana_en_la_montana.png", imagePathsByTitle.get("Cabaña en la montaña"));
        assertEquals("/img/properties/casa_de_campo_con_jardin.jpeg",
                imagePathsByTitle.get("Casa de campo con jardín"));
        assertEquals("/img/properties/estudio_junto_al_rio.jpg", imagePathsByTitle.get("Estudio junto al río"));
        assertTrue(imagePathsByTitle.values().stream()
                .allMatch(imagePath -> new ClassPathResource("static" + imagePath).exists()));
    }

    @Test
    void loadsAlfredoAsOwner() {
        assertTrue(usuarioRepository.findByLogin("AlfredoMorales01").orElseThrow() instanceof Propietario);
    }

    @Test
    void loadsMiguelAsTenant() {
        var miguel = usuarioRepository.findByLogin("MiguelBenitez01").orElseThrow();
        assertTrue(miguel instanceof Inquilino);
        assertEquals("Miguel", miguel.getNombre());
        assertEquals("Benitez", miguel.getApellidos());
        assertEquals("Torrijos", miguel.getDireccion());
        assertTrue(accountService.login("MiguelBenitez01", "test-tenant-password") instanceof Inquilino);
    }
    
}
