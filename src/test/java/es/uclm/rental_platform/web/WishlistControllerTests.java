package es.uclm.rental_platform.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.PropertyType;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.repository.WishlistItemRepository;
import es.uclm.rental_platform.service.AccountService;
import es.uclm.rental_platform.service.AccountType;
import es.uclm.rental_platform.service.WishlistService;

@SpringBootTest
@AutoConfigureMockMvc
class WishlistControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WishlistService wishlistService;

    @Autowired
    private WishlistItemRepository wishlistItemRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AccountService accountService;

    @BeforeEach
    void clearWishlistData() {
        wishlistItemRepository.deleteAll();
        propertyRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    @Test
    void anonymousCatalogShowsLoginRegistrationModal() throws Exception {
        Property property = property("Casa para visitante");

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("wishlist-login-trigger")))
                .andExpect(content().string(containsString("data-property-id=\"" + property.getId() + "\"")))
                .andExpect(content().string(containsString("id=\"wishlistLoginDialog\"")))
                .andExpect(content().string(containsString("Iniciar sesión")))
                .andExpect(content().string(containsString("Registrarse")));
    }

    @Test
    void anonymousUserCannotToggleOrOpenWishlist() throws Exception {
        Property property = property("Casa protegida");

        mockMvc.perform(get("/wishlist"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/wishlist/{propertyId}/toggle", property.getId()))
                .andExpect(status().isUnauthorized());
        assertThat(wishlistItemRepository.count()).isZero();
    }

    @Test
    void ownerCannotToggleOrOpenWishlist() throws Exception {
        Property property = property("Casa no disponible para propietarios");
        MockHttpSession session = authenticatedSession(AccountType.PROPIETARIO, "owner-wishlist");

        mockMvc.perform(get("/wishlist").session(session))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/wishlist/{propertyId}/toggle", property.getId()).session(session))
                .andExpect(status().isForbidden());
        assertThat(wishlistItemRepository.count()).isZero();
    }

    @Test
    void tenantCanAddFavoriteAndIconChangesState() throws Exception {
        Property property = property("Casa favorita");
        MockHttpSession session = authenticatedSession(AccountType.INQUILINO, "tenant-web-add");

        mockMvc.perform(post("/wishlist/{propertyId}/toggle", property.getId()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/#property-" + property.getId()));

        assertThat(wishlistItemRepository.count()).isEqualTo(1);
        mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("aria-pressed=\"true\"")))
                .andExpect(content().string(containsString("Quitar Casa favorita de la lista de deseos")));
    }

    @Test
    void tenantCanRemoveFavoriteFromCatalog() throws Exception {
        Property property = property("Casa que deja de ser favorita");
        MockHttpSession session = authenticatedSession(AccountType.INQUILINO, "tenant-web-remove");
        Usuario tenant = (Usuario) session.getAttribute("authenticatedUser");
        wishlistService.toggle(tenant.getId(), property.getId());

        mockMvc.perform(post("/wishlist/{propertyId}/toggle", property.getId()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/#property-" + property.getId()));

        assertThat(wishlistItemRepository.count()).isZero();
        assertThat(propertyRepository.findById(property.getId())).isPresent();
        assertThat(usuarioRepository.findById(tenant.getId())).isPresent();
        mockMvc.perform(get("/").session(session))
                .andExpect(content().string(containsString("aria-pressed=\"false\"")));
    }

    @Test
    void wishlistPageShowsOnlyAuthenticatedTenantFavorites() throws Exception {
        Property firstProperty = property("Favorita del primer inquilino");
        Property secondProperty = property("Favorita del segundo inquilino");
        MockHttpSession firstSession = authenticatedSession(AccountType.INQUILINO, "tenant-list-one");
        MockHttpSession secondSession = authenticatedSession(AccountType.INQUILINO, "tenant-list-two");
        Usuario firstTenant = (Usuario) firstSession.getAttribute("authenticatedUser");
        Usuario secondTenant = (Usuario) secondSession.getAttribute("authenticatedUser");
        wishlistService.toggle(firstTenant.getId(), firstProperty.getId());
        wishlistService.toggle(secondTenant.getId(), secondProperty.getId());

        mockMvc.perform(get("/wishlist").session(firstSession))
                .andExpect(status().isOk())
                .andExpect(view().name("wishlist"))
                .andExpect(content().string(containsString("Favorita del primer inquilino")))
                .andExpect(content().string(not(containsString("Favorita del segundo inquilino"))));
    }

    @Test
    void tenantCanRemoveFavoriteFromWishlistPage() throws Exception {
        Property property = property("Casa eliminada de la lista");
        MockHttpSession session = authenticatedSession(AccountType.INQUILINO, "tenant-list-remove");
        Usuario tenant = (Usuario) session.getAttribute("authenticatedUser");
        wishlistService.toggle(tenant.getId(), property.getId());

        mockMvc.perform(post("/wishlist/{propertyId}/toggle", property.getId())
                .session(session)
                .param("origin", "wishlist"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wishlist"));

        mockMvc.perform(get("/wishlist").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        "Todav&iacute;a no has guardado ning&uacute;n alojamiento.")))
                .andExpect(content().string(not(containsString("Casa eliminada de la lista"))));
    }

    @Test
    void missingPropertyReturnsNotFound() throws Exception {
        MockHttpSession session = authenticatedSession(AccountType.INQUILINO, "tenant-web-missing");

        mockMvc.perform(post("/wishlist/{propertyId}/toggle", Long.MAX_VALUE).session(session))
                .andExpect(status().isNotFound());
        assertThat(wishlistItemRepository.count()).isZero();
    }

    private MockHttpSession authenticatedSession(AccountType accountType, String login) {
        accountService.createAccount(accountType, login, "secret", "Nombre", "Apellidos", "Dirección");
        Usuario user = accountService.login(login, "secret");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("authenticatedUser", user);
        return session;
    }

    private Property property(String title) {
        return propertyRepository.save(new Property(title, "Descripción", "Calle Mayor 1, Toledo",
                new BigDecimal("95.00"), "Wi-Fi", PropertyType.HOME, false));
    }
}
