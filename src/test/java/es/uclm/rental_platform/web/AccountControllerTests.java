package es.uclm.rental_platform.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.AccountService;
import es.uclm.rental_platform.service.AccountType;

@SpringBootTest
@AutoConfigureMockMvc
class AccountControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void clearAccounts() {
        usuarioRepository.deleteAll();
    }

    @Test
    void showsLoginAndRegistrationForms() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    @Test
    void registersAccountAndRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/register")
                .param("accountType", "INQUILINO")
                .param("login", "new-user")
                .param("password", "test-password")
                .param("nombre", "Nombre")
                .param("apellidos", "Apellidos")
                .param("direccion", "Dirección"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        assertThat(usuarioRepository.findByLogin("new-user")).isPresent();
    }

    @Test
    void loginStoresAuthenticatedUserInSession() throws Exception {
        accountService.createAccount(AccountType.USUARIO, "existing-user", "test-password",
                "Nombre", "Apellidos", "Dirección");

        var result = mockMvc.perform(post("/login")
                .param("login", "existing-user")
                .param("password", "test-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        assertThat(result.getRequest().getSession(false).getAttribute("authenticatedUser"))
                .isInstanceOf(Usuario.class);
    }

    @Test
    void ownerLoginOpensOwnedPropertiesPage() throws Exception {
        accountService.createAccount(AccountType.PROPIETARIO, "existing-owner", "test-password",
                "Nombre", "Apellidos", "Dirección");

        mockMvc.perform(post("/login")
                .param("login", "existing-owner")
                .param("password", "test-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/properties/mine"));
    }

    @Test
    void loginReturnsTenantToSelectedProperty() throws Exception {
        accountService.createAccount(AccountType.INQUILINO, "returning-tenant", "test-password",
                "Nombre", "Apellidos", "Dirección");

        mockMvc.perform(post("/login")
                .param("login", "returning-tenant")
                .param("password", "test-password")
                .param("returnPropertyId", "42"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?focus=42#property-42"));
    }

    @Test
    void registrationPreservesSelectedPropertyForLogin() throws Exception {
        mockMvc.perform(post("/register")
                .param("accountType", "INQUILINO")
                .param("login", "wishlist-registration")
                .param("password", "test-password")
                .param("nombre", "Nombre")
                .param("apellidos", "Apellidos")
                .param("direccion", "Dirección")
                .param("returnPropertyId", "42"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true&returnPropertyId=42"));

        mockMvc.perform(get("/login").param("returnPropertyId", "42"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "name=\"returnPropertyId\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"42\"")));
    }

    @Test
    void ownerLoginIgnoresWishlistReturnTarget() throws Exception {
        accountService.createAccount(AccountType.PROPIETARIO, "returning-owner", "test-password",
                "Nombre", "Apellidos", "Dirección");

        mockMvc.perform(post("/login")
                .param("login", "returning-owner")
                .param("password", "test-password")
                .param("returnPropertyId", "42"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/properties/mine"));
    }

    @Test
    void invalidLoginReturnsLoginForm() throws Exception {
        mockMvc.perform(post("/login")
                .param("login", "missing")
                .param("password", "wrong"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "Usuario o contraseña incorrectos")));
    }
}
