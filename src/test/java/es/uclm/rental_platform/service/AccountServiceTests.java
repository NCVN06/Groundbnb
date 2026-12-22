package es.uclm.rental_platform.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.AccountService;
import es.uclm.rental_platform.service.AccountType;

@SpringBootTest
class AccountServiceTests {

    @Autowired
    private AccountService accountService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void clearAccounts() {
        usuarioRepository.deleteAll();
    }

    @Test
    void createsInquilinoWithHashedPasswordAndAuthenticates() {
        var created = accountService.createAccount(AccountType.INQUILINO, "inquilino", "secret",
                "Nombre", "Apellidos", "Dirección");

        assertThat(created).isInstanceOf(Inquilino.class);
        assertThat(created.getPass()).isNotEqualTo("secret");

        var authenticated = accountService.login("inquilino", "secret");
        assertThat(authenticated.getId()).isEqualTo(created.getId());
    }

    @Test
    void createsAndAuthenticatesBaseUsuario() {
        var created = accountService.createAccount(AccountType.USUARIO, "usuario", "secret",
                "Nombre", "Apellidos", "Dirección");

        assertThat(created).isExactlyInstanceOf(Usuario.class);
        assertThat(accountService.login("usuario", "secret").getId())
                .isEqualTo(created.getId());
    }

    @Test
    void createsAndAuthenticatesPropietario() {
        accountService.createAccount(AccountType.PROPIETARIO, "propietario", "secret",
                "Nombre", "Apellidos", "Dirección");

        assertThat(accountService.login("propietario", "secret"))
                .isInstanceOf(Propietario.class);
    }

    @Test
    void rejectsDuplicateLoginAndInvalidCredentials() {
        accountService.createAccount(AccountType.INQUILINO, "existing", "secret",
                "Nombre", "Apellidos", "Dirección");

        assertThatThrownBy(() -> accountService.createAccount(AccountType.INQUILINO,
                "existing", "other-secret", "Otro", "Usuario", "Dirección"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> accountService.login("existing", "wrong-secret"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Usuario o contraseña incorrectos.");
    }
}
