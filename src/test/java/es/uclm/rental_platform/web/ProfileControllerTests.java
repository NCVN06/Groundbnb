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
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.AccountService;
import es.uclm.rental_platform.service.AccountType;

@SpringBootTest
@AutoConfigureMockMvc
class ProfileControllerTests {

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
    void anonymousUserIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void authenticatedUserCanViewAndUpdateProfile() throws Exception {
        MockHttpSession session = authenticatedSession();
        long userId = usuarioRepository.findByLogin("profile-user").orElseThrow().getId();

        mockMvc.perform(get("/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Nombre actual")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Editar perfil")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("<input"))));

        mockMvc.perform(get("/profile/edit").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("profile-edit"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("<input")));

        mockMvc.perform(post("/profile/edit")
                .session(session)
                .param("nombre", "Nuevo nombre")
                .param("apellidos", "Nuevos apellidos")
                .param("direccion", "Nueva dirección"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile?updated=true"));

        var updatedUser = usuarioRepository.findById(userId).orElseThrow();
        assertThat(updatedUser.getNombre()).isEqualTo("Nuevo nombre");
        assertThat(updatedUser.getApellidos()).isEqualTo("Nuevos apellidos");
        assertThat(updatedUser.getDireccion()).isEqualTo("Nueva dirección");
    }

    @Test
    void invalidProfileDoesNotChangeStoredData() throws Exception {
        MockHttpSession session = authenticatedSession();
        long userId = usuarioRepository.findByLogin("profile-user").orElseThrow().getId();

        mockMvc.perform(post("/profile/edit")
                .session(session)
                .param("nombre", "")
                .param("apellidos", "Apellidos")
                .param("direccion", "Dirección"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile-edit"));

        assertThat(usuarioRepository.findById(userId).orElseThrow().getNombre())
                .isEqualTo("Nombre actual");
    }

    private MockHttpSession authenticatedSession() {
        accountService.createAccount(AccountType.INQUILINO, "profile-user", "test-password",
                "Nombre actual", "Apellidos actuales", "Dirección actual");
        var usuario = accountService.login("profile-user", "test-password");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("authenticatedUser", usuario);
        return session;
    }
}
