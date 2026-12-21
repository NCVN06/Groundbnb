package es.uclm.rental_platform.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.PropertyType;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.AccountService;
import es.uclm.rental_platform.service.AccountType;
import es.uclm.rental_platform.service.PropertySearchService;

/**
 * Pruebas de integración para la consulta del catálogo de propiedades.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PropertySearchTests {

    private static final String OWNER_LOGIN = "owner-home-redirect";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PropertySearchService propertySearchService;

    @Autowired
    private AccountService accountService;

    @BeforeEach
    void clearProperties() {
        propertyRepository.deleteAll();
        usuarioRepository.findByLogin(OWNER_LOGIN).ifPresent(usuarioRepository::delete);
    }

    @Test
    void initialPageShowsAllProperties() throws Exception {
        propertyRepository.save(property("Casa del lago", "Vistas al agua", "Calle Norte 1", "Cuenca"));
        propertyRepository.save(property("Piso céntrico", "Cerca del centro", "Calle Sur 2", "Toledo"));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/\"")))
                .andExpect(content().string(containsString("data-search-form")))
                .andExpect(content().string(containsString("id=\"results\"")))
                .andExpect(content().string(containsString("Casa del lago")))
                .andExpect(content().string(containsString("Piso céntrico")));
    }

    @Test
    void emptyQueryShowsValidationMessage() throws Exception {
        propertyRepository.save(property("Casa del lago", "Vistas al agua", "Calle Norte 1", "Cuenca"));

        mockMvc.perform(get("/").param("query", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No has introducido una búsqueda.")))
                .andExpect(content().string(not(containsString("Casa del lago"))));
    }

    @Test
    void shouldReturnPropertyWhenExists() throws Exception {
        // Arrange
        propertyRepository.save(property("Casa junto al mar", "Terraza amplia", "Calle Azul 4", "Alicante"));
        propertyRepository.save(property("Piso céntrico", "Cerca del centro", "Calle Sur 2", "Toledo"));

        // Act
        var response = mockMvc.perform(get("/").param("query", "ALICANTE"))
                .andReturn();

        // Assert
        assertThat(response.getResponse().getStatus()).isEqualTo(200);
        assertThat(response.getResponse().getContentAsString())
                .contains("Casa junto al mar")
                .doesNotContain("Piso céntrico");
    }

    @Test
    void queryWithoutMatchesShowsInformativeMessage() throws Exception {
        propertyRepository.save(property("Casa del lago", "Vistas al agua", "Calle Norte 1", "Cuenca"));

        mockMvc.perform(get("/").param("query", "inexistente"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        "No se han encontrado alojamientos que coincidan con los criterios seleccionados.")));
    }

    @Test
    void advancedFiltersCanBeCombined() throws Exception {
        propertyRepository.save(new Property("Casa del lago", "Vistas al agua", "Calle Norte 1, Cuenca",
                new BigDecimal("95.00"), "Wi-Fi, terraza", PropertyType.HOME, false));
        propertyRepository.save(new Property("Habitación céntrica", "Cerca del centro", "Calle Sur 2, Cuenca",
                new BigDecimal("45.00"), "Wi-Fi", PropertyType.ROOM, false));
        propertyRepository.save(new Property("Casa de Toledo", "Terraza amplia", "Calle Mayor 3, Toledo",
                new BigDecimal("120.00"), "Wi-Fi, terraza", PropertyType.HOME, false));

        mockMvc.perform(get("/").param("query", "Cuenca").param("minPrice", "80")
                .param("maxPrice", "100").param("type", "HOME").param("amenities", "terraza"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Casa del lago")))
                .andExpect(content().string(not(containsString("Habitación céntrica"))))
                .andExpect(content().string(not(containsString("Casa de Toledo"))));
    }

    @Test
    void advancedFiltersWithoutTextQueryAreApplied() throws Exception {
        propertyRepository.save(new Property("Casa del lago", "Vistas al agua", "Calle Norte 1, Cuenca",
                new BigDecimal("95.00"), "Wi-Fi", PropertyType.HOME, false));
        propertyRepository.save(new Property("Habitación céntrica", "Cerca del centro", "Calle Sur 2, Cuenca",
                new BigDecimal("45.00"), "Wi-Fi", PropertyType.ROOM, false));

        mockMvc.perform(get("/").param("minPrice", "80"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Casa del lago")))
                .andExpect(content().string(not(containsString("No has introducido una búsqueda."))))
                .andExpect(content().string(containsString("Limpiar filtros")))
                .andExpect(content().string(not(containsString("Habitación céntrica"))));
    }

    @Test
    void maximumPriceBelowMinimumShowsValidationError() throws Exception {
        propertyRepository.save(property("Casa del lago", "Vistas al agua", "Calle Norte 1", "Cuenca"));

        mockMvc.perform(get("/").param("minPrice", "100").param("maxPrice", "50"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Los precios deben ser iguales o superiores a 0")))
                .andExpect(content().string(not(containsString("Casa del lago"))));
    }

    @Test
    void negativePriceShowsValidationError() throws Exception {
        mockMvc.perform(get("/").param("minPrice", "-1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Los precios deben ser iguales o superiores a 0")));
    }

    @Test
    void ownerCannotSearchProperties() {
        assertThatThrownBy(() -> new Propietario().buscarPropiedades("casa"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void loggedInInquilinoCanSearchFromHomePage() throws Exception {
        propertyRepository.save(property("Casa del lago", "Vistas al agua", "Calle Norte 1", "Cuenca"));
        Inquilino inquilino = new Inquilino();
        inquilino.setPropertySearchService(propertySearchService);
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("authenticatedUser", inquilino);

        mockMvc.perform(get("/").session(session).param("query", "Cuenca"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Casa del lago")))
                .andExpect(content().string(not(containsString("href=\"/properties/new\""))));
    }

    @Test
    void loggedInPropietarioCannotAccessExplore() throws Exception {
        Propietario propietario = (Propietario) accountService.createAccount(AccountType.PROPIETARIO, OWNER_LOGIN,
                "test-password", "Nombre", "Apellidos", "Dirección");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("authenticatedUser", propietario);

        mockMvc.perform(get("/").session(session).param("query", "Cuenca"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/properties/mine"));
    }

    private Property property(String title, String description, String address, String city) {
        return new Property(title, description, address + ", " + city, new BigDecimal("95.00"), "Wi-Fi",
                PropertyType.HOME, false);
    }
}
