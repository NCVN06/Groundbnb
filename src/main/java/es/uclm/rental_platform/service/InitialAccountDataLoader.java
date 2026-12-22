package es.uclm.rental_platform.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import es.uclm.rental_platform.repository.UsuarioRepository;

/**
 * Carga la cuenta inicial si se configura su contraseña en el entorno.
 */
@Component
public class InitialAccountDataLoader implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(InitialAccountDataLoader.class);
    private static final String INITIAL_LOGIN = "AlfredoMorales01";
    private static final String INITIAL_TENANT_LOGIN = "MiguelBenitez01";

    private final AccountService accountService;
    private final UsuarioRepository usuarioRepository;
    private final String initialPassword;
    private final String initialTenantPassword;

    public InitialAccountDataLoader(AccountService accountService, UsuarioRepository usuarioRepository,
            @Value("${GROUNDBNB_INITIAL_USER_PASSWORD:ruina}") String initialPassword,
            @Value("${GROUNDBNB_INITIAL_TENANT_PASSWORD:desgracia}") String initialTenantPassword) {
        this.accountService = accountService;
        this.usuarioRepository = usuarioRepository;
        this.initialPassword = initialPassword;
        this.initialTenantPassword = initialTenantPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        createAccountIfConfigured(INITIAL_LOGIN, AccountType.PROPIETARIO, initialPassword,
                "Alfredo", "Morales", "Valdeverdeja", "GROUNDBNB_INITIAL_USER_PASSWORD");
        createAccountIfConfigured(INITIAL_TENANT_LOGIN, AccountType.INQUILINO, initialTenantPassword,
                "Miguel", "Benitez", "Torrijos", "GROUNDBNB_INITIAL_TENANT_PASSWORD");
    }

    private void createAccountIfConfigured(String login, AccountType accountType, String password,
            String nombre, String apellidos, String direccion, String passwordEnvironmentVariable) {
        if (usuarioRepository.existsByLogin(login)) {
            return;
        }
        if (password == null || password.isBlank()) {
            LOGGER.warn("No se precargó la cuenta {}: configura {}.", login, passwordEnvironmentVariable);
            return;
        }

        accountService.createAccount(accountType, login, password, nombre, apellidos, direccion);
    }
}
